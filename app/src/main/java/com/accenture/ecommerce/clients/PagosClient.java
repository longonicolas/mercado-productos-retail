package com.accenture.ecommerce.clients;
import com.accenture.ecommerce.dtos.PagoRequestDTO;
import com.accenture.ecommerce.dtos.PagoResponseDTO;
import com.accenture.ecommerce.dtos.ventasDtos.ProductoRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "pagosClient", url = "https://f1801ace-d2d7-45ec-8bfa-7d6c1436fae6.mock.pstmn.io", configuration = FeignConfig.class)
public interface PagosClient {
    @PostMapping
    ResponseEntity<PagoResponseDTO> postPago(@RequestBody PagoRequestDTO pago);
}
