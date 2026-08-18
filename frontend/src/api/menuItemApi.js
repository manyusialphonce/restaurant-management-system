import axiosClient from './axiosClient';

export const getMenuItems = (availableOnly = false) =>
  axiosClient.get('/menu-items', { params: { availableOnly } });
export const getMenuItem = (id) => axiosClient.get(`/menu-items/${id}`);
export const createMenuItem = (data) => axiosClient.post('/menu-items', data);
export const updateMenuItem = (id, data) => axiosClient.put(`/menu-items/${id}`, data);
export const deleteMenuItem = (id) => axiosClient.delete(`/menu-items/${id}`);
