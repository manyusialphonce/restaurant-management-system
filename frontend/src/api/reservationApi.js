import axiosClient from './axiosClient';

export const getReservations = () => axiosClient.get('/reservations');
export const getReservation = (id) => axiosClient.get(`/reservations/${id}`);
export const createReservation = (data) => axiosClient.post('/reservations', data);
export const updateReservationStatus = (id, status) =>
  axiosClient.patch(`/reservations/${id}/status`, { status });
export const deleteReservation = (id) => axiosClient.delete(`/reservations/${id}`);
