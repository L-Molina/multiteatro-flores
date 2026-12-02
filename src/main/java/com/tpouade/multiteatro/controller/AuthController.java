package com.tpouade.multiteatro.controller;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tpouade.multiteatro.exception.ConflictoException;
import com.tpouade.multiteatro.exception.CredencialesInvalidasException;
import com.tpouade.multiteatro.exception.SolicitudInvalidaException;
import com.tpouade.multiteatro.model.Usuario;
import com.tpouade.multiteatro.repository.UsuarioRepository;
import com.tpouade.multiteatro.security.ContextoSesion;
import com.tpouade.multiteatro.security.SesionService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final SesionService sesionService;
    private final ContextoSesion contextoSesion;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(UsuarioRepository usuarioRepository, SesionService sesionService,
                          ContextoSesion contextoSesion, BCryptPasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.sesionService = sesionService;
        this.contextoSesion = contextoSesion;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        Usuario usuario = usuarioRepository.findByEmail(body.get("email"))
                .orElseThrow(() -> new CredencialesInvalidasException("Credenciales inválidas"));

        if (!passwordEncoder.matches(body.get("password"), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException("Credenciales inválidas");
        }

        String token = sesionService.crearSesion(usuario);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("token", token);
        respuesta.put("usuario", usuario);
        respuesta.put("expiraEn", expiraEn(token));
        return respuesta;
    }

    @PostMapping("register")
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        if (body.get("name") == null || body.get("email") == null || body.get("password") == null) {
            throw new SolicitudInvalidaException("Faltan datos: name, email, password");
        }
        String email = body.get("email").trim().toLowerCase();
        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new ConflictoException("Ya existe una cuenta con ese correo electrónico");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(body.get("name"));
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(body.get("password")));
        usuario.setRol(Usuario.Rol.CLIENTE);

        Usuario guardado = usuarioRepository.save(usuario);
        String token = sesionService.crearSesion(guardado);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("token", token);
        respuesta.put("usuario", guardado);
        respuesta.put("expiraEn", expiraEn(token));
        return respuesta;
    }

    /** Rehidrata la sesión del frontend a partir del token en memoria del backend. */
    @GetMapping("me")
    public Map<String, Object> me(HttpServletRequest request) {
        Usuario actual = contextoSesion.usuarioActual(request);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("usuario", actual);
        respuesta.put("expiraEn", expiraEn(contextoSesion.tokenActual(request)));
        return respuesta;
    }

    @PostMapping("logout")
    public Map<String, Object> logout(HttpServletRequest request) {
        String token = contextoSesion.tokenActual(request);
        if (token != null) {
            sesionService.cerrarSesion(token);
        }
        return Map.of("mensaje", "Sesión cerrada");
    }

    private String expiraEn(String token) {
        Instant expira = sesionService.expiraEn(token);
        return expira == null ? null : expira.toString();
    }
}
