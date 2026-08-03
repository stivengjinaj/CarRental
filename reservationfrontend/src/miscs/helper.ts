export function capitalize(text: string): string {
    return text[0].toUpperCase() + text.slice(1);
}

export const calculateDays = (
    startDate: string | Date,
    endDate: string | Date
): number => {
    const start = startDate instanceof Date ? startDate : new Date(startDate);
    const end = endDate instanceof Date ? endDate : new Date(endDate);

    start.setHours(0, 0, 0, 0);
    end.setHours(0, 0, 0, 0);

    const diffTime = Math.abs(end.getTime() - start.getTime());

    return Math.floor(diffTime / (1000 * 60 * 60 * 24)) + 1;
};

export const getVehicleStatusColorClass = (status: string): string => {
    switch (status) {
        case "AVAILABLE":
            return "success";
        case "RENTED":
            return "danger";
        case "MAINTENANCE":
            return "info";
        default:
            return "secondary";
    }
};

export const getStatusColorClass = (status: string): string => {
    switch (status) {
        case 'COMPLETED':
            return 'success';
        case 'CANCELLED':
            return 'danger';
        case 'CONFIRMED':
            return 'info';
        default:
            return 'secondary';
    }
};

export const formatDate = (dateString: string): string => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
    });
};

export const isToday = (date: string): boolean => {
    const inputDate = new Date(date);
    const today = new Date();
    return (
        inputDate.getFullYear() === today.getFullYear() &&
        inputDate.getMonth() === today.getMonth() &&
        inputDate.getDate() === today.getDate()
    );
}