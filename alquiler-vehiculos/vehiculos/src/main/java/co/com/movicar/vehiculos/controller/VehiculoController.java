package co.com.movicar.vehiculos.controller;

import co.com.movicar.vehiculos.dto.VehiculoDTO;
import co.com.movicar.vehiculos.model.Vehiculo;
import co.com.movicar.vehiculos.service.VehiculoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehiculos")
@RequiredArgsConstructor
@Tag(name = "Vehiculos", description = "Api rest para el registro y gestión de vehiculos de alquiler")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    @GetMapping
    @Operation(summary = "Consulta de todos los vehiculos", description = "Devuelve todos los vehiculos registrados en el sistema")
    @ApiResponse(responseCode = "200", description = "Consulta exitosa de vehiculos")
    public ResponseEntity<List<VehiculoDTO>> getAll() {
        return ResponseEntity.ok(vehiculoService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar vehiculo por id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta exitosa",
                content = @Content(schema = @Schema(implementation = VehiculoDTO.class))),
        @ApiResponse(responseCode = "404", description = "No se encontró el vehiculo", content = @Content)
    })
    public ResponseEntity<VehiculoDTO> getById(
            @Parameter(description = "Id del vehiculo para consultar") @PathVariable Long id) {
        return ResponseEntity.ok(vehiculoService.findById(id));

    }

    @PostMapping
    @Operation(summary = "Crear un nuevo vehículo")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Vehículo creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o placa duplicada", content = @Content)
    })
    public ResponseEntity<VehiculoDTO> create(@Valid @RequestBody VehiculoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculoService.create(dto));
    }


    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un vehículo existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vehículo actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró el vehiculo", content = @Content),
        @ApiResponse(responseCode = "400", description = "Datos incorrectos", content = @Content)
    })
    public ResponseEntity<VehiculoDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody VehiculoDTO dto) {
        return ResponseEntity.ok(vehiculoService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un vehiculo")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Vehículo eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró el vehiculo", content = @Content)
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehiculoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar/marca")
    @Operation(summary = "Consultar vehículos por marca")
    @ApiResponse(responseCode = "200", description = "Consulta exitosa")
    public ResponseEntity<List<VehiculoDTO>> findByMarca(
            @Parameter(description = "Marca a consultar") @RequestParam String marca) {
        return ResponseEntity.ok(vehiculoService.findByMarca(marca));
    }

    @GetMapping("/buscar/modelo")
    @Operation(summary = "Consultar vehiculos por modelo")
    @ApiResponse(responseCode = "200", description = "Consulta exitosa")
    public ResponseEntity<List<VehiculoDTO>> findByModelo(
            @Parameter(description = "Modelo a buscar") @RequestParam Integer modelo) {
        return ResponseEntity.ok(vehiculoService.findByModelo(modelo));
    }

    @GetMapping("/buscar/estado")
    @Operation(summary = "Consultar vehiculos por estado",
               description = "Estados válidos: DISPONIBLE, NO_DISPONIBLE")
    @ApiResponse(responseCode = "200", description = "Consulta exitosa")
    public ResponseEntity<List<VehiculoDTO>> findByEstado(
            @Parameter(description = "Estado del vehículo") @RequestParam Vehiculo.EstadoVehiculo estado) {
        return ResponseEntity.ok(vehiculoService.findByEstado(estado));
    }


    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de un vehiculo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado actualizado"),
        @ApiResponse(responseCode = "404", description = "No se encontró el vehiculo", content = @Content)
    })
    public ResponseEntity<VehiculoDTO> actualizarEstado(
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado") @RequestParam Vehiculo.EstadoVehiculo estado) {
        return ResponseEntity.ok(vehiculoService.actualizarEstado(id, estado));
    }
}
