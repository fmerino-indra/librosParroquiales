package org.fmm.librosparroquiales.compose

import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@Configuration
@EnableAutoConfiguration
@ComponentScan(
    basePackages = [
        "org.fmm.librosparroquiales.common.service",
    ],
)
@EntityScan("org.fmm.librosparroquiales.common.model")
@EnableJpaRepositories("org.fmm.librosparroquiales.common.repository")
class ComposeSpringConfiguration
