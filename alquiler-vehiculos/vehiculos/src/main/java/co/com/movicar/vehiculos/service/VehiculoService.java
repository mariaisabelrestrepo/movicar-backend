package co.com.movicar.vehiculos.service;

import co.com.movicar.vehiculos.dto.VehiculoDTO;
import co.com.movicar.vehiculos.exception.ResourceNotFoundException;
import co.com.movicar.vehiculos.model.Vehiculo;
import co.com.movicar.vehiculos.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;

    @Transactional(readOnly = true)
    public List<VehiculoDTO> findAll() {
        return vehiculoRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VehiculoDTO findById(Long id) {
        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehiculo", id));
        return toDTO(vehiculo);
    }

    public VehiculoDTO create(VehiculoDTO dto) {
        if (vehiculoRepository.existsByPlaca(dto.getPlaca())) {
            throw new IllegalArgumentException("Ya existe un vehículo con la placa: " + dto.getPlaca());
        }
        if (dto.getEstado() == null) {
            dto.setEstado(Vehiculo.EstadoVehiculo.DISPONIBLE);
        }
        Vehiculo vehiculo = toEntity(dto);
        return toDTO(vehiculoRepository.save(vehiculo));
    }

    public VehiculoDTO update(Long id, VehiculoDTO vehiculoDto) {
        Vehiculo car = vehiculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehiculo", id));
        if (!car.getPlaca().equals(vehiculoDto.getPlaca())
                && vehiculoRepository.existsByPlaca(vehiculoDto.getPlaca())) {
            throw new IllegalArgumentException("Ya existe un vehículo con la matrícula: " + vehiculoDto.getPlaca());
        }

        car.setMarca(vehiculoDto.getMarca());
        car.setModelo(vehiculoDto.getModelo());
        car.setKilometraje(vehiculoDto.getKilometraje());
        car.setPlaca(vehiculoDto.getPlaca());
        car.setValor(vehiculoDto.getValor());
        car.setEstado(vehiculoDto.getEstado() != null ? vehiculoDto.getEstado() : car.getEstado());
        car.setDescripcion(vehiculoDto.getDescripcion());

        return toDTO(vehiculoRepository.save(car));
    }

    public void delete(Long id) {
        if (!vehiculoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehiculo", id);
        }
        vehiculoRepository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public List<VehiculoDTO> findByMarca(String marca) {
        return vehiculoRepository.findByMarcaContainingIgnoreCase(marca)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VehiculoDTO> findByModelo(Integer modelo) {
        return vehiculoRepository.findByModelo(modelo)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VehiculoDTO> findByEstado(Vehiculo.EstadoVehiculo estado) {
        return vehiculoRepository.findByEstado(estado)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }


    public VehiculoDTO actualizarEstado(Long id, Vehiculo.EstadoVehiculo nuevoEstado) {
        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehiculo", id));
        vehiculo.setEstado(nuevoEstado);
        return toDTO(vehiculoRepository.save(vehiculo));
    }


    private VehiculoDTO toDTO(Vehiculo vehiculo) {
        return VehiculoDTO.builder()
                .id(vehiculo.getId())
                .marca(vehiculo.getMarca())
                .modelo(vehiculo.getModelo())
                .kilometraje(vehiculo.getKilometraje())
                .placa(vehiculo.getPlaca())
                .valor(vehiculo.getValor())
                .estado(vehiculo.getEstado())
                .descripcion(vehiculo.getDescripcion())
                .build();
    }

    private Vehiculo toEntity(VehiculoDTO vehiculo) {
        return Vehiculo.builder()
                .id(vehiculo.getId())
                .marca(vehiculo.getMarca())
                .modelo(vehiculo.getModelo())
                .kilometraje(vehiculo.getKilometraje())
                .placa(vehiculo.getPlaca())
                .valor(vehiculo.getValor())
                .estado(vehiculo.getEstado())
                .descripcion(vehiculo.getDescripcion())
                .build();
    }
}
