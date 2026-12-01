package com.mastermartini.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Punto de entrada del API Gateway (puerto 8080): la única puerta de entrada de la app al backend.
// Valida el token JWT y reenvía cada petición al microservicio que corresponde.
// @SpringBootApplication: activa la configuración automática de Spring Boot y busca los componentes
// (@Component, @Configuration...) dentro de este paquete y sus subpaquetes.
@SpringBootApplication
public class GatewayApplication {

	// Inicia el servidor (Netty) y levanta el gateway.
	public static void main(String[] args) {
		SpringApplication.run(GatewayApplication.class, args);
	}

}
