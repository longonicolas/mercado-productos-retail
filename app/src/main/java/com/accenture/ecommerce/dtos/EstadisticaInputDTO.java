package com.accenture.ecommerce.dtos;
import lombok.Data;
import java.time.LocalDate;

@Data
public class EstadisticaInputDTO {
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer cantidad;
}
