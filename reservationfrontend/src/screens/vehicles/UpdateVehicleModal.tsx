import {Vehicle} from "../../miscs/types.ts";
import {ChangeEvent, FormEvent, forwardRef, useImperativeHandle, useState} from "react";
import {updateVehicle} from "../../API.ts";
import {Button, Col, Form, Row} from "react-bootstrap";
import {useAuth} from "../../App.tsx";

export interface UpdateVehicleProps {
    vehicle: Vehicle,
}

export interface UpdateVehicleModalRef {
    submit: () => void;
}

const UpdateCarModal = forwardRef<UpdateVehicleModalRef, UpdateVehicleProps>(({ vehicle }, ref) => {
    const { user } = useAuth();
    const [updateOutcome, setUpdateOutcome] = useState<boolean | null>(null);
    const [fetchError, setFetchError] = useState<string | null>(null);
    const statusOptions = ['AVAILABLE', 'RENTED', 'MAINTENANCE'];
    const [formData, setFormData] = useState<Vehicle>({
        ...vehicle
    });

    const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value, type } = e.target;
        if (type === 'checkbox') {
            const checkboxInput = e.target as HTMLInputElement;
            setFormData({
                ...formData,
                [name]: checkboxInput.checked
            });
        } else {
            setFormData({
                ...formData,
                [name]: value
            });
        }
    };

    const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        const updatedVehicle: Vehicle = {
            ...formData,
        }

        if(user && user.csrf && updatedVehicle.id) {
            updateVehicle(updatedVehicle.id.toString(), updatedVehicle, user.csrf)
                .then(() => {
                    setUpdateOutcome(true);
                    window.location.reload();
                })
                .catch((error) => {
                    setUpdateOutcome(false);
                    setFetchError(error.message)
                });
        }else {
            setUpdateOutcome(false);
            setFetchError("User not authenticated or CSRF token missing.");
        }

    }

    useImperativeHandle(ref, () => ({
        submit: () => {
            const fakeEvent = { preventDefault: () => {} } as FormEvent<HTMLFormElement>;
            handleSubmit(fakeEvent);
        }
    }));

    const resetForm = () => {
        setFetchError(null);
        setFormData({
            licensePlate: '',
            vin: '',
            status: 'AVAILABLE',
            kilometers: 0,
            needsCleaning: false,
            needsRepair: false,
            notes: '',
            modelId: 0,
            modelBrand: '',
            modelName: ''
        });
        setUpdateOutcome(null);
    };

    return (
        <>
            {updateOutcome === null
                ? (
                    <Form onSubmit={handleSubmit} className="w-100">
                        <Row className="justify-content-center">
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="licensePlate"
                                        placeholder="License Plate*"
                                        value={formData?.licensePlate}
                                        style={{backgroundColor: "#808080"}}
                                        disabled
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="vin"
                                        placeholder="VIN (Vehicle Identification Number)*"
                                        value={formData?.vin}
                                        style={{backgroundColor: "#808080"}}
                                        disabled
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Select
                                        name="status"
                                        value={formData?.status}
                                        onChange={handleChange}
                                        required
                                    >
                                        {statusOptions.map((status) => (
                                            <option key={status} value={status}>{status}</option>
                                        ))}
                                    </Form.Select>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="kilometers"
                                        placeholder="Kilometers*"
                                        value={formData?.kilometers}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-4">
                                    <Form.Check
                                        type="checkbox"
                                        label="Needs Cleaning"
                                        name="needsCleaning"
                                        checked={formData?.needsCleaning}
                                        onChange={handleChange}
                                        style={{color: "white", fontWeight: "bold"}}
                                    />
                                    <Form.Check
                                        type="checkbox"
                                        label="Needs Repair"
                                        name="needsRepair"
                                        checked={formData?.needsRepair}
                                        onChange={handleChange}
                                        style={{color: "white", fontWeight: "bold"}}
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Control
                                        as="textarea"
                                        rows={1}
                                        name="notes"
                                        value={formData?.notes}
                                        placeholder="Notes"
                                        onChange={handleChange}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="modelId"
                                        placeholder="Model ID*"
                                        value={formData?.modelId}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="modelBrand"
                                        placeholder="Model Brand*"
                                        value={formData?.modelBrand}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="modelName"
                                        placeholder="Model Name*"
                                        value={formData?.modelName}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                    </Form>
                )
                : (
                    updateOutcome
                        ? (
                            <Row>
                                <h3 className="text-success text-center">Vehicle updated successfully.</h3>
                                <Button variant="outline-light mt-3" onClick={resetForm}>Update another vehicle</Button>
                            </Row>
                        )
                        : (
                            <Row>
                                <h3 className="text-danger text-center">{`Failed to update vehicle: ${fetchError}`}</h3>
                            </Row>
                        )
                )
            }
        </>
    );
});

export default UpdateCarModal;