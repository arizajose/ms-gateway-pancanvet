package com.pancanvet.api_gateway_ms.config;

import com.pancanvet.api_gateway_ms.filter.JwtMvcAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.URI;


import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

@Configuration
public class GatewayConfig {

    // Constantes tipo java.net.URI para tus contenedores Docker
    private static final URI API_VETERINARIA_URI = URI.create("http://api-veterinaria:8082");
    private static final URI IA_PYTHON_URI = URI.create("http://ia-python-container:8083");

    @Bean
    public RouterFunction<ServerResponse> customRoutes(JwtMvcAuthenticationFilter mvcFilter) {
        return route("usuarios-create-public")
                .route(path("/api/usuarios/create"), http())
                .before(uri(API_VETERINARIA_URI))
                .build()
                .and(route("citas-route")
                        .route(path("/api/citas/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("clientes-route")
                        .route(path("/api/clientes/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("mascotas-route")
                        .route(path("/api/mascotas/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("veterinarios-route")
                        .route(path("/api/veterinarios/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("recepcionistas-route")
                        .route(path("/api/recepcionistas/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("historiales-route")
                        .route(path("/api/historiales/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("calculos-route")
                        .route(path("/api/calculos/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("horarios-route")
                        .route(path("/api/horarios/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("administradores-route")
                        .route(path("/api/administradores//**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("usuarios-route")
                        .route(path("/api/usuarios/**"), http())
                        .before(uri(API_VETERINARIA_URI))
                        .filter(mvcFilter.applyFilter())
                        .build())
                .and(route("ia-python-route")
                        .route(path("/api/ia/**"), http())
                        .before(uri(IA_PYTHON_URI))
                        .filter(mvcFilter.applyFilter())
                        .build());
    }
}
