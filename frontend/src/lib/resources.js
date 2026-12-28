const field = (name, label, type = 'text', extra = {}) => ({ name, label, type, ...extra });
const description = field('description', 'Description', 'textarea', { maxLength: 2000 });
const available = field('availability', 'Available', 'checkbox');
const image = field('imageUrl', 'Image', 'image');
export const resources = {
    destinations: { title: 'Destinations', singular: 'destination', role: 'TOURISM_OPERATION_MANAGER', fields: [field('name', 'Name'), field('location', 'Location'), description, image, field('category', 'Category', 'select', { options: ['Nature', 'Beach', 'Heritage', 'Culture', 'Wildlife', 'Adventure'] }), available] },
    packages: { title: 'Tour packages', singular: 'package', role: 'TOURISM_OPERATION_MANAGER', fields: [field('packageName', 'Package name'), field('destinationId', 'Destination', 'relation', { source: 'destinations' }), field('duration', 'Duration (days)', 'number', { min: 1, max: 90 }), field('price', 'Price per person (LKR)', 'number', { min: 0.01, step: 0.01 }), description, image, available] },
    offers: { title: 'Offers & promotions', singular: 'offer', role: 'MARKETING_MANAGER', fields: [field('title', 'Title'), description, field('discountPercentage', 'Discount (%)', 'number', { min: 1, max: 90 }), field('startDate', 'Start date', 'date'), field('endDate', 'End date', 'date'), field('packageId', 'Package', 'relation', { source: 'packages' })] },
    vehicles: { title: 'Vehicles', singular: 'vehicle', role: 'TRANSPORT_MANAGER', fields: [field('vehicleNumber', 'Vehicle number'), field('vehicleType', 'Vehicle type'), field('capacity', 'Passenger capacity', 'number', { min: 1, max: 100 }), field('driverName', 'Driver name'), available] },
    schedules: { title: 'Transport schedules', singular: 'schedule', role: 'TRANSPORT_MANAGER', fields: [field('vehicleId', 'Vehicle', 'relation', { source: 'vehicles' }), field('date', 'Date', 'date'), field('pickupLocation', 'Pickup location'), field('dropLocation', 'Drop-off location')] },
    events: { title: 'Events', singular: 'event', role: 'EVENT_MANAGER', fields: [field('eventName', 'Event name'), description, field('location', 'Location'), field('date', 'Date', 'date'), image, available] },
    activities: { title: 'Activities', singular: 'activity', role: 'EVENT_MANAGER', fields: [field('name', 'Name'), description, field('price', 'Price (LKR)', 'number', { min: 0, step: 0.01 }), field('duration', 'Duration (minutes)', 'number', { min: 1, max: 1440 })] }
};
export const roleNames = { TOURIST: 'Your travel dashboard', TOURISM_OPERATION_MANAGER: 'Tourism operations', BOOKING_MANAGER: 'Booking management', MARKETING_MANAGER: 'Marketing & promotions', TRANSPORT_MANAGER: 'Transport management', EVENT_MANAGER: 'Events & activities' };
