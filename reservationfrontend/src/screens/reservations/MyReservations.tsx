import React, {useEffect, useState} from "react";
import {Calendar, CalendarCheck2, Car, CheckSquare2, Home, Key, Settings} from "lucide-react";
import {Reservation} from "../../miscs/types.ts";
import {cancelReservation, dropOffVehicle, getUserReservations, pickUpVehicle} from "../../API.ts";
import {useAuth} from "../../App.tsx";
import {Spinner} from "react-bootstrap";
import {calculateDays, isToday} from "../../miscs/helper.ts";


const MyReservations: React.FC = () => {
    const { user, logout, isLoggingOut } = useAuth();
    const [reservations, setReservations] = useState<Reservation[]>([]);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        const getReservations = async () => {
            setLoading(true);
            if(!user || !user?.csrf) {
                setError("User not authenticated or CSRF token missing.");
                return;
            }
            getUserReservations()
                .then((result) => setReservations(result))
                .catch((err) => setError(err.message));
            setLoading(false);
        }

        getReservations();
    }, []);

    const updateReservationStatus = (
        reservation: Reservation,
        targetId: number,
        newStatus: Reservation['status']
    ): Reservation => {
        return reservation.id === targetId
            ? { ...reservation, status: newStatus }
            : reservation;
    };

    const handleCancelReservation = async (reservationId: number) => {
        try {
            if(!user || !user?.csrf) {
                setError("User not authenticated or CSRF token missing.");
                return;
            }
            await cancelReservation(reservationId, user.csrf);
            setReservations(
                reservations.map(reservation =>
                    updateReservationStatus(reservation, reservationId, 'CANCELLED')
                )
            );
        } catch {
            setError('Failed to cancel reservation. Please try again.');
        }
    };

    const handlePickUpVehicle = async (reservationId: number) => {
        setError(null);
        if(!user || !user?.csrf) {
            setError("User not authenticated or CSRF token missing.");
            return;
        }
        try {
            const reservation = reservations.find(res => res.id === reservationId);
            if (!reservation) {
                setError('Reservation not found');
                return;
            }

            console.log(reservation);

            await pickUpVehicle(reservationId, user.csrf);

            setReservations(
                reservations.map(reservation =>
                    updateReservationStatus(reservation, reservationId, 'PICK_UP')
                )
            );
        } catch (error) {
            if (error instanceof Error) {
                setError(error.message || 'Failed to process vehicle pick up. Please try again.');
            } else {
                setError('Failed to process vehicle pick up. Please try again.');
            }
        }
    };

    const handleDropOffVehicle = async (reservationId: number) => {
        setError(null);
        if(!user || !user?.csrf) {
            setError("User not authenticated or CSRF token missing.");
            return;
        }
        try {
            const reservation = reservations.find(res => res.id === reservationId);
            if (!reservation) {
                setError('Reservation not found');
                return;
            }
            console.log(reservation);
            await dropOffVehicle(reservationId, user.csrf);

            setReservations(
                reservations.map(reservation =>
                    updateReservationStatus(reservation, reservationId, 'DROPPED_OFF')
                )
            );
        } catch (error) {
            if (error instanceof Error) {
                setError(error.message || 'Failed to process vehicle drop off. Please try again.');
            } else {
                setError('Failed to process vehicle drop off. Please try again.');
            }
        }
    };

    if(loading && !error || isLoggingOut) {
        return (
            <div className="carousel-container d-flex flex-row justify-content-center align-items-center">
                <Spinner animation="border" role="status" className="loading-spinner" />
            </div>
        )
    }

    return (
        <div className="car-rental-container">
            <div className="hero-section-junior">
                <div className="hero-overlay">
                    <h1 className="hero-title">My Reservations</h1>
                    <div className="hero-features">
                        <div className="feature">
                            <Home />
                            <a href={"/ui/"} className="feature-link">Home</a>
                        </div>
                        <div className="feature">
                            <CalendarCheck2 />
                            <a href={"/ui/reservation"}>Book Vehicle</a>
                        </div>
                        <div className="feature">
                            <CheckSquare2 />
                            <a href={"/ui/myreservations"}>My Reservations</a>
                        </div>
                        <div className="feature">
                            <Car />
                            <a href={"/ui/vehicles"} className="feature-link">Vehicles Catalogue</a>
                        </div>
                        <div className="feature">
                            <Key />
                            {<a onClick={logout} className="feature-link">Logout</a>}
                        </div>
                    </div>
                </div>
            </div>
            {/* My reservations */}
            <div className="results-section-junior">
                <div className="results-container-junior mt-3">
                    {reservations.map((reservation, index) => (
                        <div key={reservation.id} className="vehicle-card" style={{ animationDelay: `${index * 0.1}s` }}>
                            <div className="vehicle-image">
                                <img src={`/ui/${reservation.vehicle.modelBrand.toLowerCase()}.jpg`} alt={`${reservation.vehicle.modelBrand} ${reservation.vehicle.modelName}`} />
                            </div>
                            <div className="vehicle-info">
                                <div className="vehicle-header">
                                    <h4>{reservation.vehicle.modelBrand} {reservation.vehicle.modelName}</h4>
                                    {reservation.vehicle.price && <div className="price">
                                        €{reservation.vehicle.price * calculateDays(reservation.startDate, reservation.endDate)}
                                    </div>}
                                </div>
                                <div className="vehicle-details">
                                    <div className="detail">
                                        <Settings size={16} />
                                        <span>{reservation.vehicle.kilometers.toLocaleString()} km</span>
                                    </div>
                                    <div className="detail">
                                        <Calendar />
                                        <span>{reservation.startDate} - {reservation.endDate}</span>
                                    </div>
                                </div>
                                <div className="d-flex flex-row reservation-operations justify-content-between">
                                    {
                                        reservation.status === 'DROPPED_OFF'
                                            ? <span className="badge bg-success">Reservation Completed</span>
                                            : reservation.status === 'CANCELLED'
                                                ? <span className="badge bg-danger">Reservation Cancelled</span>
                                                : <>
                                                    <div>
                                                        <button
                                                            className="operation-button-success"
                                                            onClick={() => handlePickUpVehicle(reservation.id)}
                                                            disabled={reservation.status !== 'COMPLETED' || !isToday(reservation.startDate)}
                                                        >
                                                            {reservation.status === 'PICK_UP' ? "Picked up" : "Pick up"}
                                                        </button>
                                                        <button
                                                            className="mx-2 operation-button-info"
                                                            onClick={() => handleDropOffVehicle(reservation.id)}
                                                            disabled={reservation.status !== 'PICK_UP'}
                                                        >
                                                            Drop off
                                                        </button>
                                                    </div>
                                                    <button
                                                        className="btn btn-danger"
                                                        onClick={() => handleCancelReservation(reservation.id)}
                                                        disabled={reservation.status === 'PICK_UP'}
                                                    >
                                                        Cancel
                                                    </button>
                                                </>
                                    }
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}

export default MyReservations;