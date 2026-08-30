package co.com.movicar.operaciones.client;

import co.com.movicar.operaciones.dto.VehiculoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "vehiculos", path = "/api/vehiculos")
public interface VehiculoClient {

    @GetMapping("/{id}")
    VehiculoDTO getVehiculoById(@PathVariable Long id);

    @PutMapping("/{id}/estado")
    VehiculoDTO actualizarEstado(@PathVariable Long id,
                                  @RequestParam String estado);
}
