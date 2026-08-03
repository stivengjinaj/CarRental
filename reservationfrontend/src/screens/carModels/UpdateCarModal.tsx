import { ChangeEvent, FormEvent, forwardRef, useImperativeHandle, useState, useEffect } from 'react';
import { Row, Col, Form, Button, Spinner } from 'react-bootstrap';
import { CarModel, Drivetrain, EngineType, TransmissionType } from "../../miscs/types.ts";
import { updateCarModel } from "../../API.ts";
import {useAuth} from "../../App.tsx";

export interface UpdateCarProps {
    car: CarModel,
}

export interface UpdateCarModalRef {
    submit: () => void;
}

const UpdateCarModal = forwardRef<UpdateCarModalRef, UpdateCarProps>(({ car }, ref) => {
    const { user } = useAuth();
    const [updateOutcome, setUpdateOutcome] = useState<boolean | null>(null);
    const [fetchError, setFetchError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState<boolean>(false);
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

    useEffect(() => {
        if (car) {
            setFormData(car);
        }
    }, [car]);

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

    const handleArrayChange = (e: ChangeEvent<HTMLTextAreaElement>, field: keyof Pick<CarModel, 'infotainmentOptions' | 'safetyFeatures'>) => {
        const value = e.target.value.split(',').map(item => item.trim()).filter(item => item !== '');
        setFormData({ ...formData, [field]: value });
    };

    const resetForm = () => {
        setUpdateOutcome(null);
        setFetchError(null);
        if (car) {
            setFormData(car);
        } else {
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
        }
    };

    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setIsLoading(true);
        const updatedCar: CarModel = {
            ...formData,
        };
        if(updatedCar.id && user?.csrf){
            updateCarModel(updatedCar.id.toString(), updatedCar, user.csrf)
                .then(() => setUpdateOutcome(true))
                .catch(() => setUpdateOutcome(false))
                .finally(() => {
                    setIsLoading(false);
                    window.location.reload();
                });
        } else {
            setUpdateOutcome(false);
            setIsLoading(false);
        }
    };

    useImperativeHandle(ref, () => ({
        submit: () => {
            const fakeEvent = { preventDefault: () => {} } as FormEvent<HTMLFormElement>;
            handleSubmit(fakeEvent);
        }
    }));

    if(isLoading && !fetchError) {
        return (
            <div className="carousel-container d-flex flex-row justify-content-center align-items-center">
                <Spinner animation="border" role="status" className="loading-spinner" />
            </div>
        );
    }

    return (
        <>
            {updateOutcome === null ? (
                <>
                    <Form onSubmit={handleSubmit} className="w-100">
                        <Row className="justify-content-center">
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
                                        value={formData.modelYear}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="segment"
                                        placeholder="Compact, SUV, etc."
                                        value={formData.segment || ''}
                                        onChange={handleChange}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="numDoors"
                                        placeholder="Number of Doors*"
                                        value={formData.numDoors}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="seatingCapacity"
                                        placeholder="Number of Capacity*"
                                        value={formData.seatingCapacity}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="luggageCapacity"
                                        placeholder="Luggage Capacity*"
                                        value={formData.luggageCapacity}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="text"
                                        name="category"
                                        placeholder="Category"
                                        value={formData.category || ''}
                                        onChange={handleChange}
                                    />
                                </Form.Group>
                            </Col>
                            <Col md={6}>
                                <Form.Group className="mb-3">
                                    <Form.Select
                                        name="engineType"
                                        value={formData.engineType}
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
                                        value={formData.transmissionType}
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
                                        value={formData.drivetrain}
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
                                        value={formData.motorDisplacement || ''}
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
                                        value={formData.infotainmentOptions?.join(', ') || ''}
                                        onChange={(e: ChangeEvent<HTMLTextAreaElement>) => handleArrayChange(e, 'infotainmentOptions')}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        as="textarea"
                                        rows={1}
                                        placeholder="Safety Features*"
                                        value={formData.safetyFeatures?.join(', ') || ''}
                                        onChange={(e: ChangeEvent<HTMLTextAreaElement>) => handleArrayChange(e, 'safetyFeatures')}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Control
                                        type="number"
                                        name="rentalPricePerDay"
                                        placeholder="Rental Price Per Day*"
                                        value={formData.rentalPricePerDay}
                                        onChange={handleChange}
                                        required
                                    />
                                </Form.Group>
                            </Col>
                        </Row>
                    </Form>
                </>
            ) : (
                updateOutcome ? (
                    <Row>
                        <h3 className="text-success text-center">Car updated successfully.</h3>
                        <Button variant="outline-light mt-3" onClick={resetForm}>Update another car</Button>
                    </Row>
                ) : (
                    <Row>
                        <h3 className="text-danger text-center">Failed to update car.</h3>
                        <Button variant="outline-light mt-3" onClick={resetForm}>Try again</Button>
                    </Row>
                )
            )}
        </>
    );
});

UpdateCarModal.displayName = 'UpdateCarModal';

export default UpdateCarModal;