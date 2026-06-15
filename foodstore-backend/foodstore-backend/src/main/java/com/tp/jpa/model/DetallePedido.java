package com.tp.jpa.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity @Table(name = "detalle_pedido")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true, exclude = "producto")
public class DetallePedido extends Base {
    @Column(name = "cantidad")
    private int cantidad;

    @Column(name = "subtotal")
    private Double subtotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;
}
