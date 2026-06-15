import { requireAuth, clearSession } from '../../../utils/auth.ts';
import { getCategorias, getProductos } from '../../../utils/data.ts';
import { getCartCount } from '../../../utils/cart.ts';
import type { Producto, Categoria } from '../../../types/index.ts';

const user = requireAuth(['USUARIO']);
document.getElementById('userName')!.textContent = user.nombre + ' ' + user.apellido;
document.getElementById('logoutBtn')!.addEventListener('click', () => { clearSession(); window.location.href = '/src/pages/auth/login/index.html'; });

let allProducts: Producto[] = [];
let categories: Categoria[] = [];
let selectedCat = 0;

async function init() {
  categories = await getCategorias();
  allProducts = await getProductos();
  renderSidebar();
  renderFilterSelect();
  renderProducts();
  updateCartBadge();
}

function renderSidebar() {
  const ul = document.getElementById('catList')!;
  ul.innerHTML = `<li class="active" data-id="0">→ Todos los productos</li>` +
    categories.map(c => `<li data-id="${c.id}">→ ${c.nombre}</li>`).join('');
  ul.querySelectorAll('li').forEach(li => li.addEventListener('click', () => {
    selectedCat = parseInt(li.dataset.id || '0');
    ul.querySelectorAll('li').forEach(l => l.classList.remove('active'));
    li.classList.add('active');
    document.getElementById('sectionTitle')!.textContent = selectedCat ? categories.find(c=>c.id===selectedCat)!.nombre : 'Todos los Productos';
    (document.getElementById('filterCat') as HTMLSelectElement).value = selectedCat.toString() || '';
    renderProducts();
  }));
}

function renderFilterSelect() {
  const sel = document.getElementById('filterCat') as HTMLSelectElement;
  categories.forEach(c => { const o = document.createElement('option'); o.value = c.id.toString(); o.textContent = c.nombre; sel.appendChild(o); });
  sel.addEventListener('change', () => {
    selectedCat = sel.value ? parseInt(sel.value) : 0;
    document.getElementById('sectionTitle')!.textContent = selectedCat ? categories.find(c=>c.id===selectedCat)!.nombre : 'Todos los Productos';
    renderProducts();
  });
}

function getFiltered(): Producto[] {
  const q = (document.getElementById('search') as HTMLInputElement).value.toLowerCase();
  const sort = (document.getElementById('sortBy') as HTMLSelectElement).value;
  let list = allProducts.filter(p => {
    if (selectedCat && p.categoriaId !== selectedCat) return false;
    if (q && !p.nombre.toLowerCase().includes(q) && !p.descripcion.toLowerCase().includes(q)) return false;
    return true;
  });
  if (sort === 'az') list.sort((a,b) => a.nombre.localeCompare(b.nombre));
  else if (sort === 'za') list.sort((a,b) => b.nombre.localeCompare(a.nombre));
  else if (sort === 'priceAsc') list.sort((a,b) => a.precio - b.precio);
  else if (sort === 'priceDesc') list.sort((a,b) => b.precio - a.precio);
  return list;
}

function renderProducts() {
  const list = getFiltered();
  document.getElementById('prodCount')!.textContent = `${list.length} productos`;
  const grid = document.getElementById('productGrid')!;
  if (!list.length) { grid.innerHTML = '<p style="color:var(--text-light);grid-column:1/-1;text-align:center;padding:2rem">No se encontraron productos.</p>'; return; }
  grid.innerHTML = list.map(p => {
    const cat = categories.find(c => c.id === p.categoriaId);
    return `<div class="product-card" data-id="${p.id}">
      <img src="${p.imagen}" alt="${p.nombre}" onerror="this.src='https://placehold.co/400x200/eee/999?text=Sin+imagen'">
      <div class="info">
        <span class="cat-label">${cat?.nombre || ''}</span>
        <h3>${p.nombre}</h3>
        <p class="desc">${p.descripcion}</p>
        <div class="bottom">
          <span class="price">$${p.precio.toLocaleString('es-AR')}</span>
          <span class="badge ${p.disponible ? 'badge-success' : 'badge-danger'}">${p.disponible ? 'Disponible' : 'No disponible'}</span>
        </div>
      </div>
    </div>`;
  }).join('');
  grid.querySelectorAll('.product-card').forEach(card => card.addEventListener('click', () => {
    window.location.href = `/src/pages/store/productDetail/index.html?id=${card.getAttribute('data-id')}`;
  }));
}

function updateCartBadge() {
  const c = getCartCount();
  const el = document.getElementById('cartCount')!;
  el.textContent = c.toString();
  el.style.display = c > 0 ? 'flex' : 'none';
}

document.getElementById('search')!.addEventListener('input', renderProducts);
document.getElementById('sortBy')!.addEventListener('change', renderProducts);

init();
