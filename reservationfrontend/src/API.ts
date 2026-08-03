import {
    BookingRequest, BookingResponse,
    CarModel,
    CarModelResponse,
    FetchMaintenanceParams,
    FetchModelsParams,
    FetchNotesParams,
    FetchVehiclesParams,
    MaintenanceRecord,
    MaintenanceRecordResponse,
    Note,
    NoteResponse,
    Reservation,
    Vehicle,
    VehicleResponse
} from "./miscs/types.ts";

export

const remoteUrl = "http://localhost:8084";

export const fetchCarModels = async (params: FetchModelsParams = {}): Promise<CarModelResponse> => {
    try {
        const query = new URLSearchParams();

        if (params.page !== undefined) query.append("page", params.page.toString());
        if (params.limit !== undefined) query.append("limit", params.limit.toString());
        if (params.brand) query.append("brand", params.brand);
        if (params.segment) query.append("segment", params.segment);
        if (params.transmissionType) query.append("transmissionType", params.transmissionType);
        if (params.engineType) query.append("engineType", params.engineType);
        if (params.minPrice !== undefined) query.append("minPrice", params.minPrice.toString());
        if (params.maxPrice !== undefined) query.append("maxPrice", params.maxPrice.toString());
        if (params.year !== undefined) query.append("year", params.year.toString());

        const response = await fetch(`${remoteUrl}/api/v1/models/?${query.toString()}`, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
            },
            credentials: "include",
        });

        if (!response.ok) {
            new Error("No car models to display");
        }

        return response.json();
    }catch (error: any) {
        return error.message;
    }
};


export const fetchCarModelById = async (carModelId: string): Promise<CarModel> => {
    try {
        const response = await fetch(`${remoteUrl}/api/v1/models/${carModelId}/`, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
            },
            credentials: "include",
        });

        if (!response.ok) {
            let errorMessage = `Car model with ID ${carModelId} not found`;

            try {
                const errorData = await response.json();
                if (errorData?.detail) {
                    errorMessage = errorData.detail;
                }
            } catch (parseError) {

            }
            throw new Error(errorMessage);
        }

        return await response.json();
    } catch (error: any) {
        if (error instanceof TypeError && error.message === "Failed to fetch") {
            throw new Error("Network error: Could not retrieve car model.");
        }
        if (error instanceof Error) {
            throw new Error(error.message);
        }
        throw new Error('An unknown error occurred');
    }
};

export const addCarModel = async (carModel: CarModel, csrf: string): Promise<CarModel> => {
    const response = await fetch(`${remoteUrl}/api/v1/models/`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrf,
        },
        body: JSON.stringify(carModel),
        credentials: "include",
    });

    if (!response.ok) {
        throw new Error("Failed to add car model");
    }

    return response.json();
}

