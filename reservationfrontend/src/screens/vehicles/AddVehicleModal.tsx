import {ChangeEvent, forwardRef, useImperativeHandle, useState} from "react";
import {Vehicle} from "../../miscs/types.ts";
import {addVehicle} from "../../API.ts";
import {Button, Col, Form, Row} from "react-bootstrap";
import {useAuth} from "../../App.tsx";

export interface AddVehicleRef {
    submitExternally: () => void;
}

const AddVehicleModal = forwardRef<AddVehicleRef>((_, ref) => {
    const { user } = useAuth();
    const [insertionOutcome, setInsertionOutcome] = useState<boolean | null>(null);
    const [formData, setFormData] = useState<Vehicle>({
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
    })

    const statusOptions = ['AVAILABLE', 'RENTED', 'MAINTENANCE'];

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

    const handleSubmit = () => {
        if(user && user.csrf){
            addVehicle(formData, user.csrf)
                .then(() => {
                    setInsertionOutcome(true)
                    window.location.reload();
                })
                .catch(() => setInsertionOutcome(false))
        }else {
            setInsertionOutcome(false);
        }
    };

    useImperativeHandle(ref, () => ({
        submitExternally: handleSubmit
    }));

    const resetForm = () => {
        setFormData({
            licensePlate: '',
            vin: '',
            status: 'Available',
            kilometers: 0,
            needsCleaning: false,
            needsRepair: false,
            notes: '',
            modelId: 0,
            modelBrand: '',
            modelName: ''
        });
        setInsertionOutcome(null);
    };
    return (
        insertionOutcome === null
            ? (
                <Form onSubmit={handleSubmit} className="w-100">
                    <Row className="justify-content-center">
                        <Col md={6}>
                            <Form.Group className="mb-3">
                                <Form.Control
                                    type="text"
                                    name="licensePlate"
                                    placeholder="License Plate*"
                                    value={formData.licensePlate}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>

                            <Form.Group className="mb-3">
                                <Form.Control
                                    type="text"
                                    name="vin"
                                    placeholder="VIN (Vehicle Identification Number)*"
                                    value={formData.vin}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>

                            <Form.Group className="mb-3">
                                <Form.Select
                                    name="status"
                                    value={formData.status}
                                    onChange={handleChange}
                                    required
                                >
                                    {statusOptions.map((status) => (
                                        <option key={status} value={status}>{status}</option>
                                    ))}
                                </Form.Select>
                            </Form.Group>

                            <Form.Group className="mb-4">
                                <Form.Check
                                    type="checkbox"
                                    label="Needs Cleaning"
                                    name="needsCleaning"
                                    checked={formData.needsCleaning}
                                    onChange={handleChange}
                                    style={{color: "white", fontWeight: "bold"}}
                                />
                                <Form.Check
                                    type="checkbox"
                                    label="Needs Repair"
                                    name="needsRepair"
                                    checked={formData.needsRepair}
                                    onChange={handleChange}
                                    style={{color: "white", fontWeight: "bold"}}
                                />
                            </Form.Group>
                        </Col>
                        <Col md={6}>
                            <Form.Group className="mb-3">
                                <Form.Control
                                    type="number"
                                    name="kilometers"
                                    placeholder="Kilometers*"
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>

                            <Form.Group className="mb-3">
                                <Form.Control
                                    as="textarea"
                                    rows={1}
                                    name="notes"
                                    placeholder="Notes"
                                    onChange={handleChange}
                                />
                            </Form.Group>

                            <Form.Group className="mb-3">
                                <Form.Control
                                    type="number"
                                    name="modelId"
                                    placeholder="Model ID*"
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>
                        </Col>
                    </Row>
                </Form>
            )
            : (
                insertionOutcome
                    ? (
                        <Row>
                            <h3 className="text-success text-center">Vehicle inserted successfully.</h3>
                            <Button variant="outline-light mt-3" onClick={resetForm}>New vehicle</Button>
                        </Row>
                    )
                    : (
                        <Row>
                            <h3 className="text-danger text-center">Failed to insert vehicle.</h3>
                            <Button variant="outline-light mt-3" onClick={resetForm}>New vehicle</Button>
                        </Row>
                    )
            )
    );
});

export default AddVehicleModal;