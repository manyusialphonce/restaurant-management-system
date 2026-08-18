import axiosClient from './axiosClient';

export const login = (credentials) => axiosClient.post('/auth/login', credentials);

export const registerCustomer = (data) => axiosClient.post('/auth/register/customer', data);

export const registerEmployee = (data) => axiosClient.post('/auth/register/employee', data);
