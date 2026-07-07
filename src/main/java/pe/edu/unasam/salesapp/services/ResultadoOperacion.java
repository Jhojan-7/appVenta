package pe.edu.unasam.salesapp.services;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResultadoOperacion {
    private boolean exito;
    private String mensaje;
    private String tipo; // "success" | "error"
}