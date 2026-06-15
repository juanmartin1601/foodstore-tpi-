import type { Usuario, Categoria, Producto, Pedido } from '../types/index.ts';

const BASE = '/data';

async function fetchJson<T>(path: string): Promise<T> {
  const res = await fetch(`${BASE}/${path}`);
  return res.json();
}
export const getUsuarios = () => fetchJson<Usuario[]>('usuarios.json');
export const getCategorias = () => fetchJson<Categoria[]>('categorias.json');
export const getProductos = () => fetchJson<Producto[]>('productos.json');
export const getPedidos = () => fetchJson<Pedido[]>('pedidos.json');
