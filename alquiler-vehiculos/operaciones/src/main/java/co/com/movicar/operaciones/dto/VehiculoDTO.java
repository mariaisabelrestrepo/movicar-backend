package co.com.movicar.operaciones.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiculoDTO {

    private Long id;
    private String marca;
    private Integer modelo;
    private Integer kilometraje;
    private String placa;
    private Double valor;
    private String estado;
    private String descripcion;
}