export const updateCarModel = async (carModelId: string, carModel: CarModel, csrf: string): Promise<CarModel> => {
    const response = await fetch(`${remoteUrl}/api/v1/models/${carModelId}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrf,
        },
        body: JSON.stringify(carModel),
        credentials: "include",
    });

    if (!response.ok) {
        throw new Error("Failed to update car model");
    }

    return response.json();
};

export const deleteCarModel = async (carModelId: string, csrf: string): Promise<void> => {
    const response = await fetch(`${remoteUrl}/api/v1/models/${carModelId}`, {
        method: "DELETE",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrf,
        },
        credentials: "include",
    });

    if (!response.ok) {
        throw new Error("Failed to delete car model");
    }
};

export const getVehicles = async (params: FetchVehiclesParams): Promise<VehicleResponse> => {
    const query = new URLSearchParams();

    if (params.limit !== undefined) query.append("limit", params.limit.toString());
    if (params.page !== undefined) query.append("page", params.page.toString());
    if (params.sort) query.append("sort", params.sort);
    if (params.status) query.append("status", params.status);
    if (params.needsCleaning !== undefined) query.append("needsCleaning", params.needsCleaning.toString());
    if (params.needsRepair !== undefined) query.append("needsRepair", params.needsRepair.toString());
    if (params.minKilometers !== undefined) query.append("minKilometers", params.minKilometers.toString());
    if (params.maxKilometers !== undefined) query.append("maxKilometers", params.maxKilometers.toString());
    if (params.carModelId !== undefined) query.append("carModelId", params.carModelId.toString());

    try {
        const response = await fetch(`${remoteUrl}/api/v1/vehicles/?${query.toString()}`, {
            method: "GET",
            headers: {
                "Accept": "application/json",
            },
        });

        if (!response.ok) {
            let errorMessage = `Failed to fetch vehicles`;

            try {
                const errorData = await response.json();
                if (errorData?.detail) {
                    errorMessage = errorData.detail;
                }
            } catch (parseError) {

            }
            throw new Error(errorMessage);
        }

        return await response.json() as VehicleResponse;
    } catch (error: any) {
        if (error instanceof TypeError && error.message === "Failed to fetch") {
            throw new Error("Network error: Could not retrieve vehicles.");
        }

        if (error instanceof Error) {
            throw new Error(error.message);
        }
        throw new Error("An unknown error occurred");
    }
};

export const getVehicleById = async (vehicleId: string): Promise<Vehicle> => {
    try {
        const response = await fetch(`${remoteUrl}/api/v1/vehicles/${vehicleId}/`, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
            },
        });

        if (!response.ok) {
            let errorMessage = `Failed to fetch vehicle`;

            try {
                const errorData = await response.json();
                if (errorData?.detail) {
                    errorMessage = errorData.detail;
                }
            } catch (parseError) {

            }

            throw new Error(errorMessage);
        }

        return response.json();
    }catch (error) {
        if (error instanceof Error) {
            throw new Error(error.message);
        }
        throw new Error("An unknown error occurred");
    }
};

export const addVehicle = async (vehicle: Vehicle, csrf: string): Promise<VehicleResponse> => {
    const response = await fetch(`${remoteUrl}/api/v1/vehicles/`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrf,
        },
        body: JSON.stringify(vehicle),
        credentials: "include",
    });

    if (!response.ok) {
        throw new Error("Failed to add vehicle");
    }

    return response.json();
};

export const updateVehicle = async (vehicleId: string, vehicle: Vehicle, csrf: string): Promise<VehicleResponse> => {
    const response = await fetch(`${remoteUrl}/api/v1/vehicles/${vehicleId}/`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrf,
        },
        body: JSON.stringify(vehicle),
        credentials: "include",
    });

    if (!response.ok) {
        throw new Error("Failed to update vehicle");
    }

    return response.json();
};

export const deleteVehicle = async (vehicleId: string, csrf: string): Promise<void> => {
    const response = await fetch(`${remoteUrl}/api/v1/vehicles/${vehicleId}/`, {
        method: "DELETE",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrf,
        },
        credentials: "include",
    });

    if (!response.ok) {
        throw new Error("Failed to delete vehicle");
    }
}

export const getMaintenanceRecords = async (vehicleId: string, csrf: string, params?: FetchMaintenanceParams): Promise<MaintenanceRecordResponse> => {
    const query = new URLSearchParams();

    if (params) {
        if (params.page !== undefined) query.append("page", params.page.toString());
        if (params.limit !== undefined) query.append("limit", params.limit.toString());
        if (params.type) query.append("type", params.type);
        if (params.startDate) query.append("startDate", params.startDate);
        if (params.endDate) query.append("endDate", params.endDate);
        if (params.sort) query.append("sort", params.sort);
    }

    const queryString = query.toString();

    const url = `${remoteUrl}/api/v1/vehicles/${vehicleId}/maintenances/${queryString ? `?${queryString}` : ''}`;

    try {
        const response = await fetch(url, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-Token": csrf,
            },
            credentials: "include",
        });

        if (!response.ok) {
            let errorMessage = `Failed to fetch maintenance records`;

            try {
                const errorData = await response.json();
                if (errorData?.detail) {
                    errorMessage = errorData.detail;
                }
            } catch (parseError) {

            }

            throw new Error(errorMessage);
        }

        return response.json();
    }catch (error) {
        if (error instanceof Error) {
            throw new Error(error.message);
        }
        throw new Error("An unknown error occurred");
    }
};

export const addMaintenanceRecord = async (vehicleId: string, maintenanceRecord: MaintenanceRecord, csrf: string): Promise<MaintenanceRecordResponse> => {
    const response = await fetch(`${remoteUrl}/api/v1/vehicles/${vehicleId}/maintenances/`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrf,
        },
        body: JSON.stringify(maintenanceRecord),
        credentials: "include",
    });

    if (!response.ok) {
        throw new Error("Failed to add maintenance record");
    }

    return response.json();
};

export const getMaintenanceRecordById = async (vehicleId: string, recordId: string): Promise<MaintenanceRecord> => {
    try {
        const response = await fetch(`${remoteUrl}/api/v1/vehicles/${vehicleId}/maintenances/${recordId}`, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
            },
            credentials: "include",
        });

        if (!response.ok) {
            let errorMessage = `Failed to fetch maintenance record`;

            try {
                const errorData = await response.json();
                if (errorData?.detail) {
                    errorMessage = errorData.detail;
                }
            } catch (parseError) {

            }

            throw new Error(errorMessage);
        }

        return response.json();
    }catch (error) {
        if (error instanceof Error) {
            throw new Error(error.message);
        }
        throw new Error("An unknown error occurred");
    }
}

export const updateMaintenanceRecord = async (vehicleId: string, recordId: string, maintenanceRecord: MaintenanceRecord, csrf: string): Promise<MaintenanceRecordResponse> => {
    try {
        const response = await fetch(`${remoteUrl}/api/v1/vehicles/${vehicleId}/maintenances/${recordId}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-Token": csrf,
            },
            body: JSON.stringify(maintenanceRecord),
            credentials: "include",
        });

        if (!response.ok) {
            let errorMessage = `Failed to update maintenance record`;

            try {
                const errorData = await response.json();
                if (errorData?.detail) {
                    errorMessage = errorData.detail;
                }
            } catch (parseError) {

            }

            throw new Error(errorMessage);
        }

        return response.json();
    }catch (error) {
        if (error instanceof Error) {
            throw new Error(error.message);
        }
        throw new Error("An unknown error occurred");
    }
};

