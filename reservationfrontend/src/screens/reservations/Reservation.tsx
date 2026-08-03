import React, {useState, useRef, useLayoutEffect} from 'react';
import {
    Car,
    Calendar,
    Search,
    Users,
    Fuel,
    Settings,
    CreditCard,
    Home, Key, CalendarCheck2
} from 'lucide-react';
import "../../style/BookingStyle.css";
import {BookingRequest, BookingResponse, Vehicle} from "../../miscs/types.ts";
import {bookVehicle, getAvailableVehicles, payReservation} from "../../API.ts";
import {Alert, Spinner} from "react-bootstrap";
import {calculateDays} from "../../miscs/helper.ts";
import {useAuth} from "../../App.tsx";

const Reservation: React.FC = () => {
    const { user, logout, isLoggingOut } = useAuth();
    const [startDate, setStartDate] = useState('');
    const [endDate, setEndDate] = useState('');
    const [vehicles, setVehicles] = useState<Vehicle[]>([]);
    const [loading, setLoading] = useState(false);
    const [bookingError, setBookingError] = useState<string | null>(null);
    const [paymentError, setPaymentError] = useState<string | null>(null);
    const [selectedVehicle, setSelectedVehicle] = useState<Vehicle | null>(null);
    const [showPayment, setShowPayment] = useState(false);
    const [bookingResponse, setBookingResponse] = useState<BookingResponse | null>(null);
    const [processingBooking, setProcessingBooking] = useState(false);
    const [processingPayment, setProcessingPayment] = useState(false);

    const heroRef = useRef<HTMLDivElement>(null);
    const searchRef = useRef<HTMLDivElement>(null);
    const resultsRef = useRef<HTMLDivElement>(null);

    useLayoutEffect(() => {
        if(resultsRef.current){
            resultsRef.current.scrollIntoView({ behavior: 'smooth' });
        }
    }, [vehicles]);

    const searchVehicles = async () => {
        if (!startDate || !endDate) {
            alert('Please select both start and end dates');
            return;
        }

        setLoading(true);

        getAvailableVehicles(startDate, endDate)
            .then(response => {
                setVehicles(response)
            })
            .catch(error => setBookingError(error.message || 'Failed to fetch vehicles'))

        setLoading(false);
    };

    const startBooking = async (vehicle: Vehicle) => {
        setSelectedVehicle(vehicle);
        setProcessingBooking(true);
        if(!user?.csrf){
            setBookingError('User not authenticated. Please log in to book a vehicle.');
            setProcessingBooking(false);
            return;
        }
        if(startDate && endDate && vehicle.id) {
            const bookingData: BookingRequest = {
                vehicleId: vehicle.id,
                startDate: startDate,
                endDate: endDate,
            };

            bookVehicle(bookingData, user.csrf)
                .then((result) => {
                    setBookingResponse(result);
                    setShowPayment(true);
                    setProcessingBooking(false);
                })
                .catch((error) => {
                    setBookingError(error.message || 'Please select a vehicle and valid dates before booking.');
                    setProcessingBooking(false);
                })
        }else {
            setBookingError('Please select a vehicle and valid dates before booking.');
            setProcessingBooking(false);
        }
    };

    if(loading || isLoggingOut) {
        return (
            <div className="carousel-container d-flex flex-row justify-content-center align-items-center">
                <Spinner animation="border" role="status" className="loading-spinner" />
            </div>
        )
    }

    const handlePayment = async () => {
        if (!bookingResponse || !selectedVehicle) {
            setBookingError('No booking response available');
            return;
        }
        if(!user?.csrf){
            setPaymentError('User not authenticated. Please log in to pay for the booking.');
            return;
        }
        setProcessingPayment(true);
        payReservation(bookingResponse.id, user.csrf)
            .then((paypalLink) => window.location.href = paypalLink)
            .catch((error) => {
                setPaymentError(error.message || 'Failed to process payment');
                setProcessingPayment(false);
            });
    };

    return (
        <div className="car-rental-container">
            {/* Hero Section */}
            <div ref={heroRef} className="hero-section">
                <div className="hero-overlay">
                    <div className="hero-content">
                        <h1 className="hero-title">
                            Car Rental
                        </h1>
                        <p className="hero-subtitle">
                            Discover vehicles for your perfect journey
                        </p>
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
                                <CalendarCheck2 />
                                <a href={"/ui/myreservations"}>My Reservations</a>
                            </div>
                            <div className="feature">
                                <Car />
                                <a href={"/ui/vehicles"} className="feature-link">Vehicles Catalogue</a>
                            </div>
                            <div className="feature">
                                <Key />
                                <a onClick={logout} className="feature-link">Logout</a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            {/* Search Section */}
            <div ref={searchRef} className="search-section">
                <div className="search-container">
                    <h2 className="search-title">Find Available Vehicles</h2>
                    { bookingError && <Alert variant="danger" className="error-alert">{bookingError}</Alert>}
                    <div className="search-form">
                        <div className="date-inputs">
                            <div className="input-group">
                                <Calendar size={20} className="input-icon" />
                                <div className="input-wrapper">
                                    <label>Pick-up Date</label>
                                    <input
                                        type="date"
                                        value={startDate}
                                        onChange={(e) => setStartDate(e.target.value)}
                                        min={new Date().toISOString().split('T')[0]}
                                        className="date-input"
                                    />
                                </div>
                            </div>
                            <div className="input-group">
                                <Calendar size={20} className="input-icon" />
                                <div className="input-wrapper">
                                    <label>Return Date</label>
                                    <input
                                        type="date"
                                        value={endDate}
                                        onChange={(e) => setEndDate(e.target.value)}
                                        min={startDate || new Date().toISOString().split('T')[0]}
                                        className="date-input"
                                    />
                                </div>
                            </div>
                        </div>
                        <button
                            onClick={searchVehicles}
                            disabled={loading}
                            className="search-button"
                        >
                            {loading ? (
                                <>
                                    <div className="spinner"></div>
                                    Searching...
                                </>
                            ) : (
                                <>
                                    <Search size={20} />
                                    Search Vehicles
                                </>
                            )}
                        </button>
                    </div>
                </div>
            </div>

            {/* Results Section */}
            {vehicles.length > 0 && (
                <div ref={resultsRef} className="results-section">
                    <div className="results-container">
                        <h3 className="results-title">Available Vehicles ({vehicles.length})</h3>
                        <div className="vehicles-grid">
                            {vehicles.map((vehicle, index) => (
                                <div key={vehicle.id} className="vehicle-card" style={{ animationDelay: `${index * 0.1}s` }}>
                                    <div className="vehicle-image">
                                        <img src={`/ui/${vehicle.modelBrand.toLowerCase()}.jpg`} alt={`${vehicle.modelBrand} ${vehicle.modelName}`} />
                                    </div>
                                    <div className="vehicle-info">
                                        <div className="vehicle-header">
                                            <h4>{vehicle.modelBrand} {vehicle.modelName}</h4>
                                            {vehicle.price && <div className="price">
                                                €{vehicle.price}
                                                <span>/day</span>
                                            </div>}
                                        </div>
                                        <div className="vehicle-details">
                                            <div className="detail">
                                                <Settings size={16} />
                                                <span>{vehicle.kilometers.toLocaleString()} km</span>
                                            </div>
                                            <div className="detail">
                                                <Users size={16} />
                                                <span>5 seats</span>
                                            </div>
                                            <div className="detail">
                                                <Fuel size={16} />
                                                <span>Automatic</span>
                                            </div>
                                        </div>
                                        <button
                                            onClick={() => startBooking(vehicle)}
                                            disabled={processingBooking}
                                            className="book-button"
                                        >
                                            {processingBooking && selectedVehicle?.id === vehicle.id ? (
                                                <>
                                                    <div className="spinner"></div>
                                                    Processing...
                                                </>
                                            ) : (
                                                'Book Now'
                                            )}
                                        </button>
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                </div>
            )}

            {/* Payment Modal */}
            {showPayment && selectedVehicle && selectedVehicle.price && (
                <div className="payment-overlay">
                    <div className="payment-modal">
                        {paymentError && <Alert variant="danger" className="error-alert">{paymentError}</Alert>}
                        <div className="payment-header">
                            <h3>Booking Summary</h3>
                            <button
                                onClick={() => setShowPayment(false)}
                                className="close-button"
                            >
                                ×
                            </button>
                        </div>
                        <div className="payment-content">
                            <div className="booking-details">
                                <img
                                    src={`/ui/${selectedVehicle.modelBrand.toLowerCase()}.jpg`}
                                    alt={`${selectedVehicle.modelBrand} ${selectedVehicle.modelName}`}
                                    className="payment-vehicle-image"
                                />
                                <div className="booking-info">
                                    <h4>{selectedVehicle.modelBrand} {selectedVehicle.modelName}</h4>
                                    <div className="booking-dates">
                                        <div>
                                            <strong>Pick-up:</strong> {new Date(startDate).toLocaleDateString()}
                                        </div>
                                        <div>
                                            <strong>Return:</strong> {new Date(endDate).toLocaleDateString()}
                                        </div>
                                        <div>
                                            <strong>Duration:</strong> {calculateDays(startDate, endDate)} days
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div className="price-breakdown">
                                <div className="price-row">
                                    <span>Vehicle rental ({calculateDays(startDate, endDate)} days)</span>
                                    <span>€{selectedVehicle.price * calculateDays(startDate, endDate)}</span>
                                </div>
                            </div>
                            <button
                                onClick={handlePayment}
                                disabled={processingPayment}
                                className="pay-button"
                            >
                                {
                                    processingPayment ? (
                                        <>
                                            <div className="spinner"></div>
                                            Processing Payment...
                                        </>
                                    ) : (
                                        <>
                                            <CreditCard size={20} />
                                            Pay with PayPal - €{selectedVehicle.price * calculateDays(startDate, endDate)}
                                        </>
                                    )
                                }
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Reservation;