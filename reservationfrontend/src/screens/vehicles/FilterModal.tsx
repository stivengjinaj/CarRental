import {EngineType, FetchVehiclesParams} from "../../miscs/types.ts";
import React from "react";
import {Col, Form, Row} from "react-bootstrap";

interface FilterModalProps {
    show: boolean;
    onClose: () => void;
    page: number;
    setPage: (page: number) => void;
    limit?: number;
    setLimit: (limit?: number) => void;
    sort?: string;
    setSort: (sort?: string) => void;
    modelBrand?: string;
    setModelBrand: (brand?: string) => void;
    minKilometers?: string;
    setMinKilometers: (minKilometers?: string) => void;
    maxKilometers?: string;
    setMaxKilometers: (maxKilometers?: string) => void;
    status?: string;
    setStatus: (status?: string) => void;
    needsCleaning?: boolean
    setNeedsCleaning: (needsCleaning?: boolean) => void;
    needsRepair?: boolean;
    setNeedsRepair: (needsRepair?: boolean) => void;
    getVehicles: (params: FetchVehiclesParams) => Promise<void>;
    setError: (msg: string) => void;
}

export const FilterModal: React.FC<FilterModalProps> = ({show, onClose, page, setPage, limit, setLimit, sort, setSort, modelBrand, setModelBrand, minKilometers, setMinKilometers, maxKilometers, setMaxKilometers, status, setStatus, needsCleaning, setNeedsCleaning, needsRepair, setNeedsRepair, getVehicles, setError}) => {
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
                                <Form.Group className="mb-3" controlId="formSort">
                                    <Form.Label>Sort</Form.Label>
                                    <Form.Select
                                        value={sort}
                                        onChange={(e) => setSort(e.target.value)}
                                        className="border-secondary shadow-none"
                                    >
                                        <option value="id,asc">Sort by ID (Ascending)</option>
                                        <option value="id,desc">Sort by ID (Descending)</option>
                                        <option value="kilometers,asc">Sort by Kilometers (Low to High)</option>
                                        <option value="kilometers,desc">Sort by Kilometers (High to Low)</option>
                                    </Form.Select>
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formStatus">
                                    <Form.Select
                                        value={status || ""}
                                        onChange={(e) => setStatus(e.target.value || undefined)}
                                        className="border-secondary shadow-none"
                                    >
                                        <option value="">All</option>
                                        <option value="AVAILABLE">Available</option>
                                        <option value="RENTED">Rented</option>
                                        <option value="MAINTENANCE">Maintenance</option>
                                    </Form.Select>
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-3" controlId="formBrand">
                                    <Form.Label>Model Brand</Form.Label>
                                    <Form.Control
                                        type="text"
                                        placeholder="Enter model brand"
                                        value={modelBrand || ''}
                                        onChange={(e) => setModelBrand(e.target.value || undefined)}
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formMinKm">
                                    <Form.Label>Minimum Kilometers</Form.Label>
                                    <Form.Control
                                        type="number"
                                        min={0}
                                        placeholder="Enter min kilometers"
                                        value={minKilometers || ''}
                                        onChange={(e) => setMinKilometers(e.target.value || undefined)}
                                    />
                                </Form.Group>
                                <Form.Group className="mb-3" controlId="formMaxKm">
                                    <Form.Label>Maximum Kilometers</Form.Label>
                                    <Form.Control
                                        type="number"
                                        min={300000}
                                        placeholder="Enter max kilometers"
                                        value={maxKilometers || ''}
                                        onChange={(e) => setMaxKilometers(e.target.value as EngineType || undefined)}
                                    />
                                </Form.Group>
                                <Form.Group className="d-flex align-items-center">
                                    <Form.Check
                                        type="checkbox"
                                        id="needsCleaning"
                                        label="Needs Cleaning"
                                        checked={needsCleaning === true}
                                        onChange={(e) => setNeedsCleaning(e.target.checked ? true : undefined)}
                                        className="me-4"
                                        style={{color: "white"}}
                                    />
                                    <Form.Check
                                        type="checkbox"
                                        id="needsRepair"
                                        label="Needs Repair"
                                        checked={needsRepair === true}
                                        onChange={(e) => setNeedsRepair(e.target.checked ? true : undefined)}
                                        style={{color: "white"}}
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                    </Form>
                    <button
                        className="btn-primary"
                        onClick={() => {
                            const minKm = minKilometers !== undefined ? parseInt(minKilometers) : 0;
                            const maxKm = maxKilometers !== undefined ? parseInt(maxKilometers) : 300000;
                            const params: FetchVehiclesParams = {
                                ...(limit !== undefined && { limit }),
                                ...(page !== undefined && { page }),
                                ...(sort && { sort }),
                                ...(status && { status }),
                                ...(needsCleaning !== undefined && { needsCleaning }),
                                ...(needsRepair !== undefined && { needsRepair }),
                                ...({minKm}),
                                ...({maxKm}),
                            };
                            getVehicles(params)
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
}