import { requireAuth, clearSession } from '../../../utils/auth.ts';
import { getPedidos, getUsuarios } from '../../../utils/data.ts';
import type { Pedido, Usuario } from '../../../types/index.ts';

const user = requireAuth(['ADMIN']);
document.getElementById('userName')!.textContent = user.nombre + ' ' + user.apellido;
document.getElementById('logoutBtn')!.addEventListener('click', () => { clearSession(); window.location.href = '/src/pages/auth/login/index.html'; });

const estadoBadge: Record<string,string> = { PENDIENTE:'badge-warning', CONFIRMADO:'badge-info', TERMINADO:'badge-success', CANCELADO:'badge-danger' };
const estadoLabel: Record<string,string> = { PENDIENTE:'PENDIENTE', CONFIRMADO:'EN PREPARACIÓN', TERMINADO:'ENTREGADO', CANCELADO:'CANCELADO' };

let allPedidos: Pedido[] = [];
let usuarios: Usuario[] = [];

async function init() {
  [allPedidos, usuarios] = await Promise.all([getPedidos(), getUsuarios()]);
  allPedidos.sort((a, b) => new Date(b.fecha).getTime() - new Date(a.fecha).getTime());
  render();
  document.getElementById('filterEstado')!.addEventListener('change', render);
}

function render() {
  const filter = (document.getElementById('filterEstado') as HTMLSelectElement).value;
  const list = filter ? allPedidos.filter(p => p.estado === filter) : allPedidos;
  const el = document.getElementById('ordersList')!;
  if (!list.length) { el.innerHTML = '<p style="text-align:center;padding:2rem;color:var(--text-light)">No hay pedidos.</p>'; return; }
  el.innerHTML = list.map(p => {
    const u = usuarios.find(x => x.id === p.usuarioId);
    return `<div class="order-card">
      <div class="order-top"><div><h3>Pedido #${p.id}</h3><p class="order-date">Cliente: ${u ? u.nombre + ' ' + u.apellido : '?'}<br>📅 ${new Date(p.fecha+'T00:00').toLocaleDateString('es-AR',{day:'numeric',month:'long',year:'numeric'})}</p></div>
        <span class="badge ${estadoBadge[p.estado]}">${estadoLabel[p.estado]}</span></div>
      <div class="order-bottom"><span class="order-count">📦 ${p.items.length} producto(s)</span><span class="order-total">$${p.total.toLocaleString('es-AR')}</span></div>
    </div>`;
  }).join('');
}
init();
