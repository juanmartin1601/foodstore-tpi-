import type { CartItem } from '../types/index.ts';

const CART_KEY = 'foodstore_cart';

export function getCart(): CartItem[] {
  const data = localStorage.getItem(CART_KEY);
  return data ? JSON.parse(data) : [];
}
export function saveCart(items: CartItem[]) {
  localStorage.setItem(CART_KEY, JSON.stringify(items));
}
export function addToCart(item: CartItem) {
  const cart = getCart();
  const existing = cart.find(i => i.productoId === item.productoId);
  if (existing) {
    existing.cantidad = Math.min(existing.cantidad + item.cantidad, item.stock);
  } else {
    cart.push({ ...item });
  }
  saveCart(cart);
}
export function removeFromCart(productoId: number) {
  saveCart(getCart().filter(i => i.productoId !== productoId));
}
export function updateQuantity(productoId: number, cantidad: number) {
  const cart = getCart();
  const item = cart.find(i => i.productoId === productoId);
  if (item) {
    item.cantidad = Math.max(1, Math.min(cantidad, item.stock));
    saveCart(cart);
  }
}
export function clearCart() { localStorage.removeItem(CART_KEY); }
export function getCartCount(): number {
  return getCart().reduce((sum, i) => sum + i.cantidad, 0);
}
export function getCartTotal(): number {
  return getCart().reduce((sum, i) => sum + i.precio * i.cantidad, 0);
}
