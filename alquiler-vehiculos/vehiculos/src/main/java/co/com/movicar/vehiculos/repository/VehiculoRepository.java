package co.com.movicar.vehiculos.repository;

import co.com.movicar.vehiculos.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    List<Vehiculo> findByMarcaContainingIgnoreCase(String marca);

    List<Vehiculo> findByModelo(Integer modelo);

    List<Vehiculo> findByEstado(Vehiculo.EstadoVehiculo estado);

    boolean existsByPlaca(String placa);
}
