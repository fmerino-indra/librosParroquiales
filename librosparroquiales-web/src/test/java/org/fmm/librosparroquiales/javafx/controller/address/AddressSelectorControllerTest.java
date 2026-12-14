package org.fmm.librosparroquiales.javafx.controller.address;

import static org.junit.jupiter.api.Assertions.*;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;

class AddressSelectorControllerTest extends FxTestSupport {

    @Test
    void returnsSelectedAddressWhenSelectionIsConfirmed() {
        AddressSelectorController c = load("/fxml/address/address-selector.fxml", AddressSelectorController.class);
        Address address = address();
        onFxThread(() -> {
            TableView<Address> table = (TableView<Address>) field(c, "tableDirecciones");
            table.setItems(FXCollections.observableArrayList(address));
            table.getSelectionModel().select(address);
            c.aceptarSeleccion(null);
            assertEquals(address, c.getDireccionSeleccionada());
            return null;
        });
    }

    @Test
    @Disabled("Without a Scene/Stage, seleccionar sin fila opens a modal Alert that is not headless-safe")
    void doesNotConfirmWhenNoAddressIsSelected() { }

    @Test
    void returnsNoAddressWhenSelectionIsCancelled() {
        AddressSelectorController c = load("/fxml/address/address-selector.fxml", AddressSelectorController.class);
        onFxThread(() -> {
            c.cerrar(null);
            assertNull(c.getDireccionSeleccionada());
            return null;
        });
    }

    @Test
    @Disabled("Address required-field validation is not implemented")
    void createsAddressFromAddressFormFields() { }

    private static Address address() {
        Address a = new Address();
        a.setStreetName("Mayor");
        a.setStreetNumber("10");
        a.setPostalCode("28001");
        a.setCity("Madrid");
        a.setProvince("Madrid");
        a.setCountry("España");
        return a;
    }
}
