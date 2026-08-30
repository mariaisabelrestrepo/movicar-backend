package co.com.movicar.operaciones.dto;

import co.com.movicar.operaciones.model.Alquiler;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlquilerDTO {

    private Long id;

    @NotNull(message = "Identificador del vehiculo obligatorio")
    private Long vehiculoId;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(max = 100)
    private String nombreCliente;

    @NotBlank(message = "El documento del cliente es obligatorio")
    @Size(max = 20)
    private String documento;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @FutureOrPresent(message = "La fecha de inicio no puede ser menor a la fecha actual")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria")
    @Future(message = "La fecha de fin no puede ser menor a la fecha de inicio")
    private LocalDate fechaFin;

    private Double costoTotal;
    private Alquiler.EstadoAlquiler estado;
    private VehiculoDTO vehiculo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
