import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Container, Card, Alert, Button, Row, Col, Spinner } from 'react-bootstrap';
import { CheckCircle, Calendar, Car, CreditCard } from 'lucide-react';
import {BookingResponse, Vehicle} from "../../miscs/types.ts";
import {getReservationById} from "../../API.ts";

const PaymentSuccess: React.FC = () => {
    const { reservationId } = useParams<{ reservationId: string }>();
    const navigate = useNavigate();

    const [reservation, setReservation] = useState<BookingResponse | null>(null);
    const [vehicle, setVehicle] = useState<Vehicle | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        const fetchReservationDetails = async () => {
            if (!reservationId) {
                setError('No reservation ID provided');
                setLoading(false);
                return;
            }

            try {
                const reservationData = await getReservationById(parseInt(reservationId));
                if(reservationData.vehicle.id){
                    setReservation(reservationData);
                    setVehicle(reservationData.vehicle);
                }else {
                    setError("Failed to fetch vehicle details");
                }
            } catch (err) {
                setError('Failed to fetch reservation details');
            } finally {
                setLoading(false);
            }
        };

        fetchReservationDetails();
    }, [reservationId]);

    const calculateDays = (startDate: string, endDate: string): number => {
        const start = new Date(startDate);
        const end = new Date(endDate);
        const timeDiff = end.getTime() - start.getTime();
        return Math.ceil(timeDiff / (1000 * 3600 * 24));
    };

    const formatDate = (dateString: string): string => {
        return new Date(dateString).toLocaleDateString('en-US', {
            weekday: 'long',
            year: 'numeric',
            month: 'long',
            day: 'numeric'
        });
    };

    if (loading) {
        return (
            <Container className="my-5 text-center">
                <Spinner animation="border" role="status" className="mb-3">
                    <span className="visually-hidden">Loading...</span>
                </Spinner>
                <p>Loading your booking details...</p>
            </Container>
        );
    }

    if (error || !reservation) {
        return (
            <Container className="my-5">
                <Alert variant="danger" className="text-center">
                    <h4>Unable to Load Booking Details</h4>
                    <p>{error || 'Reservation not found'}</p>
                    <Button variant="primary" onClick={() => navigate('/')}>
                        Return to Home
                    </Button>
                </Alert>
            </Container>
        );
    }

    return (
        <Container className="my-5">
            <div className="text-center mb-4">
                <CheckCircle size={64} className="text-success mb-3" />
                <h1 className="text-success">Payment Successful!</h1>
                <p className="text-muted">Your vehicle booking has been confirmed</p>
            </div>

            <Row className="justify-content-center">
                <Col md={8} lg={6}>
                    <Card className="shadow-sm">
                        <Card.Header className="bg-success text-white">
                            <h4 className="mb-0">
                                <CreditCard className="me-2" size={20} />
                                Booking Confirmation
                            </h4>
                        </Card.Header>
                        <Card.Body>
                            <div className="mb-4">
                                <Alert variant="success" className="border-0">
                                    <strong>Reservation ID:</strong> #{reservation.id}
                                    <br />
                                    <strong>Status:</strong> {reservation.status}
                                </Alert>
                            </div>

                            <Row>
                                <Col md={6}>
                                    <div className="mb-3">
                                        <h6 className="text-primary">
                                            <Car className="me-2" size={18} />
                                            Vehicle Details
                                        </h6>
                                        <div className="ps-3">
                                            <div><strong>Brand:</strong> {vehicle?.modelBrand}</div>
                                            <div><strong>Brand:</strong> {vehicle?.modelName}</div>
                                            <div><strong>License Plate:</strong> {vehicle?.licensePlate}</div>
                                            <div><strong>VIN:</strong> {vehicle?.vin}</div>
                                        </div>
                                    </div>
                                </Col>
                                <Col md={6}>
                                    <div className="mb-3">
                                        <h6 className="text-primary">
                                            <Calendar className="me-2" size={18} />
                                            Rental Period
                                        </h6>
                                        <div className="ps-3">
                                            <div><strong>Start:</strong> {formatDate(reservation.startDate)}</div>
                                            <div><strong>End:</strong> {formatDate(reservation.endDate)}</div>
                                            <div>
                                                <strong>Duration:</strong> {calculateDays(reservation.startDate, reservation.endDate)} days
                                            </div>
                                        </div>
                                    </div>
                                </Col>
                            </Row>

                            {reservation.totalPrice && (
                                <div className="mb-3">
                                    <h6 className="text-primary">Payment Summary</h6>
                                    <div className="ps-3">
                                        <div className="d-flex justify-content-between">
                                            <span>Total Amount:</span>
                                            <strong>${reservation.totalPrice}</strong>
                                        </div>
                                        <div className="d-flex justify-content-between text-success">
                                            <span>Payment Status:</span>
                                            <strong>✓ Paid</strong>
                                        </div>
                                    </div>
                                </div>
                            )}
                        </Card.Body>
                        <Card.Footer className="text-center">
                            <Button
                                variant="primary"
                                className="me-2"
                                onClick={() => window.location.href = '/ui/reservation'}
                            >
                                Book Another Vehicle
                            </Button>
                        </Card.Footer>
                    </Card>
                </Col>
            </Row>
        </Container>
    );
};

export default PaymentSuccess;