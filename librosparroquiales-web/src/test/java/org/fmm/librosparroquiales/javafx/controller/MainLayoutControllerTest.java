package org.fmm.librosparroquiales.javafx.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.fmm.librosparroquiales.common.config.LibrosParroquialesConfigTest;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

@SpringBootTest(
	    classes = LibrosParroquialesConfigTest.class, // <-- Sustituye por tu @SpringBootApplication
	    webEnvironment = SpringBootTest.WebEnvironment.NONE
	)
class MainLayoutControllerTest extends FxTestSupport {

    @Test
    void showsDashboardOnInitialization() {
        MainLayoutController controller = load("/fxml/main-layout.fxml", MainLayoutController.class);
        onFxThread(() -> {
            StackPane content = content(controller);
            assertEquals(1, content.getChildren().size());
            assertNotNull(content.lookup("#tablaBautismos"));
            return null;
        });
    }

    @Test
    void navigatesToDashboard() {
        MainLayoutController controller = load("/fxml/main-layout.fxml", MainLayoutController.class);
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
        MainLayoutController controller = load("/fxml/main-layout.fxml", MainLayoutController.class);
        onFxThread(() -> {
            controller.mostrarNuevoBautismo(null);
            assertEquals(1, content(controller).getChildren().size());
            assertNotNull(content(controller).lookup("#txtCanNombre"));
            return null;
        });
    }

    @Test
    void replacesCentralContentWhenViewChanges() {
        MainLayoutController controller = load("/fxml/main-layout.fxml", MainLayoutController.class);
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
//        MainLayoutController controller = load("/fxml/main-layout.fxml", MainLayoutController.class);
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
    
    private static DashboardController loadDashboard() {
    	DashboardController dashboard = load("/fxml/dashboard.fxml", DashboardController.class);
    	registerBean(DashboardController.class, dashboard);
        return dashboard;
    }

    private static MainLayoutController loadMainLayout() {
    	MainLayoutController mainLayout = load("/fxml/main-layout.fxml", MainLayoutController.class);
    	registerBean(MainLayoutController.class, mainLayout);
        return mainLayout;
    }

    
}
