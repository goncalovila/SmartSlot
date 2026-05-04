package ua.ies.smartslot.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "SmartSlot Backend API",
                description = "API de um sistema de gestão de estacionamentos privados"
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Servidor local")
        })

public class OpenApiConfig {
}

