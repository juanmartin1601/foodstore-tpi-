import { getUsuarios } from '../../../utils/data.ts';
import { saveSession, redirectByRole, getSession } from '../../../utils/auth.ts';

const session = getSession();
if (session) redirectByRole(session);

document.getElementById('loginBtn')!.addEventListener('click', async () => {
  const email = (document.getElementById('email') as HTMLInputElement).value.trim();
  const pass = (document.getElementById('pass') as HTMLInputElement).value.trim();
  const errEl = document.getElementById('error')!;
  errEl.style.display = 'none';
  if (!email || !pass) { errEl.textContent = 'Completa todos los campos.'; errEl.style.display = 'block'; return; }
  const usuarios = await getUsuarios();
  const user = usuarios.find(u => u.mail === email && u.contrasena === pass);
  if (!user) { errEl.textContent = 'Credenciales incorrectas.'; errEl.style.display = 'block'; return; }
  saveSession(user);
  redirectByRole(user);
});

document.getElementById('pass')!.addEventListener('keydown', e => { if (e.key === 'Enter') document.getElementById('loginBtn')!.click(); });
