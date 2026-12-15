package org.fmm.librosparroquiales.javafx.controller;

import org.fmm.librosparroquiales.javafx.SpringFxmlLoader;
import org.springframework.context.ApplicationContext;

import javafx.scene.control.Alert;

public abstract class AbstractFxController {
	protected ApplicationContext springContext;
	protected SpringFxmlLoader fxmlLoader; // En lugar de inyectar todo el springContext

	public AbstractFxController(ApplicationContext springContext, SpringFxmlLoader fxmlLoader) {
		this.springContext = springContext;
		this.fxmlLoader = fxmlLoader;
	}
	
//	protected static ConfigurableApplicationContext springContext;
/*	
	public BaptismRequestService getBaptismRequestServiceBean() {
		BaptismRequestService baptismRequestService = null;
        // 2. Cargar datos simulados (Esto se sustituirá por: baptismService.findLatestRequests())
        baptismRequestService = (BaptismRequestService)springContext.getBean("BaptismRequestService");
        return baptismRequestService;
	}
	public PersonService getPersonServiceBean() {
		PersonService personService = null;
        // 2. Cargar datos simulados (Esto se sustituirá por: baptismService.findLatestRequests())
        personService = (PersonService)springContext.getBean("PersonService");
        return personService;
	}
	public RelativeService getRelativeServiceBean() {
		RelativeService relativeService = null;
        // 2. Cargar datos simulados (Esto se sustituirá por: baptismService.findLatestRequests())
		relativeService = (RelativeService)springContext.getBean("RelativeService");
        return relativeService;
	}
	public static void setSpringContext(ConfigurableApplicationContext springContextLocal) {
		springContext = springContextLocal;
	}
*/	
    protected void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    protected void mostrarAlerta(String titulo, String cabecera, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecera);
        alert.setContentText(contenido);
        alert.showAndWait();
    }    

    protected void mostrarInformativa(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

	
}
