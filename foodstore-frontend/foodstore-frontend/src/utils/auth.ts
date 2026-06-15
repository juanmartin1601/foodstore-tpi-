import type { Usuario } from '../types/index.ts';

const SESSION_KEY = 'foodstore_session';

export function getSession(): Usuario | null {
  const data = localStorage.getItem(SESSION_KEY);
  return data ? JSON.parse(data) : null;
}
export function saveSession(user: Usuario) {
  localStorage.setItem(SESSION_KEY, JSON.stringify(user));
}
export function clearSession() {
  localStorage.removeItem(SESSION_KEY);
}
export function requireAuth(allowedRoles?: string[]): Usuario {
  const user = getSession();
  if (!user) { window.location.href = '/src/pages/auth/login/index.html'; throw new Error('No auth'); }
  if (allowedRoles && !allowedRoles.includes(user.rol)) {
    window.location.href = '/src/pages/auth/login/index.html'; throw new Error('No role');
  }
  return user;
}
export function redirectByRole(user: Usuario) {
  if (user.rol === 'ADMIN') window.location.href = '/src/pages/admin/adminHome/index.html';
  else window.location.href = '/src/pages/store/home/index.html';
}
