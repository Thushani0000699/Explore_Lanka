import { createContext, useContext, useEffect, useState } from 'react';
import { api } from '../lib/api';
const Context = createContext(null);
export function AuthProvider({ children }) {
    const [user, setUser] = useState(null), [loading, setLoading] = useState(true);
    function logout() { sessionStorage.removeItem('explore-token'); setUser(null); }
    useEffect(() => {
        let active = true;
        const load = async () => {
            try {
                if (sessionStorage.getItem('explore-token')) {
                    const { data } = await api.get('/me');
                    if (active)
                        setUser(data);
                }
            }
            catch {
                logout();
            }
            finally {
                if (active)
                    setLoading(false);
            }
        };
        load();
        window.addEventListener('auth-expired', logout);
        return () => { active = false; window.removeEventListener('auth-expired', logout); };
    }, []);
    async function signIn(values, register = false) {
        const { data } = await api.post(register ? '/auth/register' : '/auth/login', values);
        sessionStorage.setItem('explore-token', data.token);
        try {
            const me = await api.get('/me');
            setUser(me.data);
        }
        catch (e) {
            logout();
            throw e;
        }
    }
    return <Context.Provider value={{ user, setUser, loading, signIn, logout, role: user?.roles?.[0]?.name }}>{children}</Context.Provider>;
}
export const useAuth = () => useContext(Context);
