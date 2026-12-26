package org.fmm.librosparroquiales.common.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
//@EnableAutoConfiguration // Enciende la magia de Spring (DataSource, Hibernate, etc.)
@ComponentScan(basePackages = {
	"org.fmm.librosparroquiales.javafx",
	"org.fmm.librosparroquiales.javafx.controller",
	"org.fmm.librosparroquiales.javafx.controller.address",
	"org.fmm.librosparroquiales.javafx.controller.gender",
	"org.fmm.librosparroquiales.javafx.controller.person",
})
//@EntityScan(basePackages = {"org.fmm.librosparroquiales.common.model"})

//@EnableJpaRepositories(basePackages = "org.fmm.librosparroquiales.common.repository") // Fuerza a Spring a levantar tus repositorios JPA del modelo
public class LibrosParroquialesConfigTest {
}
