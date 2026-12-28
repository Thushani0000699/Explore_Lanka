import axios from 'axios';
export const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || '/api', timeout: 15000 });
api.interceptors.request.use(config => {
    const token = sessionStorage.getItem('explore-token');
    if (token)
        config.headers.Authorization = `Bearer ${token}`;
    return config;
});
api.interceptors.response.use(r => r, error => {
    if (error.response?.status === 401 && !error.config.url.startsWith('/auth/'))
        window.dispatchEvent(new Event('auth-expired'));
    return Promise.reject(error);
});
export const errorMessage = e => e.response?.data?.message || (e.code === 'ERR_NETWORK' ? 'We could not reach the server. Please check that the backend is running.' : 'Something went wrong. Please try again.');
