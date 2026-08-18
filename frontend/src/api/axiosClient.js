import axios from 'axios';

// A relative path works in both modes:
//  - Production: frontend is built into backend/src/main/resources/static,
//    so it's served from the SAME origin as the API (http://localhost:8080).
//  - Development: "npm run dev" (port 5173) proxies "/api/*" to the backend
//    on :8080 automatically (see vite.config.js), so no separate URL is needed.
const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

const axiosClient = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

// Attach the JWT (if present) to every outgoing request.
axiosClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Centralised handling: if the token has expired/is invalid, force a re-login.
axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default axiosClient;
