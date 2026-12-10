package org.fmm.librosparroquiales.javafx.controller.gender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Test;

class GenderFragmentControllerTest extends FxTestSupport {
	@Test
	void returnsMaleWhenMaleOptionIsSelected() {
		var c = load("/fxml/gender/gender-fragment.fxml", GenderFragmentController.class);
		onFxThread(() -> {
			c.setGender(GenderEnum.M);
			assertEquals(GenderEnum.M, c.getGender());
			return null;
		});
	}

	@Test
	void returnsFemaleWhenFemaleOptionIsSelected() {
		var c = load("/fxml/gender/gender-fragment.fxml", GenderFragmentController.class);
		onFxThread(() -> {
			c.setGender(GenderEnum.F);
			assertEquals(GenderEnum.F, c.getGender());
			return null;
		});
	}

	@Test
	void returnsNoGenderWhenNoOptionIsSelected() {
		var c = load("/fxml/gender/gender-fragment.fxml", GenderFragmentController.class);
		onFxThread(() -> {
			c.clear();
			assertEquals(GenderEnum.N, c.getGender());
			assertFalse(c.hasGender());
			return null;
		});
	}

	@Test
	void setsAndClearsSelectedSex() {
		var c = load("/fxml/gender/gender-fragment.fxml", GenderFragmentController.class);
		onFxThread(() -> {
			c.setGender(GenderEnum.F);
			assertTrue(c.isFemale());
			c.clear();
			assertFalse(c.hasGender());
			return null;
		});
	}
}
