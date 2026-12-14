package org.fmm.librosparroquiales.javafx.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Test;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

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
        MainLayoutController controller = load("/fxml/main-layout.fxml", MainLayoutController.class);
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
}
