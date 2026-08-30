package co.com.movicar.operaciones.controller;

import co.com.movicar.operaciones.dto.AlquilerDTO;
import co.com.movicar.operaciones.service.AlquilerService;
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
@RequestMapping("/api/alquileres")
@RequiredArgsConstructor
@Tag(name = "Alquileres", description = "API para la gestión de operaciones de alquiler de vehículos de MoviCar")
public class AlquilerController {

    private final AlquilerService alquilerService;

    @GetMapping("/getAll")
    @Operation(summary = "Listar todos los alquileres")
    @ApiResponse(responseCode = "200", description = "Lista de alquileres obtenida exitosamente")
    public ResponseEntity<List<AlquilerDTO>> getAll() {
        return ResponseEntity.ok(alquilerService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar alquiler por id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Consulta Exitosa",
                content = @Content(schema = @Schema(implementation = AlquilerDTO.class))),
        @ApiResponse(responseCode = "404", description = "Alquiler no encontrado", content = @Content)
    })
    public ResponseEntity<AlquilerDTO> getById(
            @Parameter(description = "Id del alquiler") @PathVariable Long id) {
        return ResponseEntity.ok(alquilerService.findById(id));
    }

    @GetMapping("/cliente/{documento}")
    @Operation(summary = "Consultar alquileres por documento del cliente")
    @ApiResponse(responseCode = "200", description = "Consulta exitosa")
    public ResponseEntity<List<AlquilerDTO>> getByCliente(
            @Parameter(description = "Documento del cliente") @PathVariable String documento) {
        return ResponseEntity.ok(alquilerService.findByCliente(documento));
    }

    @PostMapping
    @Operation(summary = "Registrar nueva solicitud de alquiler",
               description = "Valida la disponibilidad del vehículo consultando al microservicio de vehículos")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Solicitud de alquiler registrada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado", content = @Content),
        @ApiResponse(responseCode = "409", description = "Vehículo no disponible", content = @Content)
    })
    public ResponseEntity<AlquilerDTO> registrar(@Valid @RequestBody AlquilerDTO alquilerdto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alquilerService.registrar(alquilerdto));
    }

    @PutMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar un alquiler pendiente",
               description = "Cambia el estado del alquiler a CONFIRMADO y actualiza el estado del vehículo a no disponible")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alquiler confirmado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Alquiler no encontrado", content = @Content),
        @ApiResponse(responseCode = "409", description = "El alquiler no puede ser confirmado en su estado actual", content = @Content)
    })
    public ResponseEntity<AlquilerDTO> confirmar(
            @Parameter(description = "Id del alquiler a confirmar") @PathVariable Long id) {
        return ResponseEntity.ok(alquilerService.confirmar(id));
    }

    @PutMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar una solicitud de alquiler",
               description = "Cancela el alquiler y lo actualiza a Disponible con el microservicio vehiculos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alquiler cancelado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Alquiler no encontrado", content = @Content),
        @ApiResponse(responseCode = "409", description = "El alquiler no puede ser cancelado", content = @Content)
    })
    public ResponseEntity<AlquilerDTO> cancelar(
            @Parameter(description = "Id del alquiler a cancelar") @PathVariable Long id) {
        return ResponseEntity.ok(alquilerService.cancelar(id));
    }
}
