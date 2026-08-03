import {ChangeEvent, forwardRef, useImperativeHandle, useState} from 'react';
import { Row, Col, Form, Button } from 'react-bootstrap';
import {CarModel, Drivetrain, EngineType, TransmissionType} from "../../miscs/types.ts";
import {addCarModel} from "../../API.ts";
import {useAuth} from "../../App.tsx";


export interface AddCarRef {
    submitExternally: () => void;
}

const AddCarModal = forwardRef<AddCarRef>((_, ref) => {
    const { user } = useAuth();
    const [insertionOutcome, setInsertionOutcome] = useState<boolean | null>(null);
    const [formData, setFormData] = useState<CarModel>({
        brand: '',
        model: '',
        modelYear: 2025,
        segment: '',
        numDoors: 4,
        seatingCapacity: 5,
        luggageCapacity: 0,
        category: '',
        engineType: EngineType.PETROL,
        transmissionType: TransmissionType.MANUAL,
        drivetrain: Drivetrain.FWD,
        airConditioning: true,
        infotainmentOptions: [],
        safetyFeatures: [],
        rentalPricePerDay: 0
    });

    const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
        const { name, value, type } = e.target;
        const checked = (e.target as HTMLInputElement).checked;

        if (type === 'checkbox') {
            setFormData({ ...formData, [name]: checked });
        } else if (type === 'number') {
            setFormData({ ...formData, [name]: value === '' ? null : Number(value) });
        } else {
            setFormData({ ...formData, [name]: value });
        }
    };

    const handleArrayChange = (
        e: ChangeEvent<HTMLTextAreaElement>,
        field: keyof Pick<CarModel, 'infotainmentOptions' | 'safetyFeatures'>
    ) => {
        const value = e.target.value.split(',').map(item => item.trim()).filter(item => item !== '');
        setFormData({ ...formData, [field]: value });
    };

    const resetForm = () => {
        setInsertionOutcome(null);
        setFormData({
            brand: '',
            model: '',
            modelYear: 2025,
            segment: '',
            numDoors: 4,
            seatingCapacity: 5,
            luggageCapacity: 0,
            category: '',
            engineType: EngineType.PETROL,
            transmissionType: TransmissionType.MANUAL,
            drivetrain: Drivetrain.FWD,
            airConditioning: true,
            infotainmentOptions: [],
            safetyFeatures: [],
            rentalPricePerDay: 0
        });
    };

    const handleSubmit = () => {
        const newCar: CarModel = {
            ...formData,
            id: undefined
        };

        if(user?.csrf){
            addCarModel(newCar, user.csrf)
                .then(() => setInsertionOutcome(true))
                .catch(() => setInsertionOutcome(false))
                .finally(() => window.location.reload());
        }else {
            setInsertionOutcome(false);
        }
    };

    useImperativeHandle(ref, () => ({
        submitExternally: handleSubmit
    }));

    return (
        <>
            {insertionOutcome === null
                ? (
                    <Form onSubmit={handleSubmit}>
                        <Row>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="brand"
                                        placeholder="Brand*"
                                        value={formData.brand}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="model"
                                        placeholder="Model*"
                                        value={formData.model}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="modelYear"
                                        placeholder="Model Year*"
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="segment"
                                        onChange={handleChange}
                                        placeholder="Compact, SUV, etc."
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="numDoors"
                                        placeholder="Number of Doors*"
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="seatingCapacity"
                                        placeholder="Number of Capacity*"
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="luggageCapacity"
                                        placeholder="Luggage Capacity*"
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="category"
                                        placeholder="Category"
                                        onChange={handleChange}
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Select
                                        name="engineType"
                                        onChange={handleChange}
                                        required
                                    >
                                        {Object.values(EngineType).map((type) => (
                                            <option key={type} value={type}>{type}</option>
                                        ))}
                                    </Form.Select>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Select
                                        name="transmissionType"
                                        onChange={handleChange}
                                        required
                                    >
                                        {Object.values(TransmissionType).map((type) => (
                                            <option key={type} value={type}>{type}</option>
                                        ))}
                                    </Form.Select>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Select
                                        name="drivetrain"
                                        onChange={handleChange}
                                        required
                                    >
                                        {Object.values(Drivetrain).map((type) => (
                                            <option key={type} value={type}>{type}</option>
                                        ))}
                                    </Form.Select>
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        placeholder="Motor Displacement"
                                        name="motorDisplacement"
                                        onChange={handleChange}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-4">
                                    <Form.Check
                                        type="checkbox"
                                        label="Air Conditioning*"
                                        name="airConditioning"
                                        checked={formData.airConditioning}
                                        onChange={handleChange}
                                        style={{color: "white", fontWeight: "bold"}}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        as="textarea"
                                        rows={1}
                                        placeholder="Radio, USB, Bluetooth, etc.*"
                                        onChange={(e: ChangeEvent<HTMLTextAreaElement>) => handleArrayChange(e, 'infotainmentOptions')}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        as="textarea"
                                        rows={1}
                                        placeholder="Safety Features*"
                                        onChange={(e: ChangeEvent<HTMLTextAreaElement>) => handleArrayChange(e, 'safetyFeatures')}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="rentalPricePerDay"
                                        placeholder="Rental Price Per Day*"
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
                                <h3 className="text-success text-center">Car inserted successfully.</h3>
                                <Button variant="outline-light mt-3" onClick={resetForm}>New model</Button>
                            </Row>

                        )
                        : (
                            <Row>
                                <h3 className="text-danger text-center">Failed to insert car.</h3>
                                <Button variant="outline-light mt-3" onClick={resetForm}>New model</Button>
                            </Row>
                        )
                )
            }
        </>
    )
});

export default AddCarModal;