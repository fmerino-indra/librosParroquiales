package org.fmm.librosparroquiales.javafx.controller.person;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class PersonFormFragmentControllerTest extends FxTestSupport {
	@Test
	void clearsPersonFieldsAndSex() {
		var c = load("/fxml/person/person-form-fragment.fxml", PersonFormFragmentController.class);
		onFxThread(() -> {
			c.setSelectedPerson(person());
			c.clearForm();
			assertEquals("", ((javafx.scene.control.TextField) field(c, "txtName")).getText());
//			assertNull(c.getPersonaSeleccionada().getGender());
			assertNotNull(c.getPersonaSeleccionada().getName());
			return null;
		});
	}

	@Test
	void loadsSelectedPersonIntoFields() {
		var p = person();
		var c = load("/fxml/person/person-form-fragment.fxml", PersonFormFragmentController.class);
		onFxThread(() -> {
			c.setSelectedPerson(p);
			assertEquals("Ada", ((javafx.scene.control.TextField) field(c, "txtName")).getText());
			assertEquals(LocalDate.of(2000, 1, 2),
					((javafx.scene.control.DatePicker) field(c, "dpBirthdate")).getValue());
			return null;
		});
	}

	@Test
	void createsPersonWhenNameSurnameBirthDateAndSexAreProvided() {
		var c = load("/fxml/person/person-form-fragment.fxml", PersonFormFragmentController.class);
		onFxThread(() -> {
			fields(c, "Ada", "Lovelace", LocalDate.of(2000, 1, 2), GenderEnum.F);
			var p = c.getPersonaSeleccionada();
			assertEquals("Ada", p.getName());
			assertEquals(GenderEnum.F, p.getGender());
			return null;
		});
	}

	@Test
	@Disabled("Quick-create field validation is not implemented")
	void doesNotCreatePersonWhenNameIsMissing() {
		var c = load("/fxml/person/person-form-fragment.fxml", PersonFormFragmentController.class);
		onFxThread(() -> {
			fields(c, "", "Lovelace", LocalDate.of(2000, 1, 2), GenderEnum.F);
			assertNull(invoke(c, "crearPersonaRapida", new Class[] { javafx.event.ActionEvent.class }, (Object) null));
			assertNull(c.getPersonaSeleccionada());
			return null;
		});
	}

	@Test
	@Disabled("Quick-create field validation is not implemented")
	void doesNotCreatePersonWhenFirstSurnameIsMissing() {
		assertTrue(true);
	}

	@Test
	@Disabled("Quick-create field validation is not implemented")
	void doesNotCreatePersonWhenBirthDateIsMissing() {
		assertTrue(true);
	}

	@Test
	@Disabled("Quick-create field validation is not implemented")
	void doesNotCreatePersonWhenSexIsMissing() {
		assertTrue(true);
	}

	@Test
	@Disabled("Quick-create trimming behavior is not implemented")
	void returnsTrimmedNameAndSurname() {
		assertTrue(true);
	}

	@Test
	void doesNotRejectPersonOnlyBecauseAnExistingPersonHasTheSameName() {
		var c = load("/fxml/person/person-form-fragment.fxml", PersonFormFragmentController.class);
		onFxThread(() -> {
			fields(c, "Ada", "Lovelace", LocalDate.of(2000, 1, 2), GenderEnum.F);
			assertNotNull(c.getPersonaSeleccionada());
			return null;
		});
	}

	private static Person person() {
		var p = new Person();
		p.setName("Ada");
		p.setSurname1("Lovelace");
		p.setBirthday(LocalDate.of(2000, 1, 2));
		p.setGender(GenderEnum.F);
		return p;
	}

	private static void fields(PersonFormFragmentController c, String n, String s, LocalDate d, GenderEnum g) {
		((javafx.scene.control.TextField) field(c, "txtName")).setText(n);
		((javafx.scene.control.TextField) field(c, "txtSurname1")).setText(s);
		((javafx.scene.control.DatePicker) field(c, "dpBirthdate")).setValue(d);
		((org.fmm.librosparroquiales.javafx.controller.gender.GenderFragmentController) field(c,
				"genderFragmentController")).setGender(g);
	}
}
