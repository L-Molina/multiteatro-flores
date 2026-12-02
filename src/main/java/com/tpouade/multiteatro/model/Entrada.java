package com.tpouade.multiteatro.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
@Table(name = "entrada")
public class Entrada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    /**
     * Codigo anterior (por ejemplo E1A2... o MTF-...) conservado solo para
     * que una entrada impresa antes de la migracion a TCK- siga validando.
     */
    @JsonIgnore
    @Column(name = "codigo_legado", length = 50)
    private String codigoLegado;

    @Column(name = "precio_pagado", nullable = false)
    private BigDecimal precioPagado;

    @Column(nullable = false, length = 20)
    private String estado;

    /** Auditoria: momento exacto en que la entrada se uso en la puerta. */
    @Column(name = "usada_en")
    private LocalDateTime usadaEn;

    @ManyToOne
    @JoinColumn(name = "compra_id")
    private Compra compra;

    @ManyToOne
    @JoinColumn(name = "funcion_id")
    private Funcion funcion;

    @ManyToOne
    @JoinColumn(name = "asiento_id")
    private Asiento asiento;
}