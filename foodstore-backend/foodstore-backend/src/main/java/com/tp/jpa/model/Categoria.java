package com.tp.jpa.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.HashSet;
import java.util.Set;

@Entity @Table(name = "categoria")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true, exclude = "productos")
public class Categoria extends Base {
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    @Builder.Default
    private Set<Producto> productos = new HashSet<>();

    public void addProducto(Producto producto) {
        this.productos.add(producto);
    }
}
