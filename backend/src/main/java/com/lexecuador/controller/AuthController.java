package com.lexecuador.controller;
import com.lexecuador.dto.*;import com.lexecuador.service.UsuarioService;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/auth") @CrossOrigin("http://localhost:4200") public class AuthController{ private final UsuarioService service; public AuthController(UsuarioService service){this.service=service;} @PostMapping("/login") public LoginResponse login(@RequestBody LoginRequest request){return service.loginCliente(request);} }
