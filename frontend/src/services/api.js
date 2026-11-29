import axios from 'axios';

// The access token lives ONLY in memory (this variable). The refresh token is an HttpOnly cookie
// that JavaScript can never read. Nothing sensitive goes into localStorage.
let accessToken = null;
let onAuthFailure = () => {};
export const setAccessToken = (t) => { accessToken = t; };
export const setAuthFailureHandler = (fn) => { onAuthFailure = fn; };

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || '/api', withCredentials: true });

api.interceptors.request.use((cfg) => {
  if (accessToken) cfg.headers.Authorization = `Bearer ${accessToken}`;
  return cfg;
});

// One shared refresh call, even if several requests fail at the same time.
let refreshing = null;
export function refreshSession() {
  refreshing ??= axios
    .post(`${api.defaults.baseURL}/auth/refresh`, null, { withCredentials: true })
    .then((r) => { setAccessToken(r.data.accessToken); return r.data; })
    .finally(() => { refreshing = null; });
  return refreshing;
}

// Global error handling: on 401, try to refresh once and replay the request; otherwise log the user out.
api.interceptors.response.use(
  (r) => r,
  async (err) => {
    const { config, response } = err;
    if (response?.status === 401 && config && !config._retry && !config.url.startsWith('/auth/')) {
      config._retry = true;
      try {
        await refreshSession();
        config.headers.Authorization = `Bearer ${accessToken}`;
        return api(config);
      } catch {
        onAuthFailure();
      }
    }
    return Promise.reject(err);
  }
);

export const errMsg = (e) => e?.response?.data?.message || (e?.request ? 'Cannot reach the server. Is the backend running?' : e?.message) || 'Something went wrong';
export default api;