export const getNotes = async (vehicleId: string, params?: FetchNotesParams): Promise<NoteResponse> => {
    const query = new URLSearchParams();

    if (params) {
        if (params.page !== undefined) query.append("page", params.page.toString());
        if (params.limit !== undefined) query.append("limit", params.limit.toString());
        if (params.author) query.append("author", params.author);
        if (params.startDate) query.append("startDate", params.startDate);
        if (params.endDate) query.append("endDate", params.endDate);
        if (params.sort) query.append("sort", params.sort);
    }

    const queryString = query.toString();

    try {
        const url = `${remoteUrl}/api/v1/vehicles/${vehicleId}/notes/${queryString ? `?${queryString}` : ''}`;

        const response = await fetch(url, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
            },
            credentials: "include",
        });

        if (!response.ok) {
            let errorMessage = `Failed to fetch notes`;

            try {
                const errorData = await response.json();
                if (errorData?.detail) {
                    errorMessage = errorData.detail;
                }
            } catch (parseError) {

            }

            throw new Error(errorMessage);
        }

        return response.json();
    }catch (error) {
        if (error instanceof Error) {
            console.log(error);
            throw new Error(error.message);
        }
        throw new Error("An unknown error occurred");
    }
};

export const addNote = async (vehicleId: string, note: { content: string }, csrf: string): Promise<Note> => {
    console.log(note);
    const response = await fetch(`${remoteUrl}/api/v1/vehicles/${vehicleId}/notes/`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrf,
        },
        body: JSON.stringify(note),
        credentials: "include",
    });

    if (!response.ok) {
        let errorMessage = `Failed to add note`;

        try {
            const errorData = await response.json();
            if (errorData?.detail) {
                errorMessage = errorData.detail;
            }
        } catch (parseError) {

        }

        throw new Error(errorMessage);
    }

    return response.json();
};

export const getAvailableVehicles = async (startDate: string, endDate: string): Promise<Vehicle[]> => {
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/available?startDate=${startDate}&endDate=${endDate}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            },
            credentials: 'include',
        });

        if (!response.ok) {
            let errorMessage = 'Failed to fetch available vehicles';
            try {
                const errorData = await response.json();
                if (errorData && errorData.detail) {
                    errorMessage = errorData.detail;
                }
            } catch (parseError) {

            }
            throw new Error(errorMessage);
        }

        return await response.json();
    } catch (error) {
        console.error('Error fetching available vehicles:', error);
        throw error;
    }
};

export const bookVehicle = async (bookingData: BookingRequest, csrf: string): Promise<BookingResponse> => {
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-Token': csrf,
            },
            body: JSON.stringify(bookingData),
            credentials: 'include',

        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.detail || 'Failed to book vehicle');
        }

        return data as BookingResponse;
    } catch (error) {
        console.error('Error booking vehicle:', error);
        throw error instanceof Error 
            ? error 
            : new Error('An unknown error occurred while booking the vehicle');
    }
};

