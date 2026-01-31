package com.hexagonal.app

import jakarta.ws.rs.core.Application
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition
import org.eclipse.microprofile.openapi.annotations.info.Contact
import org.eclipse.microprofile.openapi.annotations.info.Info
import org.eclipse.microprofile.openapi.annotations.info.License
import org.eclipse.microprofile.openapi.annotations.servers.Server

@OpenAPIDefinition(
    info = Info(
        title = "Quarkus Hexagonal Demo API",
        version = "0.1",
        description = "A demo API showcasing hexagonal architecture with Quarkus",
        contact = Contact(
            name = "Hexagonal Demo",
            email = "demo@hexagonal.com"
        ),
        license = License(
            name = "Apache 2.0",
            url = "https://www.apache.org/licenses/LICENSE-2.0.html"
        )
    ),
    servers = [
        Server(url = "http://localhost:8080", description = "Development server")
    ]
)
class OpenApiConfig : Application()