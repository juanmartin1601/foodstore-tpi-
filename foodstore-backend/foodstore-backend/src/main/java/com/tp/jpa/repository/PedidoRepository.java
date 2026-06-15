package com.tp.jpa.repository;

import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.enums.Estado;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class PedidoRepository extends BaseRepository<Pedido> {
    public PedidoRepository() {
        super(Pedido.class);
    }

    /**
     * Consulta JPQL: retorna todos los pedidos activos de un usuario dado su ID.
     * Navega desde Usuario a traves de u.pedidos con JOIN,
     * filtra por u.id = :uid y p.eliminado = false para excluir pedidos dados de baja logica.
     */
    public List<Pedido> buscarPorUsuario(Long idUsuario) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT p FROM Usuario u JOIN u.pedidos p "
                    + "WHERE u.id = :uid AND p.eliminado = false";
            return em.createQuery(jpql, Pedido.class)
                    .setParameter("uid", idUsuario)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Consulta JPQL: retorna todos los pedidos activos con un estado especifico.
     * Filtra por p.estado = :estado y p.eliminado = false.
     * Util para filtrar PENDIENTE, CONFIRMADO, TERMINADO o CANCELADO.
     */
    public List<Pedido> buscarPorEstado(Estado estado) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT p FROM Pedido p WHERE p.estado = :estado AND p.eliminado = false";
            return em.createQuery(jpql, Pedido.class)
                    .setParameter("estado", estado)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
