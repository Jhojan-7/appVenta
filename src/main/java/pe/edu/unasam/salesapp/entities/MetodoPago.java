package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "metodo_pagos")
@Data
public class MetodoPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_metodo_pago")
    private Integer idMetodoPago;

    @Column(name = "descripcion", length = 60, nullable = false)
    private String descripcion;

    // Campo transitorio para contar cuántas transacciones se hicieron con este método
    @Transient
    private Long cantidadVentas = 0L;
}