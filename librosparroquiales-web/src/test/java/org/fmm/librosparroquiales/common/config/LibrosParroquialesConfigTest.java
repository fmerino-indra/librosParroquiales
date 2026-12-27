package org.fmm.librosparroquiales.common.config;

import org.fmm.librosparroquiales.javafx.SpringFxTestSupport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import javafx.stage.Stage;

@Configuration
@ComponentScan(basePackages = {
	"org.fmm.librosparroquiales.javafx",
	"org.fmm.librosparroquiales.javafx.controller",
	"org.fmm.librosparroquiales.javafx.controller.address",
	"org.fmm.librosparroquiales.javafx.controller.gender",
	"org.fmm.librosparroquiales.javafx.controller.person",
})
public class LibrosParroquialesConfigTest {

    @Bean("primaryStage")
    public Stage primaryStage() throws Exception {
    	return SpringFxTestSupport.onFxThread(() -> {
            return new Stage();
        });
    }

}
