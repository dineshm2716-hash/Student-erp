import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import api, { refreshSession, setAccessToken, setAuthFailureHandler } from '../services/api';

const Ctx = createContext(null);
export const useAuth = () => useContext(Ctx);
const ADMIN_ROLES = ['ADMIN', 'SUPER_ADMIN'];

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setAuthFailureHandler(() => { setAccessToken(null); setUser(null); });
    // On page load, silently ask for a new access token using the refresh cookie.
    refreshSession().then((d) => setUser(d.user)).catch(() => setUser(null)).finally(() => setLoading(false));
  }, []);

  const value = useMemo(() => {
    const roles = user?.roles ?? [];
    return {
      user, loading, roles,
      isAdmin: roles.some((r) => ADMIN_ROLES.includes(r)),
      isTeacher: roles.includes('TEACHER'),
      isStudent: roles.includes('STUDENT'),
      isParent: roles.includes('PARENT'),
      login: async (identifier, password) => {
        const { data } = await api.post('/auth/login', { identifier, password });
        setAccessToken(data.accessToken);
        setUser(data.user);
        return data.user;
      },
      logout: async () => {
        try { await api.post('/auth/logout'); } catch { /* ignore */ }
        setAccessToken(null);
        setUser(null);
      },
    };
  }, [user, loading]);

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}
