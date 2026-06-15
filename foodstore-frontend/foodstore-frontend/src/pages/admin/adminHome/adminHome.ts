import { requireAuth, clearSession } from '../../../utils/auth.ts';
import { getCategorias, getProductos, getPedidos } from '../../../utils/data.ts';

const user = requireAuth(['ADMIN']);
document.getElementById('userName')!.textContent = user.nombre + ' ' + user.apellido;
document.getElementById('logoutBtn')!.addEventListener('click', () => { clearSession(); window.location.href = '/src/pages/auth/login/index.html'; });

async function init() {
  const [cats, prods, peds] = await Promise.all([getCategorias(), getProductos(), getPedidos()]);
  const disponibles = prods.filter(p => p.disponible).length;
  const pendientes = peds.filter(p => p.estado === 'PENDIENTE').length;
  const enPrep = peds.filter(p => p.estado === 'CONFIRMADO').length;
  const completados = peds.filter(p => p.estado === 'TERMINADO').length;
  const ingresos = peds.filter(p => p.estado === 'TERMINADO').reduce((s, p) => s + p.total, 0);

  document.getElementById('stats')!.innerHTML = `
    <div class="stat-card cat"><h4>📁 Categorías</h4><div class="number">${cats.length}</div><a href="/src/pages/admin/categories/index.html" class="btn">Gestionar</a></div>
    <div class="stat-card prod"><h4>🍔 Productos</h4><div class="number">${prods.length}</div><a href="/src/pages/admin/products/index.html" class="btn">Gestionar</a></div>
    <div class="stat-card ped"><h4>📋 Pedidos</h4><div class="number">${peds.length}</div><a href="/src/pages/admin/orders/index.html" class="btn">Gestionar</a></div>
    <div class="stat-card disp"><h4>✅ Disponibles</h4><div class="number">${disponibles}</div><small style="opacity:.8">Productos activos</small></div>`;

  document.getElementById('summary')!.innerHTML = `<h3>📊 Resumen Rápido</h3><div class="quick-row">
    <div class="quick-item"><div class="label">🔥 Ingresos Totales</div><div class="value green">$${ingresos.toLocaleString('es-AR')}</div></div>
    <div class="quick-item"><div class="label">📋 Pedidos Pendientes</div><div class="value orange">${pendientes}</div></div>
    <div class="quick-item"><div class="label">🍳 En Preparación</div><div class="value blue">${enPrep}</div></div>
    <div class="quick-item"><div class="label">✅ Completados</div><div class="value green">${completados}</div></div></div>`;
}
init();
