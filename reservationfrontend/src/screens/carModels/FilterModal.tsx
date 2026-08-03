import React from "react";
import { Form, Row, Col } from "react-bootstrap";
import {EngineType, TransmissionType} from "../../miscs/types";

interface FilterModalProps {
    show: boolean;
    onClose: () => void;
    page: number;
    setPage: (page: number) => void;
    brand?: string;
    setBrand: (brand?: string) => void;
    segment?: string;
    setSegment: (segment?: string) => void;
    engineType?: EngineType;
    setEngineType: (type?: EngineType) => void;
    transmissionType?: TransmissionType;
    setTransmissionType: (type?: TransmissionType) => void;
    limit?: number;
    setLimit: (limit?: number) => void;
    year?: number;
    setYear: (year?: number) => void;
    minPrice?: number;
    setMinPrice: (price?: number) => void;
    maxPrice?: number;
    setMaxPrice: (price?: number) => void;
    getAllCars: (
        limit?: number,
        page?: number,
        brand?: string,
        segment?: string,
        transmissionType?: TransmissionType,
        engineType?: EngineType,
        minPrice?: number,
        maxPrice?: number,
        year?: number
    ) => Promise<void>;
    setError: (msg: string) => void;
}

export const FilterModal: React.FC<FilterModalProps> = ({show, onClose, page, setPage, brand, setBrand, segment, setSegment, engineType, setEngineType, transmissionType, setTransmissionType, limit, setLimit, year, setYear, minPrice, setMinPrice, maxPrice, setMaxPrice, getAllCars, setError}) => {
    if (!show) return null;

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div className="modal-content" onClick={(e) => e.stopPropagation()}>
                <div className="modal-header">
                    <h3>Filter Cars</h3>
                    <button className="close-btn" onClick={onClose}>×</button>
                </div>
                <div className="modal-body">
                    <Form>
                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-3" controlId="formPage">
                                    <Form.Label>Page</Form.Label>
                                    <Form.Control
                                        type="number"
                                        placeholder="Enter page number"
                                        value={page || ''}
                                        min={0}
                                        onChange={(e) => setPage(e.target.value ? parseInt(e.target.value) : 0)}
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formBrand">
                                    <Form.Label>Brand</Form.Label>
                                    <Form.Control
                                        type="text"
                                        placeholder="Enter brand"
                                        value={brand || ''}
                                        onChange={(e) => setBrand(e.target.value || undefined)}
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formSegment">
                                    <Form.Label>Segment</Form.Label>
                                    <Form.Control
                                        type="text"
                                        placeholder="Enter segment"
                                        value={segment || ''}
                                        onChange={(e) => setSegment(e.target.value || undefined)}
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formEngineType">
                                    <Form.Label>Engine Type</Form.Label>
                                    <Form.Select
                                        value={engineType || ''}
                                        onChange={(e) => setEngineType(e.target.value as EngineType || undefined)}
                                    >
                                        <option value="">Select Engine Type</option>
                                        <option value={EngineType.PETROL}>Petrol</option>
                                        <option value={EngineType.DIESEL}>Diesel</option>
                                        <option value={EngineType.HYBRID}>Hybrid</option>
                                        <option value={EngineType.ELECTRIC}>Electric</option>
                                    </Form.Select>
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-3" controlId="formLimit">
                                    <Form.Label>Limit</Form.Label>
                                    <Form.Control
                                        type="number"
                                        placeholder="Enter limit"
                                        value={limit || ''}
                                        min={1}
                                        onChange={(e) => setLimit(e.target.value ? parseInt(e.target.value) : undefined)}
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formYear">
                                    <Form.Label>Year</Form.Label>
                                    <Form.Control
                                        type="number"
                                        placeholder="Enter year"
                                        value={year || ''}
                                        onChange={(e) => setYear(e.target.value ? parseInt(e.target.value) : undefined)}
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formTransmissionType">
                                    <Form.Label>Transmission Type</Form.Label>
                                    <Form.Select
                                        value={transmissionType || ''}
                                        onChange={(e) => setTransmissionType(e.target.value as TransmissionType || undefined)}
                                    >
                                        <option value="">Select Transmission Type</option>
                                        <option value={TransmissionType.AUTOMATIC}>Automatic</option>
                                        <option value={TransmissionType.MANUAL}>Manual</option>
                                    </Form.Select>
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formPriceRange">
                                    <Form.Label>Price Range</Form.Label>
                                    <Row>
                                        <Col md={6}>
                                            <Form.Control
                                                type="number"
                                                placeholder="Min Price"
                                                value={minPrice || ''}
                                                min={50}
                                                onChange={(e) => setMinPrice(e.target.value ? parseInt(e.target.value) : undefined)}
                                            />
                                        </Col>
                                        <Col md={6}>
                                            <Form.Control
                                                type="number"
                                                placeholder="Max Price"
                                                value={maxPrice || ''}
                                                min={50}
                                                onChange={(e) => setMaxPrice(e.target.value ? parseInt(e.target.value) : undefined)}
                                            />
                                        </Col>
                                    </Row>
                                </Form.Group>
                            </Col>
                        </Row>
                    </Form>
                    <button
                        className="btn-primary"
                        onClick={() => {
                            getAllCars(limit, page, brand, segment, transmissionType, engineType, minPrice, maxPrice, year)
                                .then(() => onClose())
                                .catch((error) => setError(error.message))
                                .finally(() => onClose());
                        }}
                    >
                        Apply Filters
                    </button>
                    <button className="btn-secondary mx-2" onClick={onClose}>Close</button>
                </div>
            </div>
        </div>
    );
};
