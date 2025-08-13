package com.accenture.ecommerce.clients;
import com.accenture.ecommerce.dtos.ventasDtos.ProductoRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "productosClient", url = "https://fe679e81-3366-4c09-b9d4-34b700e3edd7.mock.pstmn.io/productos")
public interface ProductosClient {
    @GetMapping("/{id}")
    ResponseEntity<ProductoRequestDTO> getProducto(@PathVariable("id") Long id);

    @PatchMapping("/{id}")
    ResponseEntity<Void> updateStockProducto(@PathVariable("id") Long id, @RequestParam("cantidad") Integer cantidadVendida);
}
