import React, {useEffect, useRef, useState} from 'react';
import '../../style/CarModelsShowcase.css';
import {deleteCarModel, fetchCarModels} from "../../API.ts";
import {Alert, Form, Spinner} from "react-bootstrap";
import {CarModel, EngineType, TransmissionType, UserRole} from "../../miscs/types.ts";
import {FilterModal} from "./FilterModal.tsx";
import AddCarModal, {AddCarRef} from "./AddCarModal.tsx";
import UpdateCarModal, {UpdateCarModalRef} from './UpdateCarModal.tsx';
import {useAuth} from "../../App.tsx";
import {LogOut} from "lucide-react";

const CarModelsShowcase: React.FC = () => {
    const { user, logout, isLoggingOut } = useAuth();
    const [carModels, setCarModels] = useState<CarModel[]>([]);
    const [currentIndex, setCurrentIndex] = useState(0);
    const [selectedCar, setSelectedCar] = useState<CarModel | null>(null);
    const [searchCarId, setSearchCarId] = useState<number | null>(null);
    const [showModal, setShowModal] = useState(false);
    const [filterModal, setFilterModal] = useState(false);
    const [modalType, setModalType] = useState<'add' | 'edit' | 'view' | 'delete'>('view');
    const [containerWidth, setContainerWidth] = useState(1200);
    const carouselRef = useRef<HTMLDivElement>(null);
    const [loading, setLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);
    const [deleteCarOutcome, setDeleteCarOutcome] = useState<boolean | null>(null)
    const [limit, setLimit] = useState<number | undefined>(10);
    const [page, setPage] = useState<number>(0);
    const [brand, setBrand] = useState<string | undefined>(undefined);
    const [year, setYear] = useState<number | undefined>(undefined);
    const [segment, setSegment] = useState<string | undefined>(undefined);
    const [transmissionType, setTransmissionType] = useState<TransmissionType | undefined>(undefined);
    const [engineType, setEngineType] = useState<EngineType | undefined>(undefined);
    const [minPrice, setMinPrice] = useState<number | undefined>(undefined);
    const [maxPrice, setMaxPrice] = useState<number | undefined>(undefined);
    const addCarRef = useRef<AddCarRef>(null);
    const updateCarRef = useRef<UpdateCarModalRef>(null);

    const addCarModelRef = () => {addCarRef.current?.submitExternally();};
    const updateCarModelRef = () => {updateCarRef.current?.submit();};

    const totalCars = carModels.length;
    const cardWidth = 300;
    const cardSpacing = 50;
    useEffect(() => {
        getAllCars(limit, page)
    }, []);

    const getAllCars = async (
        limit?: number,
        page?: number,
        brand?: string,
        segment?: string,
        transmissionType?: string,
        engineType?: string,
        minPrice?: number,
        maxPrice?: number,
        year?: number
    ) => {
        setLoading(true);
        const params = {
            ...(limit !== undefined && { limit: limit }),
            ...(page !== undefined && { page }),
            ...(brand && { brand }),
            ...(segment && { segment }),
            ...(transmissionType && { transmissionType }),
            ...(engineType && { engineType }),
            ...(minPrice !== undefined && { minPrice }),
            ...(maxPrice !== undefined && { maxPrice }),
            ...(year !== undefined && { year }),
            sort: "id,desc"
        };

        fetchCarModels(params)
            .then((response) => {
                setCarModels(response.content || []);
            })
            .catch((error) => {
                setError(error.message);
            })
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        const updateWidth = () => {
            setContainerWidth(window.innerWidth);
        };

        updateWidth();
        window.addEventListener('resize', updateWidth);
        return () => window.removeEventListener('resize', updateWidth);
    }, []);

    useEffect(() => {
        if (carModels.length > 0 && !selectedCar) {
            setSelectedCar(carModels[0]);
        }
    }, [carModels, selectedCar]);

    const handleDeleteCar = async () => {
        if(selectedCar && selectedCar.id && user && user.csrf) {
            deleteCarModel(selectedCar.id.toString(), user.csrf)
                .then(() => {setDeleteCarOutcome(true)})
                .catch(() => {setDeleteCarOutcome(false)})
                .finally(() => window.location.reload());
        }else {
            setDeleteCarOutcome(false);
        }
    }

    const handleNext = () => {
        setDeleteCarOutcome(null);
        setCurrentIndex((prev) => (prev + 1) % totalCars);
        setSelectedCar(carModels[(currentIndex + 1) % totalCars]);
    };

    const handlePrev = () => {
        setDeleteCarOutcome(null);
        setCurrentIndex((prev) => (prev - 1 + totalCars) % totalCars);
        setSelectedCar(carModels[(currentIndex - 1 + totalCars) % totalCars]);
    };

    const handleCarClick = (index: number) => {
        setDeleteCarOutcome(null);
        setCurrentIndex(index);
        setSelectedCar(carModels[index]);
    };

    const openModal = (type: 'add' | 'edit' | 'view' | 'delete', car?: CarModel) => {
        setModalType(type);
        if (car) setSelectedCar(car);
        setShowModal(true);
    };

    const closeModal = () => {
        setShowModal(false);
        setSelectedCar(carModels[currentIndex] || null);
    };

    if(loading && !error || isLoggingOut) {
        return (
            <div className="carousel-container d-flex flex-row justify-content-center align-items-center">
                <Spinner animation="border" role="status" className="loading-spinner" />
            </div>
        )
    }


    return (
        (error && !loading)
            ? (
                <div className="error-message">
                    <h2>Error Loading Cars</h2>
                    <p>{error}</p>
                </div>
            )
            : <div className="car-showcase">
            {/* Header */}
            <header className="showcase-header">
                <div className="d-flex flex-row justify-content-between align-items-baseline">
                    <div className="d-flex flex-row">
                        <Form>
                            <Form.Control
                                className="search-form"
                                type="number"
                                placeholder="Search by Car ID"
                                min={1}
                                onChange={(e) => {
                                    const value = e.target.value;
                                    setSearchCarId(value === '' ? null : Number(value));
                                }}
                            />
                        </Form>
                        <button className="btn btn-secondary mx-2" onClick={() => setFilterModal(true)}>Filters</button>
                    </div>
                    <div className="d-flex flex-row align-items-center">
                        <a href="/ui/" className="mx-2">Home</a>
                        <a href="/ui/carModels" className="current-page mx-2">Car Models</a>
                        <a href="/ui/vehicles" className="mx-2">Vehicles</a>
                        {user && user.role === UserRole.CUSTOMER && <a href="/ui/reservation" className="mx-2">Reservation</a>}
                        {user && user.role === UserRole.CUSTOMER && <a href="/ui/myreservations" className="mx-2">My Reservations</a>}
                        {user && [UserRole.MANAGER, UserRole.FLEET_MANAGER].includes(user.role) && <a href={"/ui/maintenances"} className="mx-2">Maintenances</a>}
                        {user && [UserRole.MANAGER, UserRole.FLEET_MANAGER].includes(user.role) && <a href={"/ui/notes"} className="mx-2">Notes</a>}
                        {!user && <a href="/login" className="mx-2">Login</a>}
                        {user && <a onClick={logout} className="mx-2 text-danger"><LogOut /></a>}
                    </div>
                </div>
                <h1 className="title">Car Rental</h1>
            </header>

            <div className="carousel-container" ref={carouselRef}>
                <div
                    className="carousel-track"
                    style={{
                        transform: `translateX(${-currentIndex * (cardWidth + cardSpacing) + containerWidth / 2 - cardWidth / 2}px)`
                    }}
                >
                    {(() => {
                        const filteredCars = searchCarId !== null
                            ? carModels.filter(car => car.id === searchCarId)
                            : carModels;

                        return filteredCars.length > 0
                            ? filteredCars.map((car, index) => {
                                const isSearching = searchCarId !== null;
                                const originalIndex = isSearching
                                    ? carModels.findIndex(c => c.id === car.id)
                                    : index;

                                const effectiveIndex = isSearching ? currentIndex : originalIndex;
                                const distanceFromCenter = Math.abs(effectiveIndex - currentIndex);
                                const isCenter = effectiveIndex === currentIndex;
                                const scale = isCenter ? 1.1 : Math.max(0.8, 1 - distanceFromCenter * 0.1);
                                const opacity = isSearching ? 1 : Math.max(0.4, 1 - distanceFromCenter * 0.2);
                                const yOffset = isCenter ? -20 : Math.sin((effectiveIndex - currentIndex) * 0.5) * 15;
                                const rotateY = (effectiveIndex - currentIndex) * 5;

                                return (
                                    <div
                                        key={car.id}
                                        className={`car-card ${isCenter ? 'active' : ''}`}
                                        style={{
                                            transform: `translateY(${yOffset}px) rotateY(${rotateY}deg) scale(${scale})`,
                                            opacity,
                                            left: `${effectiveIndex * (cardWidth + cardSpacing)}px`,
                                            zIndex: isCenter ? 10 : Math.max(1, 10 - distanceFromCenter),
                                            '--y-offset': `${yOffset}px`,
                                            '--rotate-y': `${rotateY}deg`
                                        } as React.CSSProperties}
                                        onClick={() => handleCarClick(isSearching ? originalIndex : index)}
                                    >
                                        <div className="car-image">
                                            <img src={`/ui/${car.brand.toLowerCase()}.jpg`} alt={`${car.brand} ${car.model}`} />
                                        </div>
                                        <div className="car-info">
                                            <h3>{car.brand} {car.model}</h3>
                                            <p className="year">{car.modelYear}</p>
                                            <p className="price">${car.rentalPricePerDay}/day</p>
                                        </div>
                                    </div>
                                );
                            })
                            : (
                                <div className="text-center">
                                    <h3>
                                        {error ||
                                            (searchCarId !== null ? `Car with ID ${searchCarId} not found.` : 'No cars available at the moment.')
                                        }
                                    </h3>
                                </div>
                            );
                    })()}
                </div>

                {carModels.length > 1 && (
                    <>
                        <button className="nav-btn prev" onClick={handlePrev}>‹</button>
                        <button className="nav-btn next" onClick={handleNext}>›</button>
                    </>
                )}
            </div>

            {selectedCar && carModels.length > 0 && (
                <div className="details-panel mb-3">
                    {deleteCarOutcome !== null && <Alert variant={deleteCarOutcome ? "success" : "danger"}>{deleteCarOutcome ? "Car deleted" : "Failed to delete car"}</Alert>}
                    <div className="details-content">
                        <h2>{selectedCar.brand} {selectedCar.model}</h2>
                        <div className="specs-grid">
                            <div className="spec-item">
                                <span className="label">Year:</span>
                                <span className="value">{selectedCar.modelYear}</span>
                            </div>
                            <div className="spec-item">
                                <span className="label">Engine:</span>
                                <span className="value">{selectedCar.engineType}</span>
                            </div>
                            <div className="spec-item">
                                <span className="label">Transmission:</span>
                                <span className="value">{selectedCar.transmissionType}</span>
                            </div>
                            <div className="spec-item">
                                <span className="label">Drivetrain:</span>
                                <span className="value">{selectedCar.drivetrain}</span>
                            </div>
                            <div className="spec-item">
                                <span className="label">Seats:</span>
                                <span className="value">{selectedCar.seatingCapacity}</span>
                            </div>
                            <div className="spec-item">
                                <span className="label">Doors:</span>
                                <span className="value">{selectedCar.numDoors}</span>
                            </div>
                        </div>
                        <div className="features">
                            <h4>Safety Features:</h4>
                            <div className="feature-tags">
                                {selectedCar.safetyFeatures.slice(0, 3).map((feature, idx) => (
                                    <span key={idx} className="tag">{feature}</span>
                                ))}
                            </div>
                        </div>
                    </div>
                </div>
            )}

                {
                    carModels.length > 0 && (user?.role === UserRole.MANAGER || user?.role === UserRole.FLEET_MANAGER) && <div className="action-buttons">
                        <button className="action-btn add" onClick={() => openModal('add')}>
                            Add Car
                        </button>
                        <button className="action-btn edit" onClick={() => openModal('edit', selectedCar || undefined)}>
                            Edit
                        </button>
                        <button className="action-btn delete" onClick={() => handleDeleteCar()}>
                            Delete
                        </button>
                    </div>
                }

            {showModal && (
                <div className="modal-overlay" onClick={closeModal}>
                    <div className="modal-content" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h3>
                                {modalType === 'add' && 'Add New Car'}
                                {modalType === 'edit' && 'Edit Car'}
                                {modalType === 'delete' && 'Delete Car'}
                            </h3>
                            <button className="close-btn" onClick={closeModal}>×</button>
                        </div>
                        <div className="modal-body">
                            {modalType === 'delete' ? (
                                <div className="delete-confirmation">
                                    <p>Are you sure you want to delete {selectedCar?.brand} {selectedCar?.model}?</p>
                                    <div className="modal-actions">
                                        <button className="btn-danger">Delete</button>
                                        <button className="btn-secondary" onClick={closeModal}>Cancel</button>
                                    </div>
                                </div>
                            ) : (
                                <div className="car-form">

                                    {modalType === 'add' && <AddCarModal ref={addCarRef} />}
                                    {modalType === 'edit' && selectedCar && <UpdateCarModal ref={updateCarRef} car={selectedCar} />}

                                    <div className="modal-actions">
                                        <button className="btn-primary" onClick={() => {
                                            modalType === 'add'
                                                ? addCarModelRef()
                                                : modalType === 'edit'
                                                    ? updateCarModelRef()
                                                    : closeModal();
                                        }}>
                                            {modalType === 'add' ? 'Add Car' : modalType === 'edit' ? 'Save Changes' : 'Close'}
                                        </button>
                                        <button className="btn-secondary" onClick={closeModal}>Cancel</button>
                                    </div>
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            )}
            <FilterModal
                show={filterModal}
                onClose={() => setFilterModal(false)}
                page={page}
                setPage={setPage}
                brand={brand}
                setBrand={setBrand}
                segment={segment}
                setSegment={setSegment}
                engineType={engineType}
                setEngineType={setEngineType}
                transmissionType={transmissionType}
                setTransmissionType={setTransmissionType}
                limit={limit}
                setLimit={setLimit}
                year={year}
                setYear={setYear}
                minPrice={minPrice}
                setMinPrice={setMinPrice}
                maxPrice={maxPrice}
                setMaxPrice={setMaxPrice}
                getAllCars={getAllCars}
                setError={setError}
            />
        </div>
    );
};

export default CarModelsShowcase;