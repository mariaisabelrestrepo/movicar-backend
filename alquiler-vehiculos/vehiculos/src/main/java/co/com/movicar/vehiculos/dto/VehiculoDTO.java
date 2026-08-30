package co.com.movicar.vehiculos.dto;

import co.com.movicar.vehiculos.model.Vehiculo;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiculoDTO {

    private Long id;

    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 50)
    private String marca;

    @NotNull(message = "El modelo es obligatorio")
    @Min(1990)
    @Max(2027)
    private Integer modelo;

    @Min(0)
    @Max(150000)
    private Integer kilometraje = 0;

    @NotBlank(message = "La placa es obligatoria")
    @Size(max = 7)
    private String placa;

    @NotNull(message = "El valor de alquiler es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false)
    private Double valor;

    private Vehiculo.EstadoVehiculo estado;

    @Size(max = 255)
    private String descripcion;
}
