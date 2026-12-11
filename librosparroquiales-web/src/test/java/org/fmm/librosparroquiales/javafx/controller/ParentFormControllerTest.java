package org.fmm.librosparroquiales.javafx.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.Relative;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.model.baptism.GrandFather;
import org.fmm.librosparroquiales.common.model.baptism.GrandMother;
import org.fmm.librosparroquiales.common.model.baptism.Mother;
import org.fmm.librosparroquiales.common.util.enums.BaptismRelativeEnum;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Test;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;

class ParentFormControllerTest extends FxTestSupport {

    @Test
    void loadsPersonAndFatherRole() {
        assertRole(BaptismRelativeEnum.FATHER, Father.class, "Datos adicionales del Padre");
    }

    @Test
    void loadsPersonAndMotherRole() {
        assertRole(BaptismRelativeEnum.MOTHER, Mother.class, "Datos adicionales de la Madre");
    }

    @Test
    void loadsPersonAndGrandfatherRole() {
        assertRole(BaptismRelativeEnum.GRANDFATHER, GrandFather.class, "Datos adicionales de la Abuela");
    }

    @Test
    void loadsPersonAndGrandmotherRole() {
        assertRole(BaptismRelativeEnum.GRANDMOTHER, GrandMother.class, "Datos adicionales del Abuelo");
    }

    @Test
    void mapsNifAndBirthLocationOnSave() {
        ParentFormController controller = form();
        Person person = person();
        onFxThread(() -> {
            controller.loadPersonAndRole(person, BaptismRelativeEnum.FATHER);
            ((TextField) field(controller, "txtNif")).setText("  12345678X  ");
            ((TextField) field(controller, "txtBirthLocation")).setText("  Madrid  ");

            controller.guardar(null);

            Relative result = controller.getRelative();
            assertNotNull(result);
            assertSame(person, result.getPersonData());
            assertEquals("12345678X", result.getNif());
            assertEquals("Madrid", result.getBirthLocation());
            assertTrue(controller.isGuardado());
            return null;
        });
    }

    @Test
    void cancelsAndReturnsNoRelative() {
        ParentFormController controller = form();
        onFxThread(() -> {
            controller.loadPersonAndRole(person(), BaptismRelativeEnum.MOTHER);
            controller.cancelar(null);

            assertFalse(controller.isGuardado());
            assertNull(controller.getRelative());
            return null;
        });
    }

    private static void assertRole(BaptismRelativeEnum role, Class<? extends Relative> expectedType, String expectedTitle) {
        ParentFormController controller = form();
        Person person = person();
        onFxThread(() -> {
            controller.loadPersonAndRole(person, role);

            assertInstanceOf(expectedType, controller.getRelative());
            assertSame(person, controller.getRelative().getPersonData());
            assertEquals("María Elena García López", ((Label) field(controller, "lblNombrePersonaCompleto")).getText());
            //assertEquals(expectedTitle, ((Label) field(controller, "lblTituloFormulario")).getText());
            return null;
        });
    }

    private static ParentFormController form() {
        return load("/fxml/parent-form.fxml", ParentFormController.class);
    }

    private static Person person() {
        Person person = new Person();
        person.setName("María Elena");
        person.setSurname1("García");
        person.setSurname2("López");
        return person;
    }
}
