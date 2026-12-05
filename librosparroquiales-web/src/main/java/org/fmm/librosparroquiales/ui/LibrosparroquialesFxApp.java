package org.fmm.librosparroquiales.ui;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.fmm.librosparroquiales.bootstrap.H2BootstrapCoordinator;
import org.fmm.librosparroquiales.common.config.LibrosParroquialesConfig;
import org.fmm.librosparroquiales.javafx.controller.AbstractFxController;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class LibrosparroquialesFxApp extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void start(Stage primaryStage) {
        Optional<Map<String, Object>> dbProps = H2BootstrapCoordinator.prepareDatasourceProperties();
        if (dbProps.isEmpty()) {
            Platform.exit();
            return;
        }

        // Ventana principal provisional mientras arranca Spring Boot y JPA
        Label loadingLabel = new Label("Cargando aplicación y base de datos...");
        primaryStage.setScene(new Scene(new StackPane(loadingLabel), 800, 600));
        primaryStage.setTitle("Libros Parroquiales");
        primaryStage.show();
        
        CompletableFuture.supplyAsync(() -> {
            ConfigurableEnvironment[] capturedEnv = new ConfigurableEnvironment[1];

            SpringApplicationBuilder builder = new SpringApplicationBuilder(LibrosParroquialesConfig.class)
                    .profiles("h2")
                    .properties(dbProps.get())
                    .listeners((ApplicationListener<ApplicationEnvironmentPreparedEvent>) event -> {
                        capturedEnv[0] = event.getEnvironment();
                        ConfigurableEnvironment env = event.getEnvironment();

                        System.err.println("spring.profiles.active = " + env.getProperty("spring.profiles.active"));
                        System.err.println("spring.profiles.include = " + env.getProperty("spring.profiles.include"));
                        env.getPropertySources().forEach(ps ->
                            System.err.println("PropertySource -> " + ps.getName()
                                + " | active=" + ps.getProperty("spring.profiles.active")
                                + " | include=" + ps.getProperty("spring.profiles.include"))
                        );                        
                    });

            try {
                return builder.run();
            } catch (RuntimeException ex) {
                ConfigurableEnvironment env = capturedEnv[0];
                if (env != null) {
                    System.err.println("Perfiles activos: " + Arrays.toString(env.getActiveProfiles()));
                    System.err.println("URL al fallar: " + env.getProperty("spring.datasource.url"));
                    System.err.println("Driver al fallar: " + env.getProperty("spring.datasource.driver-class-name"));
                } else {
                    System.err.println("No se llegó a preparar el Environment antes del fallo.");
                }
                throw ex;
            }
        })
        .thenAccept(ctx -> Platform.runLater(() -> {
			try {
				this.springContext = ctx;
				AbstractFxController.setSpringContext(ctx);
	    		FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-layout.fxml"));
	            Parent root;
				root = loader.load();
	            primaryStage.setTitle("Libros Parroquiales");
	            primaryStage.setScene(new Scene(root));//, 800, 600));
	            primaryStage.setMinWidth(800);
	            primaryStage.setMinHeight(600);
	            primaryStage.show();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
            
    		
        	
        }));
/*
        CompletableFuture
                .supplyAsync(() -> new SpringApplicationBuilder(LibrosParroquialesConfig.class)
                        .profiles("h2")
                        .properties(dbProps.get())
                        .run())
                .thenAccept(ctx -> Platform.runLater(() -> {
                    this.springContext = ctx;
                    
                    //Comprobación de perfil
                    
                    Environment env = ctx.getEnvironment();
                    System.out.println("Perfiles activos: " + Arrays.toString(env.getActiveProfiles()));
                    System.out.println("URL efectiva: " + env.getProperty("spring.datasource.url"));
                    System.out.println("Driver efectivo: " + env.getProperty("spring.datasource.driver-class-name"));                    
                    
                    loadingLabel.setText("Aplicación lista");
                    // Aquí puedes cargar tu FXML o escena principal usando springContext.getBean(...)
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        MasterPasswordDialog.showError(
                                "Error de arranque",
                                "No se pudo inicializar el contexto de Spring Boot: "
                                        + (ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage())
                        );
                        Platform.exit();
                    });
                    return null;
                });
*/                
    }

    @Override
    public void stop() throws Exception {
        if (springContext != null) {
            springContext.close();
        }
        super.stop();
    }
}