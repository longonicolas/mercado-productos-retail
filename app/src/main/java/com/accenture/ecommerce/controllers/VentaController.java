package com.accenture.ecommerce.controllers;
import com.accenture.ecommerce.dtos.ventasDtos.CambioEstadoInputDTO;
import com.accenture.ecommerce.dtos.ventasDtos.FacturaOutputDTO;
import com.accenture.ecommerce.dtos.ventasDtos.VentaOutputDTO;
import com.accenture.ecommerce.dtos.ventasDtos.EstadoVentaOutputDTO;
import com.accenture.ecommerce.models.entities.ventas.Estado;
import com.accenture.ecommerce.services.ventas.IVentasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/ventas")
public class VentaController {
    @Autowired
    private IVentasService ventaService;

    @GetMapping
    public ResponseEntity<List<VentaOutputDTO>> todasLasVentas() {
        return new ResponseEntity<>(this.ventaService.buscarTodasLasVentas(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaOutputDTO> buscarVenta(@PathVariable Long id) {
        return new ResponseEntity<>(this.ventaService.buscarVenta(id), HttpStatus.OK);
    }

    @GetMapping("/{id}/estados")
    public ResponseEntity<EstadoVentaOutputDTO> chequearEstadoVenta(@PathVariable Long id) {
        return new ResponseEntity<>(this.ventaService.buscarEstadoVenta(id), HttpStatus.OK);
    }

    @PostMapping("/{id}/facturas")
    public ResponseEntity<FacturaOutputDTO> solicitarFactura(@PathVariable Long id) {
        return new ResponseEntity<>(this.ventaService.generarFactura(id), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EstadoVentaOutputDTO> cambiarEstadoVenta(@PathVariable Long id, @RequestBody CambioEstadoInputDTO input){
        Estado estado = input.getEstado();
        EstadoVentaOutputDTO output = this.ventaService.cambiarEstadoVenta(id, estado);
        return new ResponseEntity<>(output, HttpStatus.OK);
    }
}
