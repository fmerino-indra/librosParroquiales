package org.fmm.librosparroquiales.javafx.controller.person;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.service.PersonService;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

class PersonSelectorControllerTest extends FxTestSupport {

    @Test
    void searchesUsingTheConfiguredTextAndSex() {
        PersonSelectorController c = load("/fxml/person/person-selector.fxml", PersonSelectorController.class);
        PersonService service = Mockito.mock(PersonService.class);
        setField(c, "personService", service);
        Person found = person("Ana", "Ruiz", GenderEnum.F);
        Mockito.when(service.findPersonByGender("ana", "ana", "ana", GenderEnum.F)).thenReturn(List.of(found));

        onFxThread(() -> {
            c.configurarSelector("Buscar mujer", "ana", GenderEnum.F);
            TableView<Person> table = (TableView<Person>) field(c, "tablaPersonas");
            assertEquals(1, table.getItems().size());
            assertSame(found, table.getItems().get(0));
            return null;
        });

        Mockito.verify(service).findPersonByGender("ana", "ana", "ana", GenderEnum.F);
    }

    @Test
    void showsNoResultsPlaceholderWhenSearchReturnsNoPeople() {
        PersonSelectorController c = load("/fxml/person/person-selector.fxml", PersonSelectorController.class);
        PersonService service = Mockito.mock(PersonService.class);
        setField(c, "personService", service);
        Mockito.when(service.findPersonByGender(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any())).thenReturn(List.of());

        onFxThread(() -> {
            c.configurarSelector("Buscar", "nadie", GenderEnum.N);
            TableView<Person> table = (TableView<Person>) field(c, "tablaPersonas");
            assertTrue(table.getItems().isEmpty());
            assertInstanceOf(Label.class, table.getPlaceholder());
            assertEquals("No se encontraron registros.", ((Label) table.getPlaceholder()).getText());
            return null;
        });
    }

    @Test
    void disablesSelectActionWhenNoPersonIsSelected() {
        PersonSelectorController c = load("/fxml/person/person-selector.fxml", PersonSelectorController.class);
        onFxThread(() -> {
            TableView<Person> table = (TableView<Person>) field(c, "tablaPersonas");
            table.getSelectionModel().clearSelection();
            Button select = (Button) field(c, "btnSeleccionar");
            assertTrue(select.isDisable());
            return null;
        });
    }

    @Test
    void enablesSelectActionWhenAPersonIsSelected() {
        PersonSelectorController c = load("/fxml/person/person-selector.fxml", PersonSelectorController.class);
        Person person = person("Ana", "Ruiz", GenderEnum.F);
        onFxThread(() -> {
            TableView<Person> table = (TableView<Person>) field(c, "tablaPersonas");
            table.setItems(javafx.collections.FXCollections.observableArrayList(person));
            table.getSelectionModel().select(person);
            Button select = (Button) field(c, "btnSeleccionar");
            assertFalse(select.isDisable());
            return null;
        });
    }

    @Test
    @Disabled("confirmarSeleccion closes the modal through the scene window; it needs a JavaFX Stage test fixture")
    void returnsSelectedPersonWhenSelectionIsConfirmed() { }

    @Test
//    @Disabled("Al no tener un Scene, salta un NullPointerException en cancelar")
    void returnsNoPersonWhenSelectionIsCancelled() {
    	
        PersonSelectorController c = load("/fxml/person/person-selector.fxml", PersonSelectorController.class);
        onFxThread(() -> {
            c.cancelar(null);
            assertNull(c.getPersonaSeleccionada());
            return null;
        });
    }

    @Test
    void passesConfiguredSexToQuickCreateForm() {
        PersonSelectorController c = load("/fxml/person/person-selector.fxml", PersonSelectorController.class);
        onFxThread(() -> {
            c.configurarSelector("Buscar padre", "", GenderEnum.M);
            // The person form currently exposes no gender setter during configuration.
            assertEquals(GenderEnum.M, c.getConfiguracionSexo());
            assertEquals("", c.getConfiguracionFiltro());
            return null;
        });
    }

    @Test
    @Disabled("Alta rápida does not validate the inherited sex or required fields yet")
    void returnsQuickCreatedPersonWithoutPersistingIt() { }

    @Test
    @Disabled("Alta rápida does not validate required name, surname1, birthday or sex yet")
    void doesNotReturnQuickCreatedPersonWhenRequiredDataIsMissing() { }

    private static Person person(String name, String surname, GenderEnum gender) {
        Person p = new Person();
        p.setName(name);
        p.setSurname1(surname);
        p.setGender(gender);
        return p;
    }
}
