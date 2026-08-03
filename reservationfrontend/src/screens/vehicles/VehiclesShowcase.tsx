import React, {useEffect, useRef, useState} from "react";
import {useAuth} from "../../App.tsx";
import {FetchVehiclesParams, UserRole, Vehicle} from "../../miscs/types.ts";
import {deleteVehicle, getVehicles} from "../../API.ts";
import {Alert, Badge, Form, Spinner} from "react-bootstrap";
import "../../style/CarModelsShowcase.css";
import {CheckSquare2, LogOut, XSquare} from "lucide-react";
import {getVehicleStatusColorClass} from "../../miscs/helper.ts";
import {FilterModal} from "./FilterModal.tsx";
import AddVehicleModal, {AddVehicleRef} from "./AddVehicleModal.tsx";
import UpdateVehicleModal, {UpdateVehicleModalRef} from "./UpdateVehicleModal.tsx";


const VehiclesShowcase: React.FC = () => {
    const { user, logout } = useAuth();
    const [vehicles, setVehicles] = useState<Vehicle[]>([]);
    const [currentIndex, setCurrentIndex] = useState(0);
    const [selectedVehicle, setSelectedVehicle] = useState<Vehicle | null>(null);
    const [searchVehicleId, setSearchVehicleId] = useState<number | null>(null);
    const [showModal, setShowModal] = useState(false);
    const [filterModal, setFilterModal] = useState(false);
    const [modalType, setModalType] = useState<'add' | 'edit' | 'delete'>('add');
    const [containerWidth, setContainerWidth] = useState(1200);
    const carouselRef = useRef<HTMLDivElement>(null);
    const [error, setError] = useState<string | null>(null);
    const [limit, setLimit] = useState<number | undefined>(10);
    const [page, setPage] = useState<number>(0);
    const [sort, setSort] = useState<string | undefined>("id,asc");
    const [modelBrand, setModelBrand] = useState<string | undefined>(undefined);
    const [status, setStatus] = useState<string | undefined>(undefined);
    const [needsCleaning, setNeedsCleaning] = useState<boolean | undefined>(undefined);
    const [needsRepair, setNeedsRepair] = useState<boolean | undefined>(undefined);
    const [minKilometers, setMinKilometers] = useState<string | undefined>(undefined);
    const [maxKilometers, setMaxKilometers] = useState<string | undefined>(undefined);
    const [loading, setLoading] = useState<boolean>(true);
    const [deleteVehicleOutcome, setDeleteVehicleOutcome] = useState<boolean | null>(null);
    const addVehicleRef = useRef<AddVehicleRef>(null);
    const updateVehicleRef = useRef<UpdateVehicleModalRef>(null);

    const addVehicle = () => {addVehicleRef.current?.submitExternally();};
    const updateVehicle = () => {updateVehicleRef.current?.submit();};

    const totalVehicles = vehicles.length;
    const vehicleWidth = 300;
    const cardSpacing = 50;

    const getAllVehicles = async () => {
        setLoading(true);
        const minKm = minKilometers !== undefined ? parseInt(minKilometers) : 0;
        const maxKm = maxKilometers !== undefined ? parseInt(maxKilometers) : 300000;
        const params: FetchVehiclesParams = {
            ...(limit !== undefined && { limit }),
            ...(page !== undefined && { page }),
            ...(sort && { sort }),
            ...(status && { status }),
            ...(needsCleaning !== undefined && { needsCleaning }),
            ...(needsRepair !== undefined && { needsRepair }),
            ...({ minKm }),
            ...({ maxKm }),
        };

        try {
            const response = await getVehicles(params);
            setVehicles(response.content || []);
        } catch {
            setError("An unknown error occurred");
        }finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        setLoading(true);
        getAllVehicles()
            .then(() => setLoading(false));
    }, []);

    useEffect(() => {
        if (vehicles.length > 0 && !selectedVehicle) {
            setSelectedVehicle(vehicles[0]);
        }
    }, [vehicles, selectedVehicle]);

    useEffect(() => {
        const updateWidth = () => {
            setContainerWidth(window.innerWidth);
        };

        updateWidth();
        window.addEventListener('resize', updateWidth);
        return () => window.removeEventListener('resize', updateWidth);
    }, []);

    const handleNext = () => {
        setDeleteVehicleOutcome(null);
        setCurrentIndex((prev) => (prev + 1) % totalVehicles);
        setSelectedVehicle(vehicles[(currentIndex + 1) % totalVehicles]);
    };

    const handlePrev = () => {
        setDeleteVehicleOutcome(null);
        setCurrentIndex((prev) => (prev - 1 + totalVehicles) % totalVehicles);
        setSelectedVehicle(vehicles[(currentIndex - 1 + totalVehicles) % totalVehicles]);
    };

    const handleCarClick = (index: number) => {
        setDeleteVehicleOutcome(null);
        setCurrentIndex(index);
        setSelectedVehicle(vehicles[index]);
    };

    const handleDeleteVehicle = () => {
        if(selectedVehicle && selectedVehicle.id && user?.csrf) {
            deleteVehicle(selectedVehicle.id.toString(), user.csrf)
                .then(() => {
                    setVehicles(prevVehicles =>
                        prevVehicles.filter(vehicle => vehicle.id !== selectedVehicle.id)
                    );
                    setDeleteVehicleOutcome(true);
                    setCurrentIndex(currentIndex => (currentIndex - 1));
                })
                .catch(() => setDeleteVehicleOutcome(false))
        }
    }

    const openModal = (type: 'add' | 'edit' | 'delete', vehicle?: Vehicle) => {
        setModalType(type);
        if (vehicle) setSelectedVehicle(vehicle);
        setShowModal(true);
    };

    const closeModal = () => {
        setShowModal(false);
        setSelectedVehicle(vehicles[currentIndex] || null);
    };

    if(loading && !error) {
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
                    <h2>Error Loading Vehicles</h2>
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
                                    placeholder="Search by Vehicle ID"
                                    min={1}
                                    onChange={(e) => {
                                        const value = e.target.value;
                                        setSearchVehicleId(value === '' ? null : Number(value));
                                    }}
                                />
                            </Form>
                            <button className="btn btn-secondary mx-2" onClick={() => setFilterModal(true)}>Filters</button>
                        </div>
                        <div className="d-flex flex-row align-items-center">
                            <a href="/ui/" className="mx-2">Home</a>
                            {user && [UserRole.MANAGER, UserRole.FLEET_MANAGER].includes(user.role) && <a href="/ui/carModels" className="mx-2">Car Models</a>}
                            <a href="/ui/vehicles" className="mx-2 current-page">Vehicles</a>
                            {user && user.role === UserRole.CUSTOMER && <a href="/ui/reservation" className="mx-2">Reservation</a>}
                            {user && user.role === UserRole.CUSTOMER && <a href="/ui/myreservations" className="mx-2">My Reservations</a>}
                            {user && [UserRole.MANAGER, UserRole.FLEET_MANAGER].includes(user.role) && <a href={"/ui/maintenances"} className="mx-2">Maintenances</a>}
                            {user && [UserRole.MANAGER, UserRole.FLEET_MANAGER].includes(user.role) && <a href={"/ui/notes"} className="mx-2">Notes</a>}
                            {!user && <a onClick={() => window.location.href = "http://localhost:8084/me"} className="mx-2">Login</a>}
                            {user && user.role === UserRole.CUSTOMER && <a  className="mx-2" onClick={()=>{window.open('http://localhost:9094/realms/car-rental-system/account')}}>Edit Profile</a>}                            {user && <a onClick={logout} className="mx-2 text-danger"><LogOut /></a>}
                        </div>
                    </div>
                    <h1 className="title">Car Rental</h1>
                    <p className="subtitle">Discover our vehicles</p>
                </header>

                <div className="carousel-container" ref={carouselRef}>
                    <div
                        className="carousel-track"
                        style={{
                            transform: `translateX(${-currentIndex * (vehicleWidth + cardSpacing) + containerWidth / 2 - vehicleWidth / 2}px)`
                        }}
                    >
                        {(() => {
                            const filteredCars = searchVehicleId !== null
                                ? vehicles.filter(vehicle => vehicle.id === searchVehicleId)
                                : vehicles;

                            return filteredCars.length > 0
                                ? filteredCars.map((vehicle, index) => {
                                    const isSearching = searchVehicleId !== null;
                                    const originalIndex = isSearching
                                        ? vehicles.findIndex(c => c.id === vehicle.id)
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
                                            key={vehicle.id}
                                            className={`car-card ${isCenter ? 'active' : ''}`}
                                            style={{
                                                transform: `translateY(${yOffset}px) rotateY(${rotateY}deg) scale(${scale})`,
                                                opacity,
                                                left: `${effectiveIndex * (vehicleWidth + cardSpacing)}px`,
                                                zIndex: isCenter ? 10 : Math.max(1, 10 - distanceFromCenter),
                                                '--y-offset': `${yOffset}px`,
                                                '--rotate-y': `${rotateY}deg`
                                            } as React.CSSProperties}
                                            onClick={() => handleCarClick(isSearching ? originalIndex : index)}
                                        >
                                            <div className="car-image">
                                                <img src={`/ui/${vehicle.modelBrand.toLowerCase()}.jpg`} alt={`${vehicle.modelBrand} ${vehicle.modelName}`} />
                                            </div>
                                            <div className="car-info">
                                                <h3>{vehicle.modelBrand} {vehicle.modelName}</h3>
                                                <p className="kilometers">{vehicle.kilometers} km</p>
                                                <Badge bg={getVehicleStatusColorClass(vehicle.status)}>{vehicle.status}</Badge>
                                            </div>
                                        </div>
                                    );
                                })
                                : (
                                    <div className="text-center">
                                        <h3>
                                            {error ||
                                                (searchVehicleId !== null ? `Vehicle with ID ${searchVehicleId} not found.` : 'No vehicles available at the moment.')
                                            }
                                        </h3>
                                    </div>
                                );
                        })()}
                    </div>

                    {vehicles.length > 1 && !searchVehicleId && (
                        <>
                            <button className="nav-btn prev" onClick={handlePrev}>‹</button>
                            <button className="nav-btn next" onClick={handleNext}>›</button>
                        </>
                    )}
                </div>

                {selectedVehicle && vehicles.length > 0 && (
                    <div className="details-panel mb-3">
                        {deleteVehicleOutcome !== null && <Alert variant={deleteVehicleOutcome ? "success" : "danger"}>{deleteVehicleOutcome ? "Vehicle deleted" : "Failed to delete vehicle."}</Alert>}
                        <div className="details-content">
                            <h2>{selectedVehicle.modelBrand} {selectedVehicle.modelName}</h2>
                            <div className="specs-grid">
                                <div className="spec-item">
                                    <span className="label">License Plate:</span>
                                    <span className="value">{selectedVehicle.licensePlate}</span>
                                </div>
                                <div className="spec-item">
                                    <span className="label">Vin:</span>
                                    <span className="value">{selectedVehicle.vin}</span>
                                </div>
                                <div className="spec-item">
                                    <span className="label">Needs Cleaning:</span>
                                    {selectedVehicle.needsCleaning ? <CheckSquare2 style={{color: "green"}}/> : <XSquare style={{color: "red"}}/>}
                                </div>
                                <div className="spec-item">
                                    <span className="label">Needs Repairing:</span>
                                    {selectedVehicle.needsRepair ? <CheckSquare2 style={{color: "green"}}/> : <XSquare style={{color: "red"}}/>}
                                </div>
                            </div>
                        </div>
                    </div>
                )}

                {
                    vehicles.length > 0 && (user?.role === UserRole.MANAGER || user?.role === UserRole.FLEET_MANAGER) && <div className="action-buttons">
                        <button className="action-btn add" onClick={() => openModal('add')}>
                            Add Vehicle
                        </button>
                        <button className="action-btn edit" onClick={() => openModal('edit', selectedVehicle || undefined)}>
                            Edit Vehicle
                        </button>
                        <button className="action-btn delete" onClick={() => handleDeleteVehicle()}>
                            Delete
                        </button>
                    </div>
                }

                {showModal && (
                    <div className="modal-overlay" onClick={closeModal}>
                        <div className="modal-content" onClick={(e) => e.stopPropagation()}>
                            <div className="modal-header">
                                <h3>
                                    {modalType === 'add' && 'Add New Vehicle'}
                                    {modalType === 'edit' && 'Edit Vehicle'}
                                    {modalType === 'delete' && 'Delete Vehicle'}
                                </h3>
                                <button className="close-btn" onClick={closeModal}>×</button>
                            </div>
                            <div className="modal-body">
                                {modalType === 'delete' ? (
                                    <div className="delete-confirmation">
                                        <p>Are you sure you want to delete {selectedVehicle?.modelBrand} {selectedVehicle?.modelName}?</p>
                                        <div className="modal-actions">
                                            <button className="btn-danger">Delete</button>
                                            <button className="btn-secondary" onClick={closeModal}>Cancel</button>
                                        </div>
                                    </div>
                                ) : (
                                    <div className="car-form">

                                        {modalType === 'add' && <AddVehicleModal ref={addVehicleRef} />}
                                        {modalType === 'edit' && selectedVehicle && <UpdateVehicleModal ref={updateVehicleRef} vehicle={selectedVehicle} />}

                                        <div className="modal-actions">
                                            <button className="btn-primary" onClick={() => {
                                                modalType === 'add'
                                                    ? addVehicle()
                                                    : modalType === 'edit'
                                                        ? updateVehicle()
                                                        : closeModal();

                                            }}>
                                                {modalType === 'add' ? 'Add Vehicle' : modalType === 'edit' ? 'Save Changes' : 'Close'}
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
                    limit={limit}
                    setLimit={setLimit}
                    sort={sort}
                    setSort={setSort}
                    modelBrand={modelBrand}
                    setModelBrand={setModelBrand}
                    minKilometers={minKilometers}
                    setMinKilometers={setMinKilometers}
                    maxKilometers={maxKilometers}
                    setMaxKilometers={setMaxKilometers}
                    status={status}
                    setStatus={setStatus}
                    needsCleaning={needsCleaning}
                    setNeedsCleaning={setNeedsCleaning}
                    needsRepair={needsRepair}
                    setNeedsRepair={setNeedsRepair}
                    getVehicles={getAllVehicles}
                    setError={setError}
                />
            </div>
    )
}

export default VehiclesShowcase;