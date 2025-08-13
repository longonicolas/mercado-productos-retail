package com.accenture.ecommerce;
import com.accenture.ecommerce.auth.JwtAuthenticationFilter;
import com.accenture.ecommerce.dtos.ventasDtos.*;
import com.accenture.ecommerce.models.repositories.ventas.CarritosRepository;
import com.accenture.ecommerce.services.ventas.CarritosService;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.hibernate.jdbc.Expectation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc

//Correr cada test por separado
public class CarritoControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CarritosRepository carritoRepo;
    @Autowired
    private CarritosService carritoService;


    private String jwtToken;


    @BeforeEach
    public void obtenerToken() throws Exception {
        // Realiza la solicitud para obtener el token JWT (login)
        String loginJson = """
                {
                    "username": "admin",
                    "password": "admin"
                }
                """; // Ajusta los datos de login

        MvcResult loginResult = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        // Extrae el token de la respuesta
        String jsonResponse = loginResult.getResponse().getContentAsString();
        ObjectMapper objectMapper = new ObjectMapper();
        jwtToken = objectMapper.readTree(jsonResponse).get("token").asText();  // Asegúrate de que el token esté en esta ubicación

        // Asegúrate de que el token no esté vacío
        assertNotNull(jwtToken);
    }


    @Test
    void testCrearCarrito() throws Exception {

        String carritoJson = """
                {
                    "clienteId": 1,
                    "nombre": "Fran"
                }""";


        MvcResult mvcResult = mockMvc.perform(post("/carritos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken).content(carritoJson))
                .andExpect(status().isCreated())
                .andReturn();


        String jsonResponse = mvcResult.getResponse().getContentAsString();
        // System.out.println(jsonResponse);
        ObjectMapper objectMapper = new ObjectMapper();

        objectMapper.registerModule(new JavaTimeModule());

        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


        CarritoOutputDTO outputDTO = objectMapper.readValue(jsonResponse, CarritoOutputDTO.class);
        LocalDate tiempoEsperado = LocalDate.from(LocalDateTime.now().plusDays(10).withHour(0).withMinute(0).withSecond(0).withNano(0));
        LocalDate tiempoAsignado = outputDTO.getFechaExpiracion();

        assertNotNull(outputDTO);
        assertEquals(1, outputDTO.getId());
        assertEquals(true, outputDTO.getActivo());
        assertEquals(tiempoEsperado, tiempoAsignado);
        assertEquals(0, outputDTO.getProductos().size());
    }


    @Test
    void testAgregarProducto() throws Exception {


        //Creo el carrito
        String carritoJson = """
                {
                    "clienteId": 1,
                    "nombre": "Fran"
                }""";


        MvcResult carritoResult = mockMvc.perform(post("/carritos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken).content(carritoJson))
                .andExpect(status().isCreated())
                .andReturn();


        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);


        //Le Asigno un Producto
        String productoJson = """
                {
                    "productoId": 3,
                    "cantidad": 1
                }""";

        MvcResult result2 = mockMvc.perform(post("/carritos/{idCarrito}/productos", '1')
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken)
                        .content(carritoJson).content(productoJson))
                .andExpect(status().isCreated()).andReturn();

        MvcResult result3 = mockMvc.perform(get("/carritos/{idCarrito}", '1')
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk()).andReturn();

        String jsonFinalResponse = result3.getResponse().getContentAsString();
        CarritoOutputDTO carritoActualizado = objectMapper.readValue(jsonFinalResponse, CarritoOutputDTO.class);
        CarritoProductoDTO productoAgregado = carritoActualizado.getProductos().get(0);

        assertNotNull(carritoActualizado);
        assertEquals(true, carritoActualizado.getActivo());
        assertEquals(1, carritoActualizado.getProductos().size());
        assertEquals(3, productoAgregado.getProducto().getId());
        assertEquals(1, productoAgregado.getCantidad());

    }

    @Test
    void testActualizarCantidad() throws Exception {

        //Creo un carrito
        String carritoJson = """
                {
                    "clienteId": 1,
                    "nombre": "Fran"
                }""";


        MvcResult carritoResult = mockMvc.perform(post("/carritos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken).content(carritoJson))
                .andExpect(status().isCreated())
                .andReturn();


        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);

        //Le asigno un producto
        String productoJson = """
                {
                    "productoId": 3,
                    "cantidad": 1
                }""";

        MvcResult result2 = mockMvc.perform(post("/carritos/{idCarrito}/productos", '1')
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken)
                        .content(carritoJson).content(productoJson))
                .andExpect(status().isCreated()).andReturn();


        //actualizo la cantidad
        String actualizacionJson = """
                {
                    "itemId": 1,
                    "nuevaCantidad": 3
                }""";

        MvcResult result3 = mockMvc.perform(patch("/carritos/{idCarrito}/productos", '1')
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken)
                        .content(actualizacionJson))
                .andExpect(status().isOk()).andReturn();

        //pido el carrito

        MvcResult result4 = mockMvc.perform(get("/carritos/{idCarrito}", '1')
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk()).andReturn();

        String jsonFinalResponse = result4.getResponse().getContentAsString();
        CarritoOutputDTO carritoActualizado = objectMapper.readValue(jsonFinalResponse, CarritoOutputDTO.class);
        CarritoProductoDTO productoAgregado = carritoActualizado.getProductos().get(0);


        assertNotNull(carritoActualizado);
        assertEquals(true, carritoActualizado.getActivo());
        assertEquals(1, carritoActualizado.getProductos().size());
        assertEquals(3, productoAgregado.getProducto().getId());
        assertEquals(3, productoAgregado.getCantidad());

    }

    @Test
    void testBorrarProducto() throws Exception {
        //Creo un carrito
        String carritoJson = """
                {
                    "clienteId": 1,
                    "nombre": "Fran"
                }""";


        MvcResult carritoResult = mockMvc.perform(post("/carritos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken).content(carritoJson))
                .andExpect(status().isCreated())
                .andReturn();


        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);

        //Le asigno un producto
        String productoJson = """
                {
                    "productoId": 3,
                    "cantidad": 1
                }""";

        MvcResult result2 = mockMvc.perform(post("/carritos/{idCarrito}/productos", '1')
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken)
                        .content(carritoJson).content(productoJson))
                .andExpect(status().isCreated()).andReturn();


        //borro el producto


        MvcResult result3 = mockMvc.perform(delete("/carritos/{idCarrito}/productos/{idItem}", '1', '1')
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk()).andReturn();

        //pido el carrito

        MvcResult result4 = mockMvc.perform(get("/carritos/{idCarrito}", '1')
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk()).andReturn();

        String jsonFinalResponse = result4.getResponse().getContentAsString();
        CarritoOutputDTO carritoActualizado = objectMapper.readValue(jsonFinalResponse, CarritoOutputDTO.class);


        assertNotNull(carritoActualizado);
        assertEquals(true, carritoActualizado.getActivo());
        assertEquals(0, carritoActualizado.getProductos().size());

    }

    @Test
    void testVaciarCarrito() throws Exception {
        //Creo un carrito
        String carritoJson = """
                {
                    "clienteId": 1,
                    "nombre": "Fran"
                }""";


        MvcResult carritoResult = mockMvc.perform(post("/carritos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken).content(carritoJson))
                .andExpect(status().isCreated())
                .andReturn();


        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);


        //vacio el carrito

        MvcResult result2 = mockMvc.perform(delete("/carritos/{idCarrito}", '1')
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent()).andReturn();


        //pido el carrito

        MvcResult result4 = mockMvc.perform(get("/carritos/{idCarrito}", '1')
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isConflict()).andReturn();
    }
}
