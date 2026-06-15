package com.tp.jpa.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity @Table(name = "producto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
public class Producto extends Base {
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "precio")
    private Double precio;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @Column(name = "stock")
    private int stock;

    @Column(name = "imagen", length = 255)
    private String imagen;

    @Column(name = "disponible")
    @Builder.Default
    private Boolean disponible = true;
}
