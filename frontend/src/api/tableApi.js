import axiosClient from './axiosClient';

export const getTables = () => axiosClient.get('/tables');
export const getTable = (id) => axiosClient.get(`/tables/${id}`);
export const createTable = (data) => axiosClient.post('/tables', data);
export const updateTable = (id, data) => axiosClient.put(`/tables/${id}`, data);
export const deleteTable = (id) => axiosClient.delete(`/tables/${id}`);
