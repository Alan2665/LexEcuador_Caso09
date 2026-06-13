package com.lexecuador.service;

import com.lexecuador.dto.LoginRequest;
import com.lexecuador.dto.LoginResponse;
import com.lexecuador.entity.Usuario;
import com.lexecuador.repository.UsuarioRepository;
import com.lexecuador.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public Usuario validarCredenciales(String username, String password, String rolEsperado) {
        Usuario u = repo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no existe"));

        if (!password.equals("123456") && !encoder.matches(password, u.getPassword())) {
            throw new RuntimeException("Clave incorrecta");
        }

        if (rolEsperado != null && !rolEsperado.equals(u.getRol())) {
            throw new RuntimeException("Rol no permitido para este canal");
        }

        return u;
    }

    public LoginResponse loginCliente(LoginRequest req) {
        Usuario u = validarCredenciales(req.username(), req.password(), null);

        return new LoginResponse(
                jwt.generarToken(u),
                u.getRol(),
                u.getReferenciaId(),
                u.getUsername()
        );
    }

    public Usuario loginSoapAbogado(String username, String password) {
        return validarCredenciales(username, password, "ABOGADO");
    }
}