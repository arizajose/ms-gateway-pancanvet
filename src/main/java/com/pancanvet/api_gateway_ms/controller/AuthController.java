package com.pancanvet.api_gateway_ms.controller;

import com.pancanvet.api_gateway_ms.repository.UsuarioRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/auth")
public class AuthController { //This is Login Controller

    private final UsuarioRepository usuarioRepository;
    private final SecretKey key;

    public AuthController(UsuarioRepository usuarioRepository, @Value("${jwt.secret}") String secret) {
        this.usuarioRepository = usuarioRepository;
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) { //login method
        //Mapping json body fields
        String email = body.get("email");
        String password = body.get("password");
        //Return value
        return usuarioRepository.findByEmail(email)
                .map(user -> {
                    if (user.getPassword().equals(password)) {
                        String token = Jwts.builder()
                                .subject(user.getId().toString())
                                .claim("roles", user.getRol().toUpperCase())
                                .issuedAt(new Date())
                                .expiration(new Date(System.currentTimeMillis() + 7200000)) // 2 hours
                                .signWith(key)
                                .compact();

                        return ResponseEntity.ok(Map.of("token", token, "rol", user.getRol()));
                    } else {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Contraseña incorrecta");
                    }
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado"));
    }
}
