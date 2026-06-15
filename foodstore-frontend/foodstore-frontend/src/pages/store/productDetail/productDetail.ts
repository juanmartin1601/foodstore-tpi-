import { requireAuth, clearSession } from '../../../utils/auth.ts';
import { getProductos, getCategorias } from '../../../utils/data.ts';
import { addToCart, getCartCount } from '../../../utils/cart.ts';

const user = requireAuth(['USUARIO']);
document.getElementById('userName')!.textContent = user.nombre + ' ' + user.apellido;
document.getElementById('logoutBtn')!.addEventListener('click', () => { clearSession(); window.location.href = '/src/pages/auth/login/index.html'; });

const params = new URLSearchParams(window.location.search);
const prodId = parseInt(params.get('id') || '0');

async function init() {
  const [productos, categorias] = await Promise.all([getProductos(), getCategorias()]);
  const prod = productos.find(p => p.id === prodId);
  const content = document.getElementById('content')!;
  if (!prod) { content.innerHTML = '<p style="text-align:center;padding:3rem">Producto no encontrado.</p>'; return; }
  const cat = categorias.find(c => c.id === prod.categoriaId);
  let qty = 1;

  content.innerHTML = `<div class="detail-wrap">
    <div class="detail-img"><img src="${prod.imagen}" alt="${prod.nombre}" onerror="this.src='https://placehold.co/500x400/eee/999?text=Sin+imagen'"></div>
    <div class="detail-info">
      <span class="cat-label">${cat?.nombre || ''}</span>
      <h1>${prod.nombre}</h1>
      <p class="price">$${prod.precio.toLocaleString('es-AR')}</p>
      <span class="badge stock-badge ${prod.disponible && prod.stock > 0 ? 'badge-success' : 'badge-danger'}">
        ${prod.disponible && prod.stock > 0 ? `Disponible (Stock: ${prod.stock})` : 'No disponible'}
      </span>
      <p class="description">${prod.descripcion}</p>
      ${prod.disponible && prod.stock > 0 ? `
        <p style="font-weight:600;font-size:.9rem">Cantidad:</p>
        <div class="qty-control">
          <button id="qtyMinus">−</button>
          <input id="qtyInput" type="number" value="1" min="1" max="${prod.stock}" readonly>
          <button id="qtyPlus">+</button>
        </div>
        <div class="detail-actions">
          <button id="addCartBtn" class="btn btn-primary" style="flex:1">🛒 Agregar al Carrito</button>
          <a href="/src/pages/store/home/index.html" class="btn btn-outline">← Volver</a>
        </div>
        <p id="confirmMsg" style="color:var(--success);margin-top:.75rem;display:none;font-weight:600">✓ Producto agregado al carrito</p>
      ` : `<div class="detail-actions" style="margin-top:1rem"><a href="/src/pages/store/home/index.html" class="btn btn-outline">← Volver</a></div>`}
    </div>
  </div>`;

  if (prod.disponible && prod.stock > 0) {
    document.getElementById('qtyMinus')!.addEventListener('click', () => { if (qty > 1) { qty--; (document.getElementById('qtyInput') as HTMLInputElement).value = qty.toString(); }});
    document.getElementById('qtyPlus')!.addEventListener('click', () => { if (qty < prod.stock) { qty++; (document.getElementById('qtyInput') as HTMLInputElement).value = qty.toString(); }});
    document.getElementById('addCartBtn')!.addEventListener('click', () => {
      addToCart({ productoId: prod.id, nombre: prod.nombre, precio: prod.precio, imagen: prod.imagen, cantidad: qty, stock: prod.stock });
      document.getElementById('confirmMsg')!.style.display = 'block';
      updateBadge();
      setTimeout(() => { document.getElementById('confirmMsg')!.style.display = 'none'; }, 2000);
    });
  }
  updateBadge();
}

function updateBadge() {
  const c = getCartCount(); const el = document.getElementById('cartCount')!;
  el.textContent = c.toString(); el.style.display = c > 0 ? 'flex' : 'none';
}
init();
