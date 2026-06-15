import { requireAuth, clearSession } from '../../../utils/auth.ts';
import { getCart, saveCart, removeFromCart, clearCart, getCartCount, getCartTotal } from '../../../utils/cart.ts';

const user = requireAuth(['USUARIO']);
document.getElementById('userName')!.textContent = user.nombre + ' ' + user.apellido;
document.getElementById('logoutBtn')!.addEventListener('click', () => { clearSession(); window.location.href = '/src/pages/auth/login/index.html'; });

function render() {
  const cart = getCart();
  const wrap = document.getElementById('cartContent')!;
  updateBadge();
  if (!cart.length) {
    wrap.innerHTML = `<div class="cart-empty"><p>Tu carrito está vacío</p><a href="/src/pages/store/home/index.html" class="btn btn-primary">Ir a la tienda</a></div>`;
    return;
  }
  const subtotal = getCartTotal();
  const envio = 500;
  wrap.innerHTML = `
    <div class="cart-items">${cart.map(item => `
      <div class="cart-item">
        <img src="${item.imagen}" alt="${item.nombre}" onerror="this.src='https://placehold.co/80x60/eee/999?text=img'">
        <div class="item-info"><h3>${item.nombre}</h3><span class="unit-price">$${item.precio.toLocaleString('es-AR')} c/u</span></div>
        <div class="qty-control">
          <button class="qty-btn" data-id="${item.productoId}" data-action="minus">−</button>
          <span style="min-width:30px;text-align:center">${item.cantidad}</span>
          <button class="qty-btn" data-id="${item.productoId}" data-action="plus">+</button>
        </div>
        <span class="item-total">$${(item.precio * item.cantidad).toLocaleString('es-AR')}</span>
        <button class="btn btn-danger btn-sm remove-btn" data-id="${item.productoId}">🗑</button>
      </div>`).join('')}
    </div>
    <div class="cart-summary">
      <h2>Resumen del Pedido</h2>
      <div class="summary-row"><span>Subtotal</span><span>$${subtotal.toLocaleString('es-AR')}</span></div>
      <div class="summary-row"><span>Envío</span><span>$${envio.toLocaleString('es-AR')}</span></div>
      <div class="summary-row total"><span>Total:</span><span>$${(subtotal + envio).toLocaleString('es-AR')}</span></div>
      <p style="font-size:.8rem;color:var(--text-light);margin:1rem 0">Los pedidos se realizan directamente en el local</p>
      <button id="clearCartBtn" class="btn btn-danger" style="width:100%">Vaciar Carrito</button>
    </div>`;

  wrap.querySelectorAll('.qty-btn').forEach(btn => btn.addEventListener('click', () => {
    const id = parseInt((btn as HTMLElement).dataset.id!);
    const action = (btn as HTMLElement).dataset.action;
    const c = getCart(); const item = c.find(i => i.productoId === id);
    if (!item) return;
    if (action === 'plus' && item.cantidad < item.stock) item.cantidad++;
    else if (action === 'minus' && item.cantidad > 1) item.cantidad--;
    saveCart(c); render();
  }));
  wrap.querySelectorAll('.remove-btn').forEach(btn => btn.addEventListener('click', () => {
    removeFromCart(parseInt((btn as HTMLElement).dataset.id!)); render();
  }));
  document.getElementById('clearCartBtn')!.addEventListener('click', () => { clearCart(); render(); });
}

function updateBadge() {
  const c = getCartCount(); const el = document.getElementById('cartCount')!;
  el.textContent = c.toString(); el.style.display = c > 0 ? 'flex' : 'none';
}
render();
