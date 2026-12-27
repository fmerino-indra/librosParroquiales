package org.fmm.librosparroquiales.javafx;

import java.io.IOException;
import java.net.URL;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

@Component
public class SpringFxmlLoader {
	private final ApplicationContext context;
	
    // Spring inyecta el contexto automáticamente por constructor
    public SpringFxmlLoader(ApplicationContext context) {
        this.context = context;
    }

    public Parent load(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        loader.setControllerFactory(context::getBean);
        return loader.load();
    }

    // Útil si además necesitas obtener la instancia del controlador recién cargado
    public FXMLLoader getLoader(String fxmlPath) {
    	URL resource = getClass().getResource(fxmlPath);
    	if (resource == null)
    		throw new IllegalArgumentException(String.format("No se encontró el archivo FXML: %s", fxmlPath));
    	
        FXMLLoader loader = new FXMLLoader(resource);
        loader.setControllerFactory(context::getBean);
        return loader;
    }
	
}
