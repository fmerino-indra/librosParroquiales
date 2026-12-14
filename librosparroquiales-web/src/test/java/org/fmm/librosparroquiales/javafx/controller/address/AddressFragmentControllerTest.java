package org.fmm.librosparroquiales.javafx.controller.address;

import static org.junit.jupiter.api.Assertions.*;
import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import javafx.scene.control.TextField;

class AddressFragmentControllerTest extends FxTestSupport {
	@Test
	void mapsAddressFieldsToAddress() {
		var c = load("/fxml/address/address-form-fragment.fxml", AddressFragmentController.class);
		onFxThread(() -> {
			fill(c);
			Address a = c.getOrCreateAddress();
			assertEquals("Main", a.getStreetName());
			assertEquals("Madrid", a.getCity());
			return null;
		});
	}

	@Test
	void trimsAddressTextFields() {
		var c = load("/fxml/address/address-form-fragment.fxml", AddressFragmentController.class);
		onFxThread(() -> {
			fill(c);
			((TextField) field(c, "txtAddCalle")).setText(" Main ");
			assertEquals("Main", c.getOrCreateAddress().getStreetName());
			return null;
		});
	}

	@Test
	void displaysExistingAddress() {
		var c = load("/fxml/address/address-form-fragment.fxml", AddressFragmentController.class);
		var a = address();
		onFxThread(() -> {
			c.displayAddress(a);
			assertEquals("Main", ((TextField) field(c, "txtAddCalle")).getText());
			return null;
		});
	}

	@Test
	void clearsFieldsWhenAddressIsCleared() {
		var c = load("/fxml/address/address-form-fragment.fxml", AddressFragmentController.class);
		onFxThread(() -> {
			c.displayAddress(address());
			c.limpiarCampos();
			assertEquals("", ((TextField) field(c, "txtAddCalle")).getText());
			return null;
		});
	}

	@Test
	@Disabled("Address required-field validation is not implemented")
	void requiresStreetNumberPostalCodeCityProvinceAndCountryWhenCreatingAddress() {
		assertTrue(true);
	}

	private static Address address() {
		var a = new Address();
		a.setStreetName("Main");
		a.setStreetNumber("1");
		a.setPostalCode("28000");
		a.setCity("Madrid");
		a.setProvince("Madrid");
		a.setCountry("España");
		return a;
	}

	private static void fill(AddressFragmentController c) {
		String[][] fs = { { "txtAddCalle", "Main" }, { "txtAddNumero", "1" }, { "txtAddCodigoPostal", "28000" },
				{ "txtAddPoblacion", "Madrid" }, { "txtAddProvincia", "Madrid" }, { "txtAddPais", "España" } };
		for (var f : fs)
			((TextField) field(c, f[0])).setText(f[1]);
	}
}
