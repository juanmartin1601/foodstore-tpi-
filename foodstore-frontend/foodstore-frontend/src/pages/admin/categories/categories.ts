import { requireAuth, clearSession } from '../../../utils/auth.ts';
import { getCategorias } from '../../../utils/data.ts';

const user = requireAuth(['ADMIN']);
document.getElementById('userName')!.textContent = user.nombre + ' ' + user.apellido;
document.getElementById('logoutBtn')!.addEventListener('click', () => { clearSession(); window.location.href = '/src/pages/auth/login/index.html'; });

async function init() {
  const cats = await getCategorias();
  document.getElementById('tbody')!.innerHTML = cats.map(c =>
    `<tr><td>${c.id}</td><td>${c.nombre}</td><td>${c.descripcion}</td></tr>`
  ).join('');
}
init();
