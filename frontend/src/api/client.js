import axios from 'axios';
import { API_ENDPOINTS, STORAGE_KEYS, ROUTE_PATHS } from '../constants';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
});

let currentToken = null;

export function setAuthToken(token) {
  currentToken = token;
  if (token) {
    api.defaults.headers.common['Authorization'] = `Bearer ${token}`;
  } else {
    delete api.defaults.headers.common['Authorization'];
  }
}

export function syncAuthHeaderFromStorage() {
  const token = sessionStorage.getItem(STORAGE_KEYS.TOKEN);
  if (token) {
    setAuthToken(token);
  }
}

api.interceptors.request.use((config) => {
  if (currentToken) {
    config.headers.Authorization = `Bearer ${currentToken}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const url = String(error.config?.url ?? '');
      if (url.includes(API_ENDPOINTS.AUTH_LOGIN)) {
        return Promise.reject(error);
      }
      if (currentToken) {
        sessionStorage.removeItem(STORAGE_KEYS.TOKEN);
        sessionStorage.removeItem(STORAGE_KEYS.USER);
        setAuthToken(null);
        window.location.href = ROUTE_PATHS.LOGIN;
      }
    }
    return Promise.reject(error);
  }
);

export default api;
