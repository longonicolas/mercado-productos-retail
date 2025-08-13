package com.accenture.ecommerce.clients;
import com.accenture.ecommerce.dtos.EmpleadoResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "empleadosClient", url = "https://1b19239f-cb06-4109-9f50-f8f1755528d3.mock.pstmn.io/empleados")
public interface EmpleadosClient {
    @GetMapping
    ResponseEntity<EmpleadoResponseDTO> getEmpleado(@RequestParam("clienteId") Long clienteId);
}
