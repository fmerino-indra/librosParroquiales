package org.fmm.librosparroquiales.javafx.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.fmm.librosparroquiales.javafx.SpringFxTestSupport;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/*
@SpringBootTest(
	    classes = LibrosParroquialesConfigTest.class, // <-- Sustituye por tu @SpringBootApplication
	    webEnvironment = SpringBootTest.WebEnvironment.NONE
	)
	*/
class MainLayoutControllerTest extends SpringFxTestSupport {

    @Test
    @Disabled
    void showsDashboardOnInitialization() {
        MainLayoutController controller = loadView("/fxml/main-layout.fxml", MainLayoutController.class);
        onFxThread(() -> {
            StackPane content = content(controller);
            assertEquals(1, content.getChildren().size());
            assertNotNull(content.lookup("#tablaBautismos"));
            return null;
        });
    }

    @Test
    void showsEmptyContentOnInitialization() {
        MainLayoutController controller = loadView("/fxml/main-layout.fxml", MainLayoutController.class);
        onFxThread(() -> {
            StackPane content = content(controller);
            assertEquals(0, content.getChildren().size());
            assertNull(content.lookup("#tablaBautismos"));
            return null;
        });
    }

    @Test
    void navigatesToDashboard() {
        MainLayoutController controller = loadView("/fxml/main-layout.fxml", MainLayoutController.class);
        onFxThread(() -> {
            Label placeholder = new Label("another view");
            controller.setContenidoCentral(placeholder);
            controller.mostrarDashboard(null);
            assertEquals(1, content(controller).getChildren().size());
            assertNotSame(placeholder, content(controller).getChildren().get(0));
            assertNotNull(content(controller).lookup("#tablaBautismos"));
            return null;
        });
    }

    @Test
    void navigatesToBaptismForm() {
        MainLayoutController controller = loadView("/fxml/main-layout.fxml", MainLayoutController.class);
        onFxThread(() -> {
            controller.mostrarNuevoBautismo(null);
            assertEquals(1, content(controller).getChildren().size());
            assertNotNull(content(controller).lookup("#txtCanNombre"));
            return null;
        });
    }

    @Test
    void replacesCentralContentWhenViewChanges() {
        MainLayoutController controller = loadView("/fxml/main-layout.fxml", MainLayoutController.class);
        onFxThread(() -> {
            Label replacement = new Label("replacement");
            controller.setContenidoCentral(replacement);
            assertEquals(1, content(controller).getChildren().size());
            assertSame(replacement, content(controller).getChildren().get(0));
            return null;
        });
    }

    @Test
    void doesNotReplaceCurrentViewWhenTargetResourceIsMissing() {
        MainLayoutController controller = loadMainLayout();

        onFxThread(() -> {
            Node original = new Label("current");
            controller.setContenidoCentral(original);
            controller.mostrarCertificados(null); // The certificate FXML remains intentionally unavailable.
            assertEquals(1, content(controller).getChildren().size());
            assertSame(original, content(controller).getChildren().get(0));
            return null;
        });
    }

    private static StackPane content(MainLayoutController controller) {
        return (StackPane) field(controller, "contentArea");
    }
    
    private DashboardController loadDashboard() {
    	DashboardController dashboard = loadView("/fxml/dashboard.fxml", DashboardController.class);
//    	registerBean(DashboardController.class, dashboard);
        return dashboard;
    }

    private MainLayoutController loadMainLayout() {
    	MainLayoutController mainLayout = loadView("/fxml/main-layout.fxml", MainLayoutController.class);
//    	registerBean(MainLayoutController.class, mainLayout);
        return mainLayout;
    }

    
}
