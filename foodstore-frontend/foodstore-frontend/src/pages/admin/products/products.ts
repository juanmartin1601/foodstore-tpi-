import { requireAuth, clearSession } from '../../../utils/auth.ts';
import { getProductos, getCategorias } from '../../../utils/data.ts';

const user = requireAuth(['ADMIN']);
document.getElementById('userName')!.textContent = user.nombre + ' ' + user.apellido;
document.getElementById('logoutBtn')!.addEventListener('click', () => { clearSession(); window.location.href = '/src/pages/auth/login/index.html'; });

async function init() {
  const [prods, cats] = await Promise.all([getProductos(), getCategorias()]);
  document.getElementById('tbody')!.innerHTML = prods.map(p => {
    const cat = cats.find(c => c.id === p.categoriaId);
    return `<tr>
      <td>${p.id}</td>
      <td><img class="thumb" src="${p.imagen}" alt="${p.nombre}" onerror="this.src='https://placehold.co/48/eee/999?text=img'"></td>
      <td>${p.nombre}</td>
      <td style="max-width:250px">${p.descripcion}</td>
      <td>$${p.precio.toLocaleString('es-AR')}</td>
      <td>${cat?.nombre || '-'}</td>
      <td>${p.stock}</td>
      <td><span class="badge ${p.disponible ? 'badge-success' : 'badge-danger'}">${p.disponible ? 'Disponible' : 'No disponible'}</span></td>
    </tr>`;
  }).join('');
}
init();
