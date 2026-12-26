package org.fmm.librosparroquiales.ui;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import org.fmm.librosparroquiales.common.config.LibrosParroquialesConfig;
import org.fmm.librosparroquiales.javafx.SpringFxmlLoader;
import org.fmm.librosparroquiales.javafx.controller.MainLayoutController;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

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
    	Label loadingLabel = new Label("Cargando aplicación y base de datos...");
        primaryStage.setScene(new Scene(new StackPane(loadingLabel), 800, 600));
        primaryStage.setTitle("Libros Parroquiales");
        primaryStage.show();

        CompletableFuture.supplyAsync(() -> {
            SpringApplicationBuilder builder = new SpringApplicationBuilder(LibrosParroquialesConfig.class)
            		.initializers(ctx -> ctx.getBeanFactory().registerSingleton("primaryStage", primaryStage));
            return builder.run(getParameters().getRaw().toArray(String[]::new));
        })
        .whenComplete((ctx, ex) -> {
        	this.springContext = ctx;
            if (ex != null) {
                Platform.runLater(() -> handleStartupError(primaryStage, ex));
                return;
            }
            Platform.runLater(() -> startFX(primaryStage));
        });    	
    }

    /*    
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
        	startFX(primaryStage);
        }));
    }
*/
    
    
    private void handleStartupError(Stage primaryStage, Throwable ex) {
		// TODO Auto-generated method stub
        ex.printStackTrace();
	}

	private void startFX(Stage primaryStage) {
		try {
			SpringFxmlLoader fxmlLoader= this.springContext.getBean(SpringFxmlLoader.class);
			FXMLLoader loader = fxmlLoader.getLoader("/fxml/main-layout.fxml");
			
			//Parent root = fxmlLoader.load("/fxml/main-layout.fxml");
			Parent root = loader.load();
			MainLayoutController controller= loader.getController();
			controller.setHostServices(getHostServices());
			
//			AbstractFxController.setSpringContext(this.springContext);
//    		FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-layout.fxml"));
            // Spring crea el controlador e inyecta los @Autowired
//            loader.setControllerFactory(springContext::getBean);
    		
    		
//            Parent root;
//			root = loader.load();
            primaryStage.setTitle("Libros Parroquiales");
            primaryStage.setScene(new Scene(root));//, 800, 600));
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.show();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
    
    @Override
    public void stop() throws Exception {
        if (springContext != null) {
            springContext.close();
        }
        super.stop();
    }
}