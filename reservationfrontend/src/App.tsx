import React, {createContext, useContext, useEffect, useState} from "react";
import 'bootstrap/dist/css/bootstrap.min.css';
import {BrowserRouter, Navigate, Route, Routes} from "react-router-dom";
import NotFound from "./screens/NotFound.tsx";
import PaymentSuccess from "./screens/reservations/PaymentSuccess.tsx";
import PaymentCancelled from "./screens/reservations/PaymentCancelled.tsx";
import CarModelsShowcase from "./screens/carModels/CarModelsShowcase.tsx";
import {User, UserRole} from "./miscs/types.ts";
import {Container, Spinner} from "react-bootstrap";
import VehiclesShowcase from "./screens/vehicles/VehiclesShowcase.tsx";
import LoginRedirect from "./LoginRedirect.tsx";
import MaintenanceShowcase from "./screens/maintenance/MaintenanceShowcase.tsx";
import NotesShowcase from "./screens/notes/NotesShowcase.tsx";
import Welcome from "./screens/Welcome.tsx";
import Reservation from "./screens/reservations/Reservation.tsx";
import MyReservations from "./screens/reservations/MyReservations.tsx";

interface AuthContextType {
    user: User | null;
    loading: boolean;
    checkAuth: () => Promise<void>;
    isLoggingOut: boolean;
    logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within an AuthProvider');
    }
    return context;
};

function AuthProvider({ children }: { children: React.ReactNode }) {
    const [user, setUser] = useState<User | null>(null);
    const [loading, setLoading] = useState(true);
    const [initialized, setInitialized] = useState(false);
    const [isLoggingOut, setIsLoggingOut] = useState(false);

    const extractRole = (roles: string[]): UserRole => {
        if (roles.includes("CUSTOMER")) return UserRole.CUSTOMER;
        if (roles.includes("STAFF")) return UserRole.STAFF;
        if (roles.includes("FLEET_MANAGER")) return UserRole.FLEET_MANAGER;
        if (roles.includes("MANAGER")) return UserRole.MANAGER;
        return UserRole.UNKNOWN;
    };

    const checkAuth = async () => {
        setLoading(true);
        try {
            const res = await fetch("http://localhost:8084/me", {
                credentials: "include",
            });
            if (res.ok) {
                const data = await res.json();
                setUser({
                    username: data.username,
                    role: extractRole(data.role),
                    token: data.token,
                    csrf: data.csrf,
                });
            } else {
                setUser(null);
            }
        } catch (e) {
            console.log("Auth check failed:", e);
            setUser(null);
        } finally {
            setLoading(false);
            setInitialized(true);
        }
    };

    useEffect(() => {
        if (!initialized) {
            checkAuth();
        }
    }, [initialized]);

    const logout = () => {
        setIsLoggingOut(true);
        window.location.href = "http://localhost:8084/logout";
    };

    return (
        <AuthContext.Provider value={{ user, loading, checkAuth, isLoggingOut, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

function ProtectedRoute({ children, allowedRoles }: { children: React.ReactNode, allowedRoles?: UserRole[] }) {
    const { user, loading } = useAuth();

    if (loading) {
        return <Container fluid className="d-flex flex-column align-items-center justify-content-center min-vh-100">
            <Spinner variant={"primary"} animation={"border"} />
        </Container>
    }

    if (!user) {
        return <Navigate to="/ui/login" />;
    }

    if (allowedRoles && !allowedRoles.includes(user.role)) {
        return <Navigate to="/ui/vehicles" />;
    }

    return <>{children}</>;
}

function PublicRoute({ children, allowedRoles }: { children: React.ReactNode, allowedRoles?: UserRole[] }) {
    const { user, loading } = useAuth();

    if (loading) {
        return <Container fluid className="d-flex flex-column align-items-center justify-content-center min-vh-100">
            <Spinner variant={"primary"} animation={"border"} />
        </Container>
    }

    if (user && allowedRoles && !allowedRoles.includes(user.role)) {
        return <Navigate to="/ui/vehicles" />;
    }

    return <>{children}</>;
}

function App() {
    return (
        <BrowserRouter>
            <AuthProvider>
                <Routes>
                    <Route index path="/ui/" element={
                        <PublicRoute allowedRoles={[UserRole.CUSTOMER, UserRole.STAFF, UserRole.FLEET_MANAGER, UserRole.MANAGER, UserRole.UNKNOWN]}>
                            <Welcome />
                        </PublicRoute>
                    } />

                    <Route path="/ui/login" element={<LoginRedirect/>} />

                    <Route
                        path="/ui/carModels"
                        element={
                            <ProtectedRoute allowedRoles={[UserRole.STAFF, UserRole.FLEET_MANAGER, UserRole.MANAGER]}>
                                <CarModelsShowcase />
                            </ProtectedRoute>
                        }
                    />

                    <Route path="/ui/vehicles" element={
                        <PublicRoute allowedRoles={[UserRole.CUSTOMER, UserRole.STAFF, UserRole.FLEET_MANAGER, UserRole.MANAGER, UserRole.UNKNOWN]}>
                            <VehiclesShowcase />
                        </PublicRoute>
                    } />

                    <Route path="/ui/reservation" element={
                        <ProtectedRoute allowedRoles={[UserRole.CUSTOMER]}>
                            <Reservation />
                        </ProtectedRoute>
                    } />

                    <Route path="/ui/myreservations" element={
                        <ProtectedRoute allowedRoles={[UserRole.CUSTOMER]}>
                            <MyReservations />
                        </ProtectedRoute>
                    } />

                    <Route path="/ui/maintenances" element={
                        <ProtectedRoute allowedRoles={[UserRole.STAFF, UserRole.FLEET_MANAGER, UserRole.MANAGER]}>
                            <MaintenanceShowcase />
                        </ProtectedRoute>
                    } />
                    <Route path="/ui/notes" element={
                        <ProtectedRoute allowedRoles={[UserRole.STAFF, UserRole.FLEET_MANAGER, UserRole.MANAGER]}>
                            <NotesShowcase />
                        </ProtectedRoute>
                    } />
                    <Route path="*" element={<NotFound />} />
                    <Route path="/ui/payment/success/:reservationId" element={<PaymentSuccess />} />
                    <Route path="/ui/payment/cancelled/:reservationId" element={<PaymentCancelled />} />
                </Routes>
            </AuthProvider>
        </BrowserRouter>
    );
}

export default App;