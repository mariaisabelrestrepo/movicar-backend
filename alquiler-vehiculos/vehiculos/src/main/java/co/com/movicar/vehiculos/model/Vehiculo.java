package co.com.movicar.vehiculos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "vehiculos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String marca;

    @Column(nullable = false)
    private Integer modelo;

    @Column(name = "kilometraje", nullable = false)
    private Integer kilometraje;

    @Column(nullable = false, unique = true, length = 7)
    private String placa;

    @Column(name = "valor_dia", nullable = false)
    private Double valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoVehiculo estado;

    private String descripcion;

    public enum EstadoVehiculo {
        DISPONIBLE, NO_DISPONIBLE, EN_MANTENIMIENTO
    }
}
