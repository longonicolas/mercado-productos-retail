package com.accenture.ecommerce.dtos;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ItemNuevoInputDTO {
    private Long productoId;
    private Integer cantidad;
}
