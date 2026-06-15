import { requireAuth, clearSession } from '../../../utils/auth.ts';
import { getPedidos } from '../../../utils/data.ts';
import { getCartCount } from '../../../utils/cart.ts';
import type { Pedido } from '../../../types/index.ts';

const user = requireAuth(['USUARIO']);
document.getElementById('userName')!.textContent = user.nombre + ' ' + user.apellido;
document.getElementById('logoutBtn')!.addEventListener('click', () => { clearSession(); window.location.href = '/src/pages/auth/login/index.html'; });
const c = getCartCount(); const cb = document.getElementById('cartCount')!; cb.textContent = c.toString(); cb.style.display = c > 0 ? 'flex' : 'none';

const estadoBadge: Record<string,string> = { PENDIENTE:'badge-warning', CONFIRMADO:'badge-info', TERMINADO:'badge-success', CANCELADO:'badge-danger' };
const estadoLabel: Record<string,string> = { PENDIENTE:'⏳ Pendiente', CONFIRMADO:'🍳 En Preparación', TERMINADO:'✅ Entregado', CANCELADO:'❌ Cancelado' };
const estadoMsg: Record<string,{bg:string,text:string}> = {
  PENDIENTE:{bg:'#fef3c7',text:'⏳ Tu pedido está siendo procesado. Te notificaremos cuando sea confirmado.'},
  CONFIRMADO:{bg:'#dbeafe',text:'🍳 Tu pedido está en preparación.'},
  TERMINADO:{bg:'#d1fae5',text:'✅ Tu pedido fue entregado. ¡Gracias por tu compra!'},
  CANCELADO:{bg:'#fee2e2',text:'❌ Este pedido fue cancelado.'}
};

let allPedidos: Pedido[] = [];

async function init() {
  const pedidos = await getPedidos();
  allPedidos = pedidos.filter(p => p.usuarioId === user.id);
  render();
  document.getElementById('filterEstado')!.addEventListener('change', render);
}

function render() {
  const filter = (document.getElementById('filterEstado') as HTMLSelectElement).value;
  const list = filter ? allPedidos.filter(p => p.estado === filter) : allPedidos;
  const el = document.getElementById('ordersList')!;
  if (!list.length) { el.innerHTML = '<p style="text-align:center;padding:2rem;color:var(--text-light)">No tenés pedidos.</p>'; return; }
  el.innerHTML = list.map(p => `
    <div class="order-card" data-id="${p.id}">
      <div class="order-top"><div><h3>Pedido #${p.id}</h3><p class="order-date">📅 ${new Date(p.fecha+'T00:00').toLocaleDateString('es-AR',{day:'numeric',month:'long',year:'numeric'})}</p></div>
        <span class="badge ${estadoBadge[p.estado]}">${estadoLabel[p.estado]}</span></div>
      <div class="order-items-preview">${p.items.slice(0,3).map(i=>`<span>• ${i.nombre} (x${i.cantidad})</span>`).join('')}${p.items.length > 3 ? `<span>...</span>` : ''}</div>
      <div class="order-bottom"><span class="order-count">📦 ${p.items.length} producto(s)</span><span class="order-total">$${p.total.toLocaleString('es-AR')}</span></div>
    </div>`).join('');
  el.querySelectorAll('.order-card').forEach(card => card.addEventListener('click', () => showModal(parseInt(card.getAttribute('data-id')!))));
}

function showModal(id: number) {
  const p = allPedidos.find(o => o.id === id); if (!p) return;
  const msg = estadoMsg[p.estado];
  document.getElementById('modalContainer')!.innerHTML = `
    <div class="modal-overlay" id="overlay">
      <div class="modal"><button class="close-btn" id="closeModal">×</button>
        <div style="text-align:center"><span class="badge ${estadoBadge[p.estado]}">${estadoLabel[p.estado]}</span>
          <p style="margin-top:.5rem;color:var(--text-light)">📅 ${new Date(p.fecha+'T00:00').toLocaleDateString('es-AR',{day:'numeric',month:'long',year:'numeric'})}</p></div>
        <div class="delivery-info"><h4>📍 Información de Entrega</h4><p>Teléfono: ${user.celular || '-'}</p><p>Método de pago: 💳 ${p.formaPago}</p></div>
        <h4>📦 Productos</h4>
        ${p.items.map(i => `<div class="product-row"><div><strong>${i.nombre}</strong><br><small>Cantidad: ${i.cantidad} × $${i.precioUnitario.toLocaleString('es-AR')}</small></div><span style="font-weight:700">$${i.subtotal.toLocaleString('es-AR')}</span></div>`).join('')}
        <div class="product-row" style="border:none;font-weight:700;color:var(--primary)"><span>Total:</span><span>$${p.total.toLocaleString('es-AR')}</span></div>
        <div class="status-msg" style="background:${msg.bg}">${msg.text}</div>
      </div></div>`;
  document.getElementById('closeModal')!.addEventListener('click', () => document.getElementById('modalContainer')!.innerHTML = '');
  document.getElementById('overlay')!.addEventListener('click', e => { if (e.target === e.currentTarget) document.getElementById('modalContainer')!.innerHTML = ''; });
}
init();
