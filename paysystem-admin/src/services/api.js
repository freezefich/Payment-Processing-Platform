import axios from 'axios'
import { useAuthStore } from '@/stores/auth.store'

const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
})

const raw = axios.create({
    baseURL: "/api",
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
    },
});

// lock + очередь запросов
let isRefreshing = false;
let refreshQueue = [];

function flushQueue(error, newAccessToken) {
    refreshQueue.forEach(({ resolve, reject, config }) => {
        if (error) {
            reject(error);
        } else {
            config.headers = config.headers ?? {};
            config.headers.Authorization = `Bearer ${newAccessToken}`;
            resolve(api(config));
        }
    });
    refreshQueue = [];
}

api.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    const token = authStore.accessToken
    
    console.log(`[API Request] ${config.method?.toUpperCase()} ${config.url}`, {
      params: config.params,
      hasToken: !!token
    })
    
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    return config
  },
  (error) => {
    console.error('[API Request Error]', error)
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => {
    console.log(`[API Response] ${response.config.method?.toUpperCase()} ${response.config.url}`, {
      status: response.status,
      dataType: typeof response.data,
      isArray: Array.isArray(response.data),
      dataLength: Array.isArray(response.data) ? response.data.length : 'N/A'
    })
    return response
  },
  async (error) => {
    console.error(`[API Error] ${error.config?.method?.toUpperCase()} ${error.config?.url}`, {
      status: error.response?.status,
      statusText: error.response?.statusText,
      data: error.response?.data,
      message: error.message
    })

    const status = error.response?.status;
    const originalRequest = error.config;

      if (!originalRequest) return Promise.reject(error);

      const isAuthError = status === 401 || status === 403;
      if (!isAuthError) return Promise.reject(error);

      const url = originalRequest.url || "";
      if (
          url.includes("/auth/login") ||
          url.includes("/auth/refresh") ||
          url.includes("/auth/password/reset")
      ) {
          return Promise.reject(error);
      }

      if (originalRequest._retry) {
          return Promise.reject(error);
      }
      originalRequest._retry = true;

      const authStore = useAuthStore();

      if (!authStore.refreshToken) {
          console.warn("[API] No refresh token - logging out");
          authStore.logout();
          window.location.href = "/login";
          return Promise.reject(error);
      }

      if (isRefreshing) {
          return new Promise((resolve, reject) => {
              refreshQueue.push({ resolve, reject, config: originalRequest });
          });
      }

      isRefreshing = true;

      try {
          console.warn("[API] Access expired - trying refresh");

          const refreshResp = await raw.post("/auth/refresh", {
              refreshToken: authStore.refreshToken,
          });

          const newAccess = refreshResp.data?.accessToken;
          const newRefresh = refreshResp.data?.refreshToken;

          if (!newAccess || !newRefresh) {
              throw new Error("Refresh response missing tokens");
          }

          authStore.accessToken = newAccess;
          authStore.refreshToken = newRefresh;
          authStore.isAuthenticated = true;

          localStorage.setItem("accessToken", newAccess);
          localStorage.setItem("refreshToken", newRefresh);
          localStorage.setItem("isAuthenticated", "true");

          flushQueue(null, newAccess);

          originalRequest.headers = originalRequest.headers ?? {};
          originalRequest.headers.Authorization = `Bearer ${newAccess}`;
          return api(originalRequest);
      } catch (refreshError) {
          console.warn("[API] Refresh failed - logging out", refreshError);
          flushQueue(refreshError, null);

          authStore.logout();
          window.location.href = "/login";
          return Promise.reject(refreshError);
      } finally {
          isRefreshing = false;
      }
  }
)

export default api
