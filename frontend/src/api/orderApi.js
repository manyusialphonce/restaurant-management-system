import axiosClient from './axiosClient';

export const getOrders = () => axiosClient.get('/orders');
export const getOrder = (id) => axiosClient.get(`/orders/${id}`);
export const createOrder = (data) => axiosClient.post('/orders', data);
export const updateOrderStatus = (id, status) => axiosClient.patch(`/orders/${id}/status`, { status });
export const deleteOrder = (id) => axiosClient.delete(`/orders/${id}`);
