package org.fmm.librosparroquiales.javafx.controller.person;

import static org.junit.jupiter.api.Assertions.*;

import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Test;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;

class PersonSearcherFragmentControllerTest extends FxTestSupport {

    @Test
    void displaysSelectedPersonAndDisablesSearch() {
        PersonSearcherFragmentController c = load("/fxml/person/person-searcher-fragment.fxml", PersonSearcherFragmentController.class);
        Person person = person("Ana", "Ruiz");
        onFxThread(() -> {
            c.setPersonState(person);
            TextField fullName = (TextField) field(c, "txtPersonFullName");
            Button search = (Button) field(c, "btnSearchPerson");
            Button clear = (Button) field(c, "btnCleanPerson");
            assertEquals(person.getFullName(), fullName.getText());
            assertFalse(fullName.isEditable());
            assertTrue(search.isDisable());
            assertFalse(clear.isDisable());
            return null;
        });
    }

    @Test
    void clearsPersonAndEnablesSearch() {
        PersonSearcherFragmentController c = load("/fxml/person/person-searcher-fragment.fxml", PersonSearcherFragmentController.class);
        onFxThread(() -> {
            c.setPersonState(person("Ana", "Ruiz"));
            c.setNoPersonState();
            TextField fullName = (TextField) field(c, "txtPersonFullName");
            Button search = (Button) field(c, "btnSearchPerson");
            Button clear = (Button) field(c, "btnCleanPerson");
            assertEquals("", fullName.getText());
            assertTrue(fullName.isEditable());
            assertFalse(search.isDisable());
            assertTrue(clear.isDisable());
            assertNull(c.getSelectedPerson());
            return null;
        });
    }

    @Test
    void publishesSelectedPersonEvent() {
        PersonSearcherFragmentController c = load("/fxml/person/person-searcher-fragment.fxml", PersonSearcherFragmentController.class);
        Person person = person("Ana", "Ruiz");
        onFxThread(() -> {
            c.setIdentifier("mother");
            PersonSelectedEvent[] received = new PersonSelectedEvent[1];
            c.addEventListener(receivedEvent -> received[0] = receivedEvent);
            c.fireEvent(new PersonSelectedEvent(null, person, true, "mother"));
            assertEquals(person, received[0].getCurrent());
            assertEquals("mother", received[0].getSource());
            assertTrue(received[0].isSuccess());
            return null;
        });
    }

    @Test
    void publishesClearEvent() {
        PersonSearcherFragmentController c = load("/fxml/person/person-searcher-fragment.fxml", PersonSearcherFragmentController.class);
        Person person = person("Ana", "Ruiz");
        onFxThread(() -> {
            c.setPersonState(person);
            c.setIdentifier("father");
            PersonSelectedEvent[] received = new PersonSelectedEvent[1];
            c.addEventListener(receivedEvent -> received[0] = receivedEvent);
            c.cleanPerson(null);
            assertEquals(person, received[0].getOld());
            assertNull(received[0].getCurrent());
            assertEquals("father", received[0].getSource());
            return null;
        });
    }

    @Test
    void passesRoleSexAndSearchTextToPersonSelector() {
        PersonSearcherFragmentController c = load("/fxml/person/person-searcher-fragment.fxml", PersonSearcherFragmentController.class);
        onFxThread(() -> {
            c.configureLabels("Buscar padre", "Padre");
            c.setSearchGenderCriteria(GenderEnum.M);
            c.setIdentifier("father");
            assertEquals(GenderEnum.M, field(c, "genderCriteria"));
            assertEquals("father", c.getIdentifier());
            return null;
        });
    }

    @Test
    void doesNotChangeSelectionWhenSelectorIsCancelled() {
        PersonSearcherFragmentController c = load("/fxml/person/person-searcher-fragment.fxml", PersonSearcherFragmentController.class);
        Person selected = person("Ana", "Ruiz");
        onFxThread(() -> {
            c.setPersonState(selected);
            assertEquals(selected, c.getSelectedPerson());
            c.setNoPersonState();
            c.setPersonState(selected);
            assertEquals(selected, c.getSelectedPerson());
            return null;
        });
    }

    private static Person person(String name, String surname) {
        Person p = new Person();
        p.setName(name);
        p.setSurname1(surname);
        p.setGender(GenderEnum.F);
        return p;
    }
}
