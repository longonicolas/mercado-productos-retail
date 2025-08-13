package com.accenture.ecommerce.services.ventas;
import com.accenture.ecommerce.dtos.EmpleadoResponseDTO;
import com.accenture.ecommerce.models.entities.externos.Vendedor;
import com.accenture.ecommerce.exceptions.APIEmpleadoNoEncontrado;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class EmpleadoService {
    public Vendedor getEmpleado(ResponseEntity<EmpleadoResponseDTO> empleadoResponseDTO) {
        if (empleadoResponseDTO.getStatusCode() == HttpStatus.NOT_FOUND) {
            throw new APIEmpleadoNoEncontrado("Empleado no encontrado");
        }
        Long id = empleadoResponseDTO.getBody().getEmpleadoId();
        String nombre = empleadoResponseDTO.getBody().getNombre();
        return new Vendedor(id, nombre);
    }
}
