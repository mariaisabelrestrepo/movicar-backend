package co.com.movicar.operaciones.service;

import co.com.movicar.operaciones.client.VehiculoClient;
import co.com.movicar.operaciones.dto.AlquilerDTO;
import co.com.movicar.operaciones.dto.VehiculoDTO;
import co.com.movicar.operaciones.exception.ResourceNotFoundException;
import co.com.movicar.operaciones.exception.VehiculoNoDisponibleException;
import co.com.movicar.operaciones.model.Alquiler;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlquilerService {

    private final VehiculoClient vehiculoClient;

    private final Map<Long, Alquiler> almacenamiento = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public AlquilerDTO registrar(AlquilerDTO alquilerdto) {
        if (!alquilerdto.getFechaFin().isAfter(alquilerdto.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin debe ser posterior a la fecha de inicio");
        }
        VehiculoDTO vehiculo = obtenerVehiculo(alquilerdto.getVehiculoId());

        if (!"DISPONIBLE".equals(vehiculo.getEstado())) {
            throw new VehiculoNoDisponibleException(
                "El vehículo " + vehiculo.getMarca() + " " + vehiculo.getModelo()
                + " con id: " + vehiculo.getId() + " tiene el estado : " + vehiculo.getEstado());
        }

        long dias = ChronoUnit.DAYS.between(alquilerdto.getFechaInicio(), alquilerdto.getFechaFin());
        double costoTotal = dias * vehiculo.getValor();

        Alquiler alquiler = Alquiler.builder()
                .id(idSequence.getAndIncrement())
                .vehiculoId(alquilerdto.getVehiculoId())
                .nombreCliente(alquilerdto.getNombreCliente())
                .documento(alquilerdto.getDocumento())
                .fechaInicio(alquilerdto.getFechaInicio())
                .fechaFin(alquilerdto.getFechaFin())
                .costoTotal(costoTotal)
                .estado(Alquiler.EstadoAlquiler.PENDIENTE)
                .fechaCreacion(LocalDateTime.now())
                .fechaActualizacion(LocalDateTime.now())
                .build();

        almacenamiento.put(alquiler.getId(), alquiler);
        return toDTO(alquiler, vehiculo);
    }


    public AlquilerDTO confirmar(Long id) {
        Alquiler alquiler = getAlquilerOrThrow(id);

        if (alquiler.getEstado() != Alquiler.EstadoAlquiler.PENDIENTE) {
            throw new IllegalStateException("Solo se pueden confirmar el alquiler con estado: " + alquiler.getEstado());
        }

        VehiculoDTO vehiculo = vehiculoClient.actualizarEstado(alquiler.getVehiculoId(), "NO_DISPONIBLE");

        alquiler.setEstado(Alquiler.EstadoAlquiler.CONFIRMADO);
        alquiler.setFechaActualizacion(LocalDateTime.now());
        almacenamiento.put(alquiler.getId(), alquiler);

        return toDTO(alquiler, vehiculo);
    }

    public AlquilerDTO cancelar(Long id) {
        Alquiler alquiler = getAlquilerOrThrow(id);

        if (alquiler.getEstado() == Alquiler.EstadoAlquiler.CANCELADO) {
            throw new IllegalStateException("El alquiler ya se encuentra cancelado");
        }
        if (alquiler.getEstado() == Alquiler.EstadoAlquiler.FINALIZADO) {
            throw new IllegalStateException("No es posible cancelar un alquiler con estado completado");
        }

        VehiculoDTO vehiculo = obtenerVehiculo(alquiler.getVehiculoId());
        if (alquiler.getEstado() == Alquiler.EstadoAlquiler.CONFIRMADO) {
            vehiculo = vehiculoClient.actualizarEstado(alquiler.getVehiculoId(), "DISPONIBLE");
        }

        alquiler.setEstado(Alquiler.EstadoAlquiler.CANCELADO);
        alquiler.setFechaActualizacion(LocalDateTime.now());
        almacenamiento.put(alquiler.getId(), alquiler);

        return toDTO(alquiler, vehiculo);
    }


    public List<AlquilerDTO> findAll() {
        return almacenamiento.values().stream()
                .map(cliente -> {
                    VehiculoDTO vehiculo = obtenerVehiculo(cliente.getVehiculoId());
                    return toDTO(cliente, vehiculo);
                })
                .collect(Collectors.toList());
    }

    public AlquilerDTO findById(Long id) {
        Alquiler alquiler = getAlquilerOrThrow(id);
        VehiculoDTO vehiculo = obtenerVehiculo(alquiler.getVehiculoId());
        return toDTO(alquiler, vehiculo);
    }

    public List<AlquilerDTO> findByCliente(String documento) {
        return almacenamiento.values().stream()
                .filter(cliente -> cliente.getDocumento().equals(documento))
                .map(cliente -> {
                    VehiculoDTO vehiculo = obtenerVehiculo(cliente.getVehiculoId());
                    return toDTO(cliente, vehiculo);
                })
                .collect(Collectors.toList());
    }

    private Alquiler getAlquilerOrThrow(Long id) {
        return Optional.ofNullable(almacenamiento.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Alquiler", id));
    }

    private VehiculoDTO obtenerVehiculo(Long vehiculoId) {
        try {
            return vehiculoClient.getVehiculoById(vehiculoId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Vehículo con id " + vehiculoId + " no encontrado");
        } catch (Exception e) {
            throw new RuntimeException("Error al comunicarse con el microservicio de vehículos: " + e.getMessage());
        }
    }

    private AlquilerDTO toDTO(Alquiler alquiler, VehiculoDTO vehiculo) {
        return AlquilerDTO.builder()
                .id(alquiler.getId())
                .vehiculoId(alquiler.getVehiculoId())
                .nombreCliente(alquiler.getNombreCliente())
                .documento(alquiler.getDocumento())
                .fechaInicio(alquiler.getFechaInicio())
                .fechaFin(alquiler.getFechaFin())
                .costoTotal(alquiler.getCostoTotal())
                .estado(alquiler.getEstado())
                .vehiculo(vehiculo)
                .fechaCreacion(alquiler.getFechaCreacion())
                .fechaActualizacion(alquiler.getFechaActualizacion())
                .build();
    }
}
