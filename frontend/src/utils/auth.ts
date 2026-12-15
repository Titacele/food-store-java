
import type { Usuario } from "../types/models";
const KEY="foodstore_session";
export const getSession = (): Usuario | null => {
  const raw = localStorage.getItem(KEY);
  return raw ? JSON.parse(raw) : null;
};
export const saveSession = (user: Usuario) => localStorage.setItem(KEY, JSON.stringify(user));
export const logout = () => localStorage.removeItem(KEY);
export const requireAuth = (roles?: string[]) => {
  const user = getSession();
  if(!user){ window.location.href="/src/pages/auth/login/login.html"; return null; }
  if(roles && !roles.includes(user.rol)){ window.location.href="/src/pages/auth/login/login.html"; return null; }
  return user;
};
