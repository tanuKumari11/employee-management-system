const rupees = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 });

export const money = (value) => rupees.format(value);
export const day = (iso) => new Date(`${iso}T00:00`).toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short' });
export const monthName = (month) => new Date(`${month}-01T00:00`).toLocaleDateString('en-IN', { month: 'long', year: 'numeric' });
export const time = (value) => (value ? new Date(`2000-01-01T${value}`).toLocaleTimeString('en-IN', { hour: 'numeric', minute: '2-digit' }) : '–');
export const hours = (minutes) => (minutes ? `${Math.floor(minutes / 60)} h ${minutes % 60} min` : '–');

/** The office works on Indian time, wherever the visitor is. Gives for example 2026-12-28. */
export const today = () => new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Kolkata' }).format(new Date());

export const ROLES = { ADMIN: 'Admin', HR: 'HR', EMPLOYEE: 'Employee' };
