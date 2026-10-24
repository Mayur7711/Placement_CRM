import axios from "axios";
import { API_BASE_URL, TOKEN_KEY } from "../constants/appConstants";

const axiosClient = axios.create({ baseURL: API_BASE_URL });

// Adds the login token to every request automatically
axiosClient.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default axiosClient;