export const getUserReservations = async (): Promise<Reservation[]> => {
    // eslint-disable-next-line no-useless-catch
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/user/`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            },
            credentials: 'include',
        });

        const data = await response.json();

        if (!response.ok) {
            let errorMessage = 'Failed to fetch reservations';
            if (data && data.detail) {
                errorMessage = data.detail;
            }
            throw new Error(errorMessage);
        }
        return await data;
    } catch (error) {
        throw error;
    }
}

export const getReservationById = async (reservationId: number): Promise<BookingResponse> => {
    // eslint-disable-next-line no-useless-catch
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/${reservationId}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            },
            credentials: 'include',
        });

        const data = await response.json();

        if (!response.ok) {
            let errorMessage = 'Failed to fetch reservation';
            if (data && data.detail) {
                errorMessage = data.detail;
            }
            throw new Error(errorMessage);
        }
        return data;
    } catch (error) {
        throw error;
    }
}

export const cancelReservation = async (reservationId: number, csrf: string): Promise<Response> => {
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/${reservationId}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-Token': csrf,
            },
            credentials: 'include',
        });

        const data = response;

        if (!response.ok) {
            throw new Error("Failed to cancel reservation");
        }
        return data;
    } catch (error) {
        console.error('Error cancelling reservation:', error);
        throw error;
    }
}

export const deleteReservation = async (reservationId: number): Promise<Response> => {
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/${reservationId}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
            },
        });

        const data = await response.json();

        if (!response.ok) {
            let errorMessage = 'Failed to delete reservation';
            if(data && data.detail) {
                errorMessage = data.detail;
            }
            throw new Error(errorMessage);
        }

        return data;
    } catch (error) {
        console.error('Error deleting reservation:', error);
        throw error;
    }
}

export const updateReservation = async (
    reservationId: number,
    startDate: string,
    endDate: string
): Promise<Reservation> => {
    // eslint-disable-next-line no-useless-catch
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/${reservationId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ startDate, endDate }),
        });

        const data = await response.json();

        if (!response.ok) {
            let errorMessage = 'Failed to update reservation';
            if(data && data.detail) {
                errorMessage = data.detail;
            }
            throw new Error(errorMessage);
        }
        return data;
    } catch (error) {
        throw error;
    }
}

export const pickUpVehicle = async (reservationId: number, csrf: string): Promise<string> => {
    // eslint-disable-next-line no-useless-catch
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/pickup/${reservationId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-Token': csrf,
            },
            credentials: 'include',
        });

        if (!response.ok) {
            try {
                const errorData = await response.json();
                let errorMessage = 'Failed to pick up vehicle';
                if(errorData && errorData.detail) {
                    errorMessage = errorData.detail;
                }
                throw new Error(errorMessage);
            } catch {
                throw new Error(`Failed to pick up vehicle: ${response.statusText}`);
            }
        }
        return await response.text();
    } catch (error) {
        throw error;
    }
}

export const dropOffVehicle = async (reservationId: number, csrf: string): Promise<string> => {
    // eslint-disable-next-line no-useless-catch
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/dropoff/${reservationId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-Token': csrf,
            },
            credentials: 'include',
        });

        if (!response.ok) {
            try {
                const errorData = await response.json();
                let errorMessage = 'Failed to drop off vehicle';
                if(errorData && errorData.detail) {
                    errorMessage = errorData.detail;
                }
                throw new Error(errorMessage);
            } catch {
                throw new Error(`Failed to drop off vehicle: ${response.statusText}`);
            }
        }

        return await response.text();
    } catch (error) {
        throw error;
    }
}

export const payReservation = async (reservationId: number, csrf: string): Promise<string> => {
    // eslint-disable-next-line no-useless-catch
    try {
        const response = await fetch(`${remoteUrl}/api/v1/reservations/payment/${reservationId}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-Token': csrf,
            },
            credentials: 'include',
        });

        if (!response.ok) {
            try {
                const errorData = await response.json();
                let errorMessage = 'Failed to pay for reservation';
                if(errorData && errorData.detail) {
                    errorMessage = errorData.detail;
                }
                throw new Error(errorMessage);
            } catch {
                throw new Error(`Failed to pay for reservation: ${response.statusText}`);
            }
        }

        return await response.text();
    } catch (error) {
        throw error;
    }
}