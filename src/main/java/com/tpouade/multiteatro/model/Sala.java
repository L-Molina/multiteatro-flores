package com.tpouade.multiteatro.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "sala")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false)
    private Integer capacidad;

    /**
     * Geometria y layout de la sala como dato persistido. Antes el frontend
     * derivaba filas/columnas/VIP de las butacas y tomaba el layout del
     * catalogo local; ahora la sala puede administrarse sin depender de eso.
     */
    @Column(length = 100)
    private String layout;

    @Column(nullable = false)
    private Integer filas;

    @Column(nullable = false)
    private Integer columnas;

    @Column(name = "vip_filas", nullable = false)
    private Integer vipFilas;

    @ManyToOne
    @JoinColumn(name = "teatro_id")
    private Teatro teatro;
}