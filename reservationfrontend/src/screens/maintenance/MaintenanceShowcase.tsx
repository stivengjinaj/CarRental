import React, { useState, useEffect, useRef } from 'react';
import 'bootstrap/dist/css/bootstrap.min.css';
import { gsap } from 'gsap';
import {FetchMaintenanceParams, MaintenanceRecord, UserRole} from "../../miscs/types.ts";
import '../../style/Maintenances.css';
import {addMaintenanceRecord, getMaintenanceRecords, updateMaintenanceRecord} from "../../API.ts";
import {useAuth} from "../../App.tsx";
import {LogOut} from "lucide-react";
import {Spinner} from "react-bootstrap";

const MaintenanceShowcase: React.FC = () => {
    const { user, logout, isLoggingOut } = useAuth();
    const [vehicleId, setVehicleId] = useState<string>('');
    const [maintenanceRecords, setMaintenanceRecords] = useState<MaintenanceRecord[]>([]);
    const [selectedRecord, setSelectedRecord] = useState<MaintenanceRecord | null>(null);
    const [showAddModal, setShowAddModal] = useState(false);
    const [showEditModal, setShowEditModal] = useState(false);
    const [showViewModal, setShowViewModal] = useState(false);
    const [showFilterModal, setShowFilterModal] = useState(false);
    const [loading, setLoading] = useState(false);
    const [searchFinished, setSearchFinished] = useState(false);
    const [error, setError] = useState<string>('');

    const [currentPage, setCurrentPage] = useState(1);
    const [recordsPerPage, setRecordsPerPage] = useState(10);
    const [totalMaintenances, setTotalMaintenances] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const [sortBy, setSortBy] = useState<string>('date');
    const [sortOrder] = useState<'asc' | 'desc'>('desc');

    const [maintenanceType, setMaintenanceType] = useState<string>('');
    const [startDate, setStartDate] = useState<string>('');
    const [endDate, setEndDate] = useState<string>('');

    const [tempFilters, setTempFilters] = useState({
        type: '',
        startDate: '',
        endDate: ''
    });

    const containerRef = useRef<HTMLDivElement>(null);
    const recordsRef = useRef<HTMLDivElement>(null);
    const searchRef = useRef<HTMLDivElement>(null);

    const [formData, setFormData] = useState<Omit<MaintenanceRecord, 'id'>>({
        type: '',
        date: '',
        description: '',
        vehicleId: 0
    });

    const getMaintenances = async () => {
        if (vehicleId.length === 0) return;

        setLoading(true);
        setError('');

        const params: FetchMaintenanceParams = {
            page: currentPage - 1,
            limit: recordsPerPage,
            sort: `${sortBy},${sortOrder}`
        };

        if (maintenanceType) params.type = maintenanceType;
        if (startDate) params.startDate = startDate;
        if (endDate) params.endDate = endDate;

        try {
            if(user && user.csrf){
                const response = await getMaintenanceRecords(vehicleId, user.csrf, params);
                setMaintenanceRecords(response.content);
                setTotalMaintenances(response.totalElements);
                setTotalPages(response.totalPages);
                setSearchFinished(true);
                animateRecords();
            } else throw new Error('User not authenticated or CSRF token missing');

        } catch (err: any) {
            setError(err.message || 'Failed to fetch maintenance records');
            setSearchFinished(true);
        } finally {
            setLoading(false);
        }
    };

    const fetchMaintenanceRecords = async () => {
        setCurrentPage(1);
        await getMaintenances();
    };

    useEffect(() => {
        if (vehicleId && searchFinished) {
            getMaintenances();
        }
    }, [currentPage, recordsPerPage, sortBy, sortOrder, maintenanceType, startDate, endDate]);

    const animateRecords = () => {
        gsap.fromTo('.maintenance-card',
            { opacity: 0, y: 30 },
            { opacity: 1, y: 0, duration: 0.6, stagger: 0.1 }
        );
    };

    const animateSearch = () => {
        gsap.fromTo(searchRef.current,
            { scale: 0.95, opacity: 0.8 },
            { scale: 1, opacity: 1, duration: 0.3 }
        );
    };

    useEffect(() => {
        gsap.fromTo(containerRef.current,
            { opacity: 0, y: 20 },
            { opacity: 1, y: 0, duration: 0.8 }
        );
    }, []);

    const handleSearch = () => {
        if (vehicleId && !isNaN(Number(vehicleId))) {
            fetchMaintenanceRecords();
            animateSearch();
        } else {
            setError('Please enter a valid vehicle ID');
        }
    };

    const resetForm = () => {
        setFormData({
            type: '',
            date: '',
            description: '',
            vehicleId: Number(vehicleId) || 0
        });
    };

    const handleAddRecord = () => {
        setFormData({
            type: '',
            date: '',
            description: '',
            vehicleId: Number(vehicleId) || 0
        });
        setShowAddModal(true);
    };

    const handleEditRecord = (record: MaintenanceRecord) => {
        setSelectedRecord(record);
        setFormData({
            type: record.type,
            date: record.date,
            description: record.description || '',
            vehicleId: record.vehicleId
        });
        setShowEditModal(true);
    };

    const handleViewRecord = (record: MaintenanceRecord) => {
        setSelectedRecord(record);
        setShowViewModal(true);
    };

    const submitForm = (isEdit: boolean = false) => {
        if(!user?.csrf){
            setError('User not authenticated or CSRF token missing');
            return;
        }

        if (!formData.type || !formData.date) {
            setError('Please fill in all required fields');
            return;
        }

        if (isEdit && selectedRecord && selectedRecord.id) {
            updateMaintenanceRecord(formData.vehicleId.toString(), selectedRecord.id.toString(), formData, user.csrf)
                .then(() => window.location.reload())
                .catch((error) => setError(error.message || 'Failed to update maintenance record'));
        } else {
            addMaintenanceRecord(formData.vehicleId.toString(), formData, user.csrf)
                .then(() => window.location.reload())
                .catch((error) => setError(error.message || 'Failed to add maintenance record'));
        }
    };

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    const handleRecordsPerPageChange = (limit: number) => {
        setRecordsPerPage(limit);
        setCurrentPage(1);
    };

    const handleShowFilters = () => {
        setTempFilters({
            type: maintenanceType,
            startDate: startDate,
            endDate: endDate
        });
        setShowFilterModal(true);
    };

    const handleApplyFilters = () => {
        setMaintenanceType(tempFilters.type);
        setStartDate(tempFilters.startDate);
        setEndDate(tempFilters.endDate);
        setCurrentPage(1);
        setShowFilterModal(false);
    };

    const handleClearFilters = () => {
        setTempFilters({
            type: '',
            startDate: '',
            endDate: ''
        });
        setMaintenanceType('');
        setStartDate('');
        setEndDate('');
        setCurrentPage(1);
        setShowFilterModal(false);
    };

    // Generate pagination numbers
    const getPaginationNumbers = () => {
        const delta = 2;
        const range = [];
        const rangeWithDots = [];

        for (let i = Math.max(2, currentPage - delta);
             i <= Math.min(totalPages - 1, currentPage + delta);
             i++) {
            range.push(i);
        }

        if (currentPage - delta > 2) {
            rangeWithDots.push(1, '...');
        } else {
            rangeWithDots.push(1);
        }

        rangeWithDots.push(...range);

        if (currentPage + delta < totalPages - 1) {
            rangeWithDots.push('...', totalPages);
        } else if (totalPages > 1) {
            rangeWithDots.push(totalPages);
        }

        return rangeWithDots;
    };

    if(isLoggingOut) {
        return (
            <div className="carousel-container d-flex flex-row justify-content-center align-items-center">
                <Spinner animation="border" role="status" className="loading-spinner" />
            </div>
        )
    }

    return (
        <div className="maintenance-container" ref={containerRef}>
            <div className="d-flex flex-row justify-content-end align-items-end pt-3">
                <div className="d-flex flex-row align-items-center mx-3">
                    <a href="/ui/" className="mx-2 text-light">Home</a>
                    {user && [UserRole.MANAGER, UserRole.FLEET_MANAGER].includes(user.role) && <a href={"/ui/carModels"} className="mx-2 text-light">Car Models</a>}
                    <a href="/ui/vehicles" className="mx-2 text-light">Vehicles</a>
                    {user && [UserRole.MANAGER, UserRole.FLEET_MANAGER].includes(user.role) && <a href={"/ui/maintenances"} className="mx-2 current-page">Maintenances</a>}
                    {user && [UserRole.MANAGER, UserRole.FLEET_MANAGER].includes(user.role) && <a href={"/ui/notes"} className="mx-2 text-light">Notes</a>}
                    {user && <a onClick={logout} className="mx-2 text-danger"><LogOut /></a>}
                </div>
            </div>
            <div className="container-fluid py-4">
                {/* Header */}
                <div className="row mb-4">
                    <div className="col-12">
                        <div className="header-card">
                            <h1 className="header-title">
                                <i className="fas fa-tools me-3"></i>
                                Vehicle Maintenance Records
                            </h1>
                            <p className="header-subtitle">
                                Manage and track maintenance history for your rental fleet
                            </p>
                        </div>
                    </div>
                </div>

                {/* Search Section */}
                <div className="row mb-4" ref={searchRef}>
                    <div className="col-12">
                        <div className="search-card">
                            <div className="row align-items-end">
                                <div className="col-md-8">
                                    <label htmlFor="vehicleId" className="form-label">
                                        Vehicle ID
                                    </label>
                                    <input
                                        type="number"
                                        className="form-control custom-input"
                                        id="vehicleId"
                                        value={vehicleId}
                                        onChange={(e) => setVehicleId(e.target.value)}
                                        placeholder="Enter vehicle ID to view maintenance records"
                                    />
                                </div>
                                <div className="col-md-4">
                                    <button
                                        className="btn btn-primary custom-btn w-100"
                                        onClick={handleSearch}
                                        disabled={loading}
                                    >
                                        {loading ? (
                                            <>
                                                <span className="spinner-border spinner-border-sm me-2"></span>
                                                Loading...
                                            </>
                                        ) : (
                                            <>
                                                <i className="fas fa-search me-2"></i>
                                                Search Records
                                            </>
                                        )}
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                {/* Error Alert */}
                {error && (
                    <div className="row mb-4">
                        <div className="col-12">
                            <div className="alert alert-danger custom-alert" role="alert">
                                <i className="fas fa-exclamation-triangle me-2"></i>
                                {error}
                            </div>
                        </div>
                    </div>
                )}

                {/* Actions Bar and Controls */}
                {maintenanceRecords.length > 0 && (
                    <>
                        <div className="row mb-4">
                            <div className="col-12">
                                <div className="actions-bar">
                                    <div className="d-flex justify-content-between align-items-center">
                                        <h4 className="mb-0">
                                            <i className="fas fa-list-ul me-2"></i>
                                            Maintenance Records for Vehicle #{vehicleId}
                                            <span className="badge bg-secondary ms-2">{totalMaintenances} total</span>
                                        </h4>
                                        <div className="d-flex gap-2">
                                            <button
                                                className="btn btn-outline-primary"
                                                onClick={handleShowFilters}
                                            >
                                                <i className="fas fa-filter me-2"></i>
                                                Filters
                                                {(maintenanceType || startDate || endDate) && (
                                                    <span className="badge bg-primary ms-2">Active</span>
                                                )}
                                            </button>
                                            <button
                                                className="btn btn-success custom-btn-success"
                                                onClick={handleAddRecord}
                                            >
                                                <i className="fas fa-plus me-2"></i>
                                                Add New Record
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        {/* Controls Bar */}
                        <div className="row mb-3">
                            <div className="col-md-6">
                                <div className="d-flex align-items-center">
                                    <label className="me-2">Show:</label>
                                    <select
                                        className="form-select form-select-sm"
                                        style={{width: 'auto'}}
                                        value={recordsPerPage}
                                        onChange={(e) => handleRecordsPerPageChange(Number(e.target.value))}
                                    >
                                        <option value={5}>5</option>
                                        <option value={10}>10</option>
                                        <option value={25}>25</option>
                                        <option value={50}>50</option>
                                    </select>
                                    <span className="ms-2">records per page</span>
                                </div>
                            </div>
                            <div className="col-md-6">
                                <div className="d-flex align-items-center justify-content-md-end">
                                    <label className="me-2">Sort by:</label>
                                    <select
                                        className="form-select form-select-sm me-2"
                                        style={{width: 'auto'}}
                                        value={sortBy}
                                        onChange={(e) => setSortBy(e.target.value)}
                                    >
                                        <option value="date">Date</option>
                                        <option value="type">Type</option>
                                        <option value="id">ID</option>
                                    </select>
                                </div>
                            </div>
                        </div>
                    </>
                )}

                {/* Maintenance Records */}
                <div className="row" ref={recordsRef}>
                    {loading && !error
                        ? <div className="carousel-container d-flex flex-row justify-content-center align-items-center">
                            <Spinner animation="border" role="status" className="loading-spinner" />
                        </div>
                        : maintenanceRecords.map((record) => (
                        <div key={record.id} className="col-lg-4 col-md-6 mb-4">
                            <div className="maintenance-card">
                                <div className="card-header-custom">
                                    <div className="d-flex justify-content-between align-items-start">
                                        <div>
                                            <h5 className="card-title-custom">{record.type}</h5>
                                            <p className="card-date">
                                                <i className="fas fa-calendar-alt me-2"></i>
                                                {new Date(record.date).toLocaleDateString()}
                                            </p>
                                        </div>
                                        <div className="maintenance-badge">
                                            ID: {record.id}
                                        </div>
                                    </div>
                                </div>

                                <div className="card-body-custom">
                                    <p className="card-description">
                                        {record.description || 'No description provided'}
                                    </p>
                                </div>

                                <div className="card-actions">
                                    <button
                                        className="btn btn-outline-primary btn-sm me-2"
                                        onClick={() => handleViewRecord(record)}
                                    >
                                        <i className="fas fa-eye me-1"></i>
                                        View
                                    </button>
                                    <button
                                        className="btn btn-outline-warning btn-sm"
                                        onClick={() => handleEditRecord(record)}
                                    >
                                        <i className="fas fa-edit me-1"></i>
                                        Edit
                                    </button>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>

                {/* Pagination */}
                {totalPages > 1 && (
                    <div className="row">
                        <div className="col-12">
                            <nav aria-label="Maintenance records pagination">
                                <ul className="pagination justify-content-center">
                                    <li className={`page-item ${currentPage === 1 ? 'disabled' : ''}`}>
                                        <button
                                            className="page-link"
                                            onClick={() => handlePageChange(currentPage - 1)}
                                            disabled={currentPage === 1}
                                        >
                                            <i className="fas fa-chevron-left"></i>
                                        </button>
                                    </li>

                                    {getPaginationNumbers().map((page, index) => (
                                        <li key={index} className={`page-item ${page === currentPage ? 'active' : ''} ${page === '...' ? 'disabled' : ''}`}>
                                            {page === '...' ? (
                                                <span className="page-link">...</span>
                                            ) : (
                                                <button
                                                    className="page-link"
                                                    onClick={() => handlePageChange(page as number)}
                                                >
                                                    {page}
                                                </button>
                                            )}
                                        </li>
                                    ))}

                                    <li className={`page-item ${currentPage === totalPages ? 'disabled' : ''}`}>
                                        <button
                                            className="page-link"
                                            onClick={() => handlePageChange(currentPage + 1)}
                                            disabled={currentPage === totalPages}
                                        >
                                            <i className="fas fa-chevron-right"></i>
                                        </button>
                                    </li>
                                </ul>
                            </nav>

                            <div className="text-center text-muted mt-2">
                                Showing {((currentPage - 1) * recordsPerPage) + 1} to {Math.min(currentPage * recordsPerPage, totalMaintenances)} of {totalMaintenances} records
                            </div>
                        </div>
                    </div>
                )}

                {/* Empty State */}
                {!loading && maintenanceRecords.length === 0 && vehicleId && searchFinished && (
                    <div className="row">
                        <div className="col-12">
                            <div className="empty-state">
                                <div className="text-center">
                                    <i className="fas fa-inbox fa-5x mb-4"></i>
                                    <h3>No Maintenance Records Found</h3>
                                    <p className="mb-4">
                                        No maintenance records were found for vehicle #{vehicleId}.
                                        {(maintenanceType || startDate || endDate) && (
                                            <><br/>Try adjusting your filters or clearing them.</>
                                        )}
                                    </p>
                                    <div className="d-flex justify-content-center gap-2">
                                        <button
                                            className="btn btn-primary custom-btn"
                                            onClick={handleAddRecord}
                                        >
                                            <i className="fas fa-plus me-2"></i>
                                            Add First Record
                                        </button>
                                        {(maintenanceType || startDate || endDate) && (
                                            <button
                                                className="btn btn-outline-secondary"
                                                onClick={handleClearFilters}
                                            >
                                                <i className="fas fa-times me-2"></i>
                                                Clear Filters
                                            </button>
                                        )}
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                )}
            </div>

            {/* Filter Modal */}
            {showFilterModal && (
                <div className="modal show d-block">
                    <div className="modal-dialog">
                        <div className="modal-content custom-modal">
                            <div className="modal-header">
                                <h5 className="modal-title">
                                    <i className="fas fa-filter me-2"></i>
                                    Filter Maintenance Records
                                </h5>
                                <button
                                    type="button"
                                    className="btn-close btn-close-white"
                                    onClick={() => setShowFilterModal(false)}
                                ></button>
                            </div>
                            <div className="modal-body">
                                <div className="mb-3">
                                    <label htmlFor="filterType" className="form-label">
                                        Maintenance Type
                                    </label>
                                    <select
                                        className="form-control custom-input"
                                        id="filterType"
                                        value={tempFilters.type}
                                        onChange={(e) => setTempFilters(prev => ({...prev, type: e.target.value}))}
                                    >
                                        <option value="">All Types</option>
                                        <option value="Oil Change">Oil Change</option>
                                        <option value="Brake Inspection">Brake Inspection</option>
                                        <option value="Tire Rotation">Tire Rotation</option>
                                        <option value="Engine Maintenance">Engine Maintenance</option>
                                        <option value="Battery Check">Battery Check</option>
                                        <option value="Transmission Service">Transmission Service</option>
                                        <option value="Air Filter Replacement">Air Filter Replacement</option>
                                        <option value="Other">Other</option>
                                    </select>
                                </div>
                                <div className="row">
                                    <div className="col-md-6 mb-3">
                                        <label htmlFor="filterStartDate" className="form-label">
                                            Start Date
                                        </label>
                                        <input
                                            type="date"
                                            className="form-control custom-input"
                                            id="filterStartDate"
                                            value={tempFilters.startDate}
                                            onChange={(e) => setTempFilters(prev => ({...prev, startDate: e.target.value}))}
                                        />
                                    </div>
                                    <div className="col-md-6 mb-3">
                                        <label htmlFor="filterEndDate" className="form-label">
                                            End Date
                                        </label>
                                        <input
                                            type="date"
                                            className="form-control custom-input"
                                            id="filterEndDate"
                                            value={tempFilters.endDate}
                                            onChange={(e) => setTempFilters(prev => ({...prev, endDate: e.target.value}))}
                                        />
                                    </div>
                                </div>
                            </div>
                            <div className="modal-footer">
                                <button
                                    type="button"
                                    className="btn btn-outline-secondary"
                                    onClick={handleClearFilters}
                                >
                                    <i className="fas fa-times me-2"></i>
                                    Clear All
                                </button>
                                <button
                                    type="button"
                                    className="btn btn-secondary"
                                    onClick={() => setShowFilterModal(false)}
                                >
                                    Cancel
                                </button>
                                <button
                                    type="button"
                                    className="btn btn-primary custom-btn"
                                    onClick={handleApplyFilters}
                                >
                                    <i className="fas fa-check me-2"></i>
                                    Apply Filters
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {/* Add/Edit Modal */}
            {(showAddModal || showEditModal) && (
                <div className="modal show d-block">
                    <div className="modal-dialog modal-lg">
                        <div className="modal-content custom-modal">
                            <div className="modal-header">
                                <h5 className="modal-title">
                                    <i className={`fas ${showEditModal ? 'fa-edit' : 'fa-plus'} me-2`}></i>
                                    {showEditModal ? 'Edit Maintenance Record' : 'Add New Maintenance Record'}
                                </h5>
                                <button
                                    type="button"
                                    className="btn-close btn-close-white"
                                    onClick={() => {
                                        setShowAddModal(false);
                                        setShowEditModal(false);
                                        setSelectedRecord(null);
                                        resetForm();
                                    }}
                                ></button>
                            </div>
                            <div className="modal-body">
                                <div className="row">
                                    <div className="col-md-6 mb-3">
                                        <label htmlFor="type" className="form-label">
                                            Maintenance Type *
                                        </label>
                                        <select
                                            className="form-control custom-input"
                                            id="type"
                                            value={formData.type}
                                            onChange={(e) => setFormData(prev => ({...prev, type: e.target.value}))}
                                        >
                                            <option value="">Select maintenance type</option>
                                            <option value="Oil Change">Oil Change</option>
                                            <option value="Brake Inspection">Brake Inspection</option>
                                            <option value="Tire Rotation">Tire Rotation</option>
                                            <option value="Engine Maintenance">Engine Maintenance</option>
                                            <option value="Battery Check">Battery Check</option>
                                            <option value="Transmission Service">Transmission Service</option>
                                            <option value="Air Filter Replacement">Air Filter Replacement</option>
                                            <option value="Other">Other</option>
                                        </select>
                                    </div>
                                    <div className="col-md-6 mb-3">
                                        <label htmlFor="date" className="form-label">
                                            Date *
                                        </label>
                                        <input
                                            type="date"
                                            className="form-control custom-input"
                                            id="date"
                                            value={formData.date}
                                            onChange={(e) => setFormData(prev => ({...prev, date: e.target.value}))}
                                        />
                                    </div>
                                </div>
                                <div className="mb-3">
                                    <label htmlFor="description" className="form-label">
                                        Description
                                    </label>
                                    <textarea
                                        className="form-control custom-input"
                                        id="description"
                                        rows={4}
                                        value={formData.description}
                                        onChange={(e) => setFormData(prev => ({...prev, description: e.target.value}))}
                                        placeholder="Enter detailed description of the maintenance work performed..."
                                    ></textarea>
                                </div>
                            </div>
                            <div className="modal-footer">
                                <button
                                    type="button"
                                    className="btn btn-secondary"
                                    onClick={() => {
                                        setShowAddModal(false);
                                        setShowEditModal(false);
                                        setSelectedRecord(null);
                                        resetForm();
                                    }}
                                >
                                    Cancel
                                </button>
                                <button
                                    type="button"
                                    className="btn btn-primary custom-btn"
                                    onClick={() => submitForm(showEditModal)}
                                >
                                    <i className={`fas ${showEditModal ? 'fa-save' : 'fa-plus'} me-2`}></i>
                                    {showEditModal ? 'Update Record' : 'Add Record'}
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {/* View Modal */}
            {showViewModal && selectedRecord && (
                <div className="modal show d-block">
                    <div className="modal-dialog modal-lg">
                        <div className="modal-content custom-modal">
                            <div className="modal-header">
                                <h5 className="modal-title">
                                    <i className="fas fa-eye me-2"></i>
                                    Maintenance Record Details
                                </h5>
                                <button
                                    type="button"
                                    className="btn-close btn-close-white"
                                    onClick={() => {
                                        setShowViewModal(false);
                                        setSelectedRecord(null);
                                    }}
                                ></button>
                            </div>
                            <div className="modal-body">
                                <div className="record-details">
                                    <div className="row mb-3">
                                        <div className="col-md-6">
                                            <div className="detail-item">
                                                <label>Record ID:</label>
                                                <span className="detail-value">#{selectedRecord.id}</span>
                                            </div>
                                        </div>
                                        <div className="col-md-6">
                                            <div className="detail-item">
                                                <label>Vehicle ID:</label>
                                                <span className="detail-value">#{selectedRecord.vehicleId}</span>
                                            </div>
                                        </div>
                                    </div>
                                    <div className="row mb-3">
                                        <div className="col-md-6">
                                            <div className="detail-item">
                                                <label>Maintenance Type:</label>
                                                <span className="detail-value">{selectedRecord.type}</span>
                                            </div>
                                        </div>
                                        <div className="col-md-6">
                                            <div className="detail-item">
                                                <label>Date:</label>
                                                <span className="detail-value">
                          {new Date(selectedRecord.date).toLocaleDateString()}
                        </span>
                                            </div>
                                        </div>
                                    </div>
                                    <div className="row">
                                        <div className="col-12">
                                            <div className="detail-item">
                                                <label>Description:</label>
                                                <div className="detail-description">
                                                    {selectedRecord.description || 'No description provided'}
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div className="modal-footer">
                                <button
                                    type="button"
                                    className="btn btn-secondary"
                                    onClick={() => {
                                        setShowViewModal(false);
                                        setSelectedRecord(null);
                                    }}
                                >
                                    Close
                                </button>
                                <button
                                    type="button"
                                    className="btn btn-warning"
                                    onClick={() => {
                                        setShowViewModal(false);
                                        handleEditRecord(selectedRecord);
                                    }}
                                >
                                    <i className="fas fa-edit me-2"></i>
                                    Edit Record
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {/* Modal Backdrop */}
            {(showAddModal || showEditModal || showViewModal || showFilterModal) && (
                <div className="modal-backdrop show"></div>
            )}
        </div>
    );
};

export default MaintenanceShowcase;