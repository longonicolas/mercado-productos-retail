package com.accenture.ecommerce.dtos.ventasDtos;
import com.accenture.ecommerce.models.entities.ventas.Estado;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CambioEstadoInputDTO {
    private Estado estado;
}
