
import axios from "axios";

// API CONFIGURATION
const API = axios.create({
    baseURL:
        process.env.REACT_APP_API_URL ||
        "http://localhost:8080"
});

// SESSION MANAGEMENT
export const clearSession = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    localStorage.removeItem("role");
    localStorage.removeItem("user");
};

export const isAuthenticated = () =>
    Boolean(localStorage.getItem("token"));

export const getCurrentRole = () =>
    localStorage.getItem("role");

export const getCurrentUserId = () =>
    localStorage.getItem("userId");

// ATTACH JWT TO REQUESTS
API.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem("token");

        if (token) {
            config.headers = config.headers || {};
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config;
    },
    (error) => Promise.reject(error)
);

// HANDLE API RESPONSES
API.interceptors.response.use(
    (response) => response,
    (error) => {
        const status = error.response?.status;
        const requestUrl = error.config?.url || "";

        const isAuthenticationRequest =
            requestUrl.includes("/users/login") ||
            requestUrl.includes("/users/register");

        if (status === 401 && !isAuthenticationRequest) {
            clearSession();

            if (window.location.pathname !== "/login") {
                window.location.assign("/login");
            }
        }

        if (status === 403) {
            console.warn(
                "Access denied: insufficient permissions."
            );
        }

        return Promise.reject(error);
    }
);

export default API;
