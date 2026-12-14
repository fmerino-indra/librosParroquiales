package org.fmm.librosparroquiales.javafx;

import static org.junit.jupiter.api.Assertions.*;
import org.fmm.librosparroquiales.javafx.controller.*;
import org.fmm.librosparroquiales.javafx.controller.address.AddressSelectorController;
import org.fmm.librosparroquiales.javafx.controller.person.PersonSelectorController;
import org.junit.jupiter.api.Test;

class FxmlViewsIntegrationTest extends FxTestSupport {
	@Test
	void loadsMainLayoutAndInjectsController() {
		assertNotNull(load("/fxml/main-layout.fxml", MainLayoutController.class));
	}

	@Test
	void loadsDashboardAndInjectsController() {
		assertNotNull(load("/fxml/dashboard.fxml", DashboardController.class));
	}

	@Test
	void loadsBaptismFormAndItsFragments() {
		assertNotNull(load("/fxml/baptism-form.fxml", BaptismFormController.class));
	}

	@Test
	void loadsPersonSelectorAndItsQuickCreateForm() {
		assertNotNull(load("/fxml/person/person-selector.fxml", PersonSelectorController.class));
	}

	@Test
	void loadsAddressSelectorAndItsAddressForm() {
		assertNotNull(load("/fxml/address/address-selector.fxml", AddressSelectorController.class));
	}

	@Test
	void loadsParentForm() {
		assertNotNull(load("/fxml/parent-form.fxml", ParentFormController.class));
	}
}
