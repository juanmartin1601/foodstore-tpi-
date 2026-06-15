export interface Usuario {
  id: number; nombre: string; apellido: string; mail: string;
  celular: string; contrasena: string; rol: 'ADMIN' | 'USUARIO';
}
export interface Categoria {
  id: number; nombre: string; descripcion: string;
}
export interface Producto {
  id: number; nombre: string; descripcion: string; precio: number;
  stock: number; imagen: string; disponible: boolean; categoriaId: number;
}
export interface PedidoItem {
  productoId: number; nombre: string; cantidad: number;
  precioUnitario: number; subtotal: number;
}
export interface Pedido {
  id: number; usuarioId: number; fecha: string; estado: string;
  formaPago: string; total: number; items: PedidoItem[];
}
export interface CartItem {
  productoId: number; nombre: string; precio: number;
  imagen: string; cantidad: number; stock: number;
}
