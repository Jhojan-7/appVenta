package pe.edu.unasam.salesapp.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "metodo_pagos")
@Data
@NoArgsConstructor
public class MetodoPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_metodo_pago")
    private Integer idMetodoPago;

    @Column(name = "descripcion", nullable = false, length = 60)
    private String Descripcion; // Ejemplo: "Efectivo", "Yape / Plin", "Tarjeta de Crédito"

    // Campo transitorio para contar cuántas transacciones se hicieron con este método
    @Transient
    private Long cantidadVentas = 0L;
}