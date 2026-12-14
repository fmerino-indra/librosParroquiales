package org.fmm.librosparroquiales.javafx.controller.address;

import static org.junit.jupiter.api.Assertions.*;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Test;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;

class AddressShortFragmentControllerTest extends FxTestSupport {

    @Test
    void displaysSelectedAddressAndDisablesSearch() {
        AddressShortFragmentController c = load("/fxml/address/address-short-form-fragment.fxml", AddressShortFragmentController.class);
        Address address = address();
        onFxThread(() -> {
            c.setSelectedAddress(address);
            TextField id = (TextField) field(c, "txtAddressId");
            TextField line1 = (TextField) field(c, "txtShortAddress1");
            TextField line2 = (TextField) field(c, "txtShortAddress2");
            Button search = (Button) field(c, "btnSearch");
            Button clear = (Button) field(c, "btnClean");
            assertEquals(address.getFullAddress1(), line1.getText());
            assertEquals(address.getFullAddress2(), line2.getText());
            assertTrue(search.isDisable());
            assertFalse(clear.isDisable());
            assertFalse(id.isEditable());
            return null;
        });
    }

    @Test
    void clearsSelectedAddressAndEnablesSearch() {
        AddressShortFragmentController c = load("/fxml/address/address-short-form-fragment.fxml", AddressShortFragmentController.class);
        onFxThread(() -> {
            c.setSelectedAddress(address());
            c.cleanAddress(null);
            TextField line1 = (TextField) field(c, "txtShortAddress1");
            TextField line2 = (TextField) field(c, "txtShortAddress2");
            Button search = (Button) field(c, "btnSearch");
            Button clear = (Button) field(c, "btnClean");
            assertEquals("", line1.getText());
            assertEquals("", line2.getText());
            assertFalse(search.isDisable());
            assertTrue(clear.isDisable());
            assertNull(c.getSelectedAddress());
            return null;
        });
    }

    @Test
    void publishesAddressSelectedEvent() {
        AddressShortFragmentController c = load("/fxml/address/address-short-form-fragment.fxml", AddressShortFragmentController.class);
        Address address = address();
        onFxThread(() -> {
            c.setIdentifier("father");
            AddressSelectedEvent[] received = new AddressSelectedEvent[1];
            c.addEventListener(receivedEvent -> received[0] = receivedEvent);
            c.fireEvent(new AddressSelectedEvent(null, address, true, "father"));
            assertEquals(address, received[0].getCurrent());
            assertEquals("father", received[0].getSource());
            assertTrue(received[0].isSuccess());
            return null;
        });
    }

    @Test
    void publishesAddressClearedEvent() {
        AddressShortFragmentController c = load("/fxml/address/address-short-form-fragment.fxml", AddressShortFragmentController.class);
        Address address = address();
        onFxThread(() -> {
            c.setSelectedAddress(address);
            c.setIdentifier("mother");
            AddressSelectedEvent[] received = new AddressSelectedEvent[1];
            c.addEventListener(receivedEvent -> received[0] = receivedEvent);
            c.cleanAddress(null);
            assertEquals(address, received[0].getOld());
            assertNull(received[0].getCurrent());
            assertEquals("mother", received[0].getSource());
            return null;
        });
    }

    private static Address address() {
        Address a = new Address();
        a.setId(7);
        a.setStreetName("Mayor");
        a.setStreetNumber("10");
        a.setFloor("2");
        a.setDoor("A");
        a.setPostalCode("28001");
        a.setCity("Madrid");
        a.setProvince("Madrid");
        a.setCountry("España");
        return a;
    }
}
