package com.accenture.ecommerce.controllers;
import com.accenture.ecommerce.dtos.AuthRequestDTO;
import com.accenture.ecommerce.dtos.LoginResponseDTO;
import com.accenture.ecommerce.dtos.UsuarioOutputDTO;
import com.accenture.ecommerce.dtos.ventasDtos.LoginInputDTO;
import com.accenture.ecommerce.services.usuarios.IUsuarioService;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import com.accenture.ecommerce.auth.JwtUtil;

import java.util.List;

@RestController
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private IUsuarioService usuarioService;

    @GetMapping("/users")
    public ResponseEntity<List<UsuarioOutputDTO>> todosLosUsuarios(){
        List<UsuarioOutputDTO> lista = usuarioService.buscarTodosLosUsuarios();
        return new ResponseEntity<>(lista,HttpStatus.OK);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UsuarioOutputDTO> buscarUsarioPorId(@PathVariable Long id){
        UsuarioOutputDTO usuarioOutputDTO = usuarioService.buscarUsuarioPorId(id);
        return new ResponseEntity<>(usuarioOutputDTO, HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginInputDTO authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));
            String token = jwtUtil.generateToken(authentication);
            /*Cookie cookie = new Cookie("jwt", token);
            cookie.setHttpOnly(true);
            cookie.setSecure(false);
            cookie.setAttribute("SameSite", "None");
            cookie.setPath("/");
            cookie.setMaxAge(7 * 24 * 60 * 60); // 7 días*/
            LoginResponseDTO response = new LoginResponseDTO(token, "Login exitoso");
            return ResponseEntity.ok().body(response);
        } catch (AuthenticationException e) {
            LoginResponseDTO response = new LoginResponseDTO("Credenciales inválidas");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody AuthRequestDTO authRequest) {
        try {
            usuarioService.registrarUsuario(authRequest.getUsername(), authRequest.getPassword(), authRequest.getRol());
            return ResponseEntity.status(HttpStatus.CREATED).body("Usuario registrado exitosamente");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}