package com.accenture.ecommerce.controllers;
import com.accenture.ecommerce.dtos.EstadisticaInputDTO;
import com.accenture.ecommerce.dtos.PersonaRankingOutputDTO;
import com.accenture.ecommerce.services.estadistica.EstadisticasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/estadisticas")
public class EstadisticaController {

    @Autowired
    EstadisticasService estadisticasService;

    @GetMapping("/compradores")
    public ResponseEntity<List<PersonaRankingOutputDTO>> crearEstadisticaMayoresCompradores(EstadisticaInputDTO estadisticaInputDTO){
        LocalDate fechaActual = LocalDate.now(ZoneId.of("GMT-3"));
        LocalDate fechaHaceUnaSemana = fechaActual.minusWeeks(1);
        return new ResponseEntity<>(this.estadisticasService.generarRankingCompradores(fechaHaceUnaSemana,fechaActual, 5), HttpStatus.CREATED);
    }

    @GetMapping("/vendedores")
    public ResponseEntity<List<PersonaRankingOutputDTO>> crearEstadisticaMayoresVendedores(EstadisticaInputDTO estadisticaInputDTO){
        LocalDate fechaActual = LocalDate.now(ZoneId.of("GMT-3"));
        LocalDate fechaHaceUnaSemana = fechaActual.minusWeeks(1);
        return new ResponseEntity<>(this.estadisticasService.generarRankingVendedores(fechaHaceUnaSemana,fechaActual, 5), HttpStatus.CREATED);

    }


}
