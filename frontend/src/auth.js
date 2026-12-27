import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api } from './api';

const KEY = 'roleflow-login';
const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

/** Remembers the login until the tab is closed. `user` is undefined while the saved login is being read. */
export function AuthProvider({ children }) {
  const [login, setLogin] = useState(undefined);

  useEffect(() => {
    let saved = null;
    try {
      saved = JSON.parse(sessionStorage.getItem(KEY));
    } catch { /* storage is blocked or broken: just log in again */ }
    // eslint-disable-next-line react-hooks/set-state-in-effect -- the browser's storage does not exist while the page is built
    setLogin(saved);
  }, []);

  const enter = useCallback((next) => {
    setLogin(next);
    try {
      if (next) sessionStorage.setItem(KEY, JSON.stringify(next));
      else sessionStorage.removeItem(KEY);
    } catch { /* works without storage too, until the page is refreshed */ }
  }, []);

  const value = useMemo(() => ({
    user: login === undefined ? undefined : login?.employee ?? null,
    token: login?.token,
    enter,
    logout: () => enter(null),
    /** Like api(), but sends the token, and logs out when the token is no longer accepted. */
    call: async (path, options) => {
      try {
        return await api(path, { ...options, token: login?.token });
      } catch (e) {
        if (e.status === 401) enter(null);
        throw e;
      }
    },
  }), [login, enter]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
