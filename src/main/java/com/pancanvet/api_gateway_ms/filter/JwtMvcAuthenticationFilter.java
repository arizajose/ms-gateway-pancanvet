package com.pancanvet.api_gateway_ms.filter;

import com.pancanvet.api_gateway_ms.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.List;

@Component
public class JwtMvcAuthenticationFilter { //intercepta rutas y evalua accesos

    private final JwtUtil jwtUtil;

    public JwtMvcAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public HandlerFilterFunction<ServerResponse, ServerResponse> applyFilter() {
        return ((request, next) -> {

            String path = request.path();

            //Valida si existe el encabezado (header)
            List<String> authHeaders = request.headers().header("Authorization");
            if(authHeaders.isEmpty()){
                return ServerResponse.status(HttpStatus.UNAUTHORIZED).body("Header Authorization faltante");
            }
            String authHeader = authHeaders.get(0);
            if (!authHeader.startsWith("Bearer ")) {
                return ServerResponse.status(HttpStatus.UNAUTHORIZED).body("Formato de token invalido");
            }
            String token = authHeader.substring(7);
            if (jwtUtil.isInvalid(token)) {
                return ServerResponse.status(HttpStatus.UNAUTHORIZED).body("Token expirado o corrupto");
            }

            //Extraer el rol del token (Sin ir a la Base de Datos)
            JwtUtil.UserClaims user = jwtUtil.extractUserContext(token);
            String userRole = user.roles().toUpperCase();

            //Control de acceso basado en roles internos (RBAC)
            if (path.startsWith("/api/citas")) {
                List<String> rolesApiCitas = List.of("CLIENTE", "VETERINARIO", "RECEPCIONISTA","ADMINISTRADOR");
                if (!rolesApiCitas.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }
            if (path.startsWith("/api/clientes")) {
                List<String> rolesApiClientes = List.of("CLIENTE","ADMINISTRADOR");
                if (!rolesApiClientes.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }
            if (path.startsWith("/api/mascotas")) {
                List<String> rolesApiMascotas = List.of("CLIENTE","VETERINARIO","ADMINISTRADOR");
                if (!rolesApiMascotas.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }
            if (path.startsWith("/api/veterinarios")) {
                List<String> rolesApiVeterinarios = List.of("VETERINARIO","RECEPCIONISTA","ADMINISTRADOR");
                if (!rolesApiVeterinarios.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }
            if (path.startsWith("/api/recepcionistas")) {
                List<String> rolesApiRecepcionistas = List.of("RECEPCIONISTA","ADMINISTRADOR");
                if (!rolesApiRecepcionistas.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }
            if (path.startsWith("/api/historiales")) {
                List<String> rolesApiHistoriales = List.of("VETERINARIO","ADMINISTRADOR");
                if (!rolesApiHistoriales.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }
            if (path.startsWith("/api/calculos")) {
                List<String> rolesApiCalculos = List.of("ADMINISTRADOR");
                if (!rolesApiCalculos.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }
            if (path.startsWith("api/horarios")) {
                List<String> rolesApiCitas = List.of("CLIENTE", "VETERINARIO", "RECEPCIONISTA","ADMINISTRADOR");
                if (!rolesApiCitas.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }
            if (path.startsWith("api/usuarios")) {
                List<String> rolesApiCitas = List.of("CLIENTE", "VETERINARIO", "RECEPCIONISTA","ADMINISTRADOR");
                if (!rolesApiCitas.contains(userRole)) {
                    return ServerResponse.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Su tipo de usuario no tiene acceso.");
                }
            }

            //Inyectar cabeceras limpias clonando el request de WebMVC
            ServerRequest mutatedRequest = ServerRequest.from(request)
                    .header("X-User-Id", user.userId())
                    .header("X-User-Roles", user.roles())
                    .build();

            return next.handle(mutatedRequest);
        } );
    }
}
