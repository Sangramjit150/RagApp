import axios from "axios";
const api = axios.create({
  baseURL:  "import.meta.env.VITE_API_BASE_URL",
  timeout: 20000,
});
export function setupApi(store) {
  api.interceptors.request.use((config) => {
    const token = store.getState().auth.accessToken;
    if (token && !["/api/auth/login", "/api/auth/register"].includes(config.url))
      config.headers.Authorization = `Bearer ${token}`;
    return config;
  });
  api.interceptors.response.use(
    (response) => response,
    (error) => {
      const token = store.getState().auth.accessToken;
      if (
        error.response?.status === 401 &&
        !error.config?.deferSessionExpiry  &&
        token &&
        error.config?.headers?.get("Authorization") === `Bearer ${token}`
      )
        store.dispatch({ type: "auth/clearCredentials" });
      return Promise.reject(error);
    },
  );
}
export function errorPayload(error) {
  return {
    status:
      error.response?.status ||
      (axios.isCancel(error)
        ? "CANCELLED"
        : ["ECONNABORTED", "ETIMEDOUT"].includes(error.code)
          ? "TIMEOUT_ERROR"
          : "FETCH_ERROR"),
    data: error.response?.data || null,
    message:
      error.response?.data?.error?.message || error.message || "Request failed",
  };
}
export default api;
