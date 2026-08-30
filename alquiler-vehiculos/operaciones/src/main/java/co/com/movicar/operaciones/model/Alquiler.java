package co.com.movicar.operaciones.model;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alquiler {

    private Long id;
    private Long vehiculoId;
    private String nombreCliente;
    private String documento;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Double costoTotal;
    private EstadoAlquiler estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public enum EstadoAlquiler {
        PENDIENTE, CONFIRMADO, CANCELADO, FINALIZADO
    }
}
