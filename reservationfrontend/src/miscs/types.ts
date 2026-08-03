export enum EngineType {
    PETROL = "PETROL",
    DIESEL = "DIESEL",
    ELECTRIC = "ELECTRIC",
    HYBRID = "HYBRID",
}

export enum TransmissionType {
    MANUAL = "MANUAL",
    AUTOMATIC = "AUTOMATIC",
}

export enum Drivetrain {
    FWD = "FWD",
    RWD = "RWD",
    AWD = "AWD",
}

export interface CarModel {
    id?: number;
    brand: string;
    model: string;
    modelYear: number;
    segment?: string; // Compact, SUV, etc.
    numDoors: number;
    seatingCapacity: number;
    luggageCapacity: number;
    category?: string;
    engineType: EngineType;
    transmissionType: TransmissionType;
    drivetrain: Drivetrain;
    motorDisplacement?: number;
    airConditioning: boolean;
    infotainmentOptions: string[]; // Radio, USB, Bluetooth, etc.
    safetyFeatures: string[];
    rentalPricePerDay: number;
}

export enum VehicleStatus {
    AVAILABLE = "AVAILABLE",
    MAINTENANCE = "MAINTENANCE",
    DELETED = "DELETED",
}

export interface Vehicle {
    id?: number;
    price?: number;
    licensePlate: string;
    vin: string;
    status: string;
    kilometers: number;
    needsCleaning: boolean;
    needsRepair: boolean;
    notes?: string;
    modelId: number;
    modelBrand: string;
    modelName: string;
}

export interface MaintenanceRecord {
    id?: number;
    type: string;
    date: string;
    description?: string;
    vehicleId: number;
}

export interface Note {
    id?: number;
    content: string;
    author: string;
    date: string;
    vehicleId: number;
}

export interface Reservation {
    id: number;
    username: string;
    vehicleId: number;
    startDate: string;
    endDate: string;
    status: 'CONFIRMED' | 'PICK_UP' | 'CANCELLED' | 'CREATED' |'COMPLETED' | 'PICKED_UP' | 'DROPPED_OFF';
    vehicle: Vehicle;
}

export interface NoteResponse {
    "content": [];
    "totalPages": number;
    "totalElements": number;
}

export interface MaintenanceRecordResponse {
    "content": [];
    "totalPages": number;
    "totalElements": number;
}

export interface VehicleResponse {
    "content": [];
    "totalPages": number;
    "totalElements": number;
}

export interface CarModelResponse {
    "content": [],
    "totalPages": number,
    "totalElements": number,
}

export interface FetchModelsParams {
    limit?: number;
    page?: number;
    brand?: string;
    segment?: string;
    transmissionType?: string;
    engineType?: string;
    minPrice?: number;
    maxPrice?: number;
    year?: number;
}

export interface FetchVehiclesParams {
    limit?: number;
    page?: number;
    sort?: string;
    status?: string;
    needsCleaning?: boolean;
    needsRepair?: boolean;
    minKilometers?: number;
    maxKilometers?: number;
    carModelId?: number;
}

export interface FetchMaintenanceParams {
    page?: number;
    limit?: number;
    type?: string;
    startDate?: string;
    endDate?: string;
    sort?: string;
}

export interface FetchNotesParams {
    page?: number;
    limit?: number;
    author?: string;
    startDate?: string;
    endDate?: string;
    sort?: string;
}

export interface BookingRequest {
    vehicleId: number;
    startDate: string;
    endDate: string;
}

export interface BookingResponse {
    id: number;
    username: string;
    vehicle: Vehicle;
    startDate: string;
    endDate: string;
    status: 'CREATED' | 'CONFIRMED' | 'PICK_UP' | 'CANCELLED' | 'COMPLETED';
    totalPrice: number;
}

export enum UserRole {
    CUSTOMER,
    STAFF,
    FLEET_MANAGER,
    MANAGER,
    UNKNOWN
}

export interface User {
    username: string;
    role: UserRole;
    token: string;
    csrf: string;
}