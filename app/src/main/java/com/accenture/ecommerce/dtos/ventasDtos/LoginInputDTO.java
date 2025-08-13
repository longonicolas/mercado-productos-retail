package com.accenture.ecommerce.dtos.ventasDtos;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginInputDTO {
    @NotBlank(message = "Nombre de usuario requerido")
    private String username;
    @NotBlank(message = "Contraseña requerida")
    private String password;
}
