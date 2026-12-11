package org.fmm.librosparroquiales.javafx.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.model.baptism.Mother;
import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.fmm.librosparroquiales.javafx.controller.person.PersonSearcherFragmentController;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Window;

class BaptismFormControllerTest extends FxTestSupport {

    @Test
    void startsOnCandidateStep() {
        BaptismFormController c = form();
        onFxThread(() -> {
            assertEquals(1, field(c, "pasoActual"));
            assertTrue(((javafx.scene.layout.VBox) field(c, "panelPaso1")).isVisible());
            assertFalse(((javafx.scene.layout.VBox) field(c, "panelPaso2")).isVisible());
            assertTrue(((Button) field(c, "btnAnterior")).isDisable());
            return null;
        });
    }

    @Test
    void doesNotGoBackBeforeFirstStep() {
        BaptismFormController c = form();
        onFxThread(() -> {
            c.irAlPasoAnterior(null);
            assertEquals(1, field(c, "pasoActual"));
            assertTrue(((javafx.scene.layout.VBox) field(c, "panelPaso1")).isVisible());
            return null;
        });
    }

    @Test
    void blocksProgressWhenCandidateNameIsMissing() {
        assertBlockedWhenRequiredCandidateFieldIsMissing("txtCanNombre", null);
    }

    @Test
    void blocksProgressWhenFirstSurnameIsMissing() {
        assertBlockedWhenRequiredCandidateFieldIsMissing("txtCanApellido1", null);
    }

    @Test
    void blocksProgressWhenBirthDateIsMissing() {
        assertBlockedWhenRequiredCandidateFieldIsMissing(null, null);
    }

    @Test
    void allowsProgressWhenOnlyRequiredCandidateDataIsProvided() {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.of(2020, 3, 4));
            c.irAlPasoSiguiente(null);
            assertEquals(2, field(c, "pasoActual"));
            assertTrue(((javafx.scene.layout.VBox) field(c, "panelPaso2")).isVisible());
            return null;
        });
    }

    @Test
    void doesNotRequireSexOrBirthLocationToSave() {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.of(2020, 3, 4));
            assertTrue((Boolean) invoke(c, "validateStepOne", new Class<?>[0]));
            assertFalse(((GenderEnum) ((org.fmm.librosparroquiales.javafx.controller.gender.GenderFragmentController)
                    field(c, "genderFragmentController")).getGender()) == GenderEnum.M);
            assertEquals("", ((TextField) field(c, "txtCanLugarNac")).getText());
            invoke(c, "mapearCamposAlBean", new Class<?>[0]);
            BaptismRequest request = (BaptismRequest) field(c, "baptismRequest");
            assertEquals("Candidato", request.getCandidate().getPersonData().getName());
            assertNull(request.getCandidate().getBirthLocation());
            return null;
        });
    }

    @Test
    void allowsParentsGodparentsAndGrandparentsToBeOmitted() {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.of(2020, 3, 4));
            invoke(c, "mapearCamposAlBean", new Class<?>[0]);
            BaptismRequest request = (BaptismRequest) field(c, "baptismRequest");
            assertNull(request.getFather());
            assertNull(request.getMother());
            assertNull(request.getGodFather());
            assertNull(request.getGodMother());
            assertNull(request.getFatherGrandFather());
            assertNull(request.getFatherGrandMother());
            assertNull(request.getMotherGrandFather());
            assertNull(request.getMotherGrandMother());
            return null;
        });
    }

    @Test
    void advancesAndReturnsBetweenSteps() {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.of(2020, 3, 4));
            c.irAlPasoSiguiente(null);
            c.irAlPasoSiguiente(null);
            assertEquals(3, field(c, "pasoActual"));
            c.irAlPasoAnterior(null);
            assertEquals(2, field(c, "pasoActual"));
            c.irAlPasoAnterior(null);
            assertEquals(1, field(c, "pasoActual"));
            return null;
        });
    }

    @Test
    void showsSaveActionOnFinalStep() {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.of(2020, 3, 4));
            c.irAlPasoSiguiente(null);
            c.irAlPasoSiguiente(null);
            c.irAlPasoSiguiente(null);
            assertEquals(4, field(c, "pasoActual"));
            assertEquals("Guardar Alta", ((Button) field(c, "btnSiguiente")).getText());
            assertFalse(((Button) field(c, "btnSiguiente")).isDisable());
            return null;
        });
    }

    @Test
    void allowsContinuingWhenCandidateIsAdultAccordingToCurrentDate() {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.now().minusYears(18).minusDays(1));
            assertEquals("Mayor de edad", ((Label) field(c, "lblBadgeEdad")).getText());
            c.irAlPasoSiguiente(null);
            assertEquals(2, field(c, "pasoActual"));
            return null;
        });
    }

    @Test
    void treatsCandidateAsAdultOnEighteenthBirthday() {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.now().minusYears(18));
            assertEquals("Mayor de edad", ((Label) field(c, "lblBadgeEdad")).getText());
            assertTrue((Boolean) field(c, "esMayorEdad"));
            return null;
        });
    }

    @Test
    @Disabled("Address unification currently overwrites the separate parent-address state; implement preserving individual addresses first")
    void usesFatherAddressWhenCommonAddressIsSelectedFromFather() {
        BaptismFormController c = form();
        onFxThread(() -> {
            Address fatherAddress = address("Padre");
            Address motherAddress = address("Madre");
            setField(c, "fatherAddress", fatherAddress);
            setField(c, "motherAddress", motherAddress);
            invoke(c, "unificarAddresses", new Class<?>[]{Address.class}, fatherAddress);
            assertSame(fatherAddress, c.getCommonAddress());
            assertSame(fatherAddress, field(c, "fatherAddress"));
            assertSame(motherAddress, field(c, "motherAddress"));
            return null;
        });
    }

    @Test
    @Disabled("Address unification currently overwrites the separate parent-address state; implement preserving individual addresses first")
    void usesMotherAddressWhenCommonAddressIsSelectedFromMother() {
        BaptismFormController c = form();
        onFxThread(() -> {
            Address fatherAddress = address("Padre");
            Address motherAddress = address("Madre");
            setField(c, "fatherAddress", fatherAddress);
            setField(c, "motherAddress", motherAddress);
            invoke(c, "unificarAddresses", new Class<?>[]{Address.class}, motherAddress);
            assertSame(motherAddress, c.getCommonAddress());
            assertSame(fatherAddress, field(c, "fatherAddress"));
            assertSame(motherAddress, field(c, "motherAddress"));
            return null;
        });
    }

    @Test
    @Disabled("Editing common-address mode currently mutates or drops the individual address state")
    void preservesIndividualAddressesWhileEditingCommonAddress() {
        BaptismFormController c = form();
        onFxThread(() -> {
            Address fatherAddress = address("Padre");
            Address motherAddress = address("Madre");
            setField(c, "fatherAddress", fatherAddress);
            setField(c, "motherAddress", motherAddress);
            invoke(c, "unificarAddresses", new Class<?>[]{Address.class}, address("Común"));
            assertSame(fatherAddress, field(c, "fatherAddress"));
            assertSame(motherAddress, field(c, "motherAddress"));
            return null;
        });
    }

    @Test
    @Disabled("Switching back to separate mode does not restore the individual address state yet")
    void restoresIndividualAddressesWhenSwitchingBackToSeparateAddresses() {
        BaptismFormController c = form();
        onFxThread(() -> {
            Address fatherAddress = address("Padre");
            Address motherAddress = address("Madre");
            setField(c, "fatherAddress", fatherAddress);
            setField(c, "motherAddress", motherAddress);
            invoke(c, "unificarAddresses", new Class<?>[]{Address.class}, address("Común"));
            invoke(c, "actionSeparateModelAddresses", new Class<?>[]{Address.class}, c.getCommonAddress());
            assertSame(fatherAddress, field(c, "fatherAddress"));
            assertSame(motherAddress, field(c, "motherAddress"));
            return null;
        });
    }

    @Test
    void persistsFinalAddressChoiceAndModeWhenSaving() {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.of(2020, 3, 4));
            Address common = address("Común");
            c.setCommonAddress(common);
            setField(c, "esMayorEdad", false);
            invoke(c, "mapearCamposAlBean", new Class<?>[0]);
            BaptismRequest request = (BaptismRequest) field(c, "baptismRequest");
            assertTrue(request.isCommonAddress());
            assertSame(common, request.getCandidate().getAddress());

            Father father = new Father();
            Mother mother = new Mother();
            Address fatherAddress = address("Padre");
            Address motherAddress = address("Madre");
            request.setFather(father);
            request.setMother(mother);
            invoke(c, "actionSeparateModelAddresses", new Class<?>[]{Address.class}, common);
            setField(c, "fatherAddress", fatherAddress);
            setField(c, "motherAddress", motherAddress);
            invoke(c, "mapearCamposAlBean", new Class<?>[0]);
            assertFalse(request.isCommonAddress());
            assertSame(fatherAddress, father.getAddress());
            assertSame(motherAddress, mother.getAddress());
            return null;
        });
    }

    @Test
    void mapsSelectedOrClearedFamilyMembersToBaptismRequest() {
        BaptismFormController c = form();
        onFxThread(() -> {
            Person godfather = person("Padrino", GenderEnum.M);
            Person godmother = person("Madrina", GenderEnum.F);
            PersonSearcherFragmentController godfatherFragment =
                    (PersonSearcherFragmentController) field(c, "godfatherPersonSearcherFragmentController");
            PersonSearcherFragmentController godmotherFragment =
                    (PersonSearcherFragmentController) field(c, "godmotherPersonSearcherFragmentController");
            godfatherFragment.fireEvent(new org.fmm.librosparroquiales.javafx.controller.person.PersonSelectedEvent(null, godfather, true, "GODFATHER"));
            godmotherFragment.fireEvent(new org.fmm.librosparroquiales.javafx.controller.person.PersonSelectedEvent(null, godmother, true, "GODMOTHER"));
            BaptismRequest request = (BaptismRequest) field(c, "baptismRequest");
            assertSame(godfather, request.getGodFather());
            assertSame(godmother, request.getGodMother());
            godfatherFragment.fireEvent(new org.fmm.librosparroquiales.javafx.controller.person.PersonSelectedEvent(godfather, null, true, "GODFATHER"));
            godmotherFragment.fireEvent(new org.fmm.librosparroquiales.javafx.controller.person.PersonSelectedEvent(godmother, null, true, "GODMOTHER"));
            assertNull(request.getGodFather());
            assertNull(request.getGodMother());
            return null;
        });
    }

    @Test
    void loadsExistingRequestForModification() {
        BaptismFormController c = form();
        Person candidatePerson = person("Lucía", GenderEnum.F);
        candidatePerson.setSurname1("García");
        candidatePerson.setSurname2("López");
        candidatePerson.setBirthday(LocalDate.of(2021, 5, 6));
        BaptismalCandidate candidate = new BaptismalCandidate();
        candidate.setPersonData(candidatePerson);
        candidate.setBirthLocation("Toledo");
        BaptismRequest request = new BaptismRequest(candidate);
        request.setAppointment(LocalDate.of(2024, 6, 7));

        onFxThread(() -> {
            c.cargarDatosParaModificar(request);
            assertEquals("Lucía", ((TextField) field(c, "txtCanNombre")).getText());
            assertEquals("García", ((TextField) field(c, "txtCanApellido1")).getText());
            assertEquals(LocalDate.of(2021, 5, 6), ((DatePicker) field(c, "dpCanFechaNac")).getValue());
            assertEquals("Toledo", ((TextField) field(c, "txtCanLugarNac")).getText());
            assertEquals(LocalDate.of(2024, 6, 7), ((DatePicker) field(c, "dpFechaCeleb")).getValue());
            return null;
        });
    }

    @Test
    void savesRequestWithOnlyRequiredCandidateData() {
        BaptismFormController controller = form();
//        BaptismFormController controller = spy(realController);
        
        // Así evitamos que se muestre el cuadro de diálogo que muestra el controller real.
        doNothing().when(controller).mostrarInformativa(any(), any());
        
        clearInvocations(baptismService);
        onFxThread(() -> {
            fillRequiredCandidate(controller, LocalDate.of(2020, 3, 4));
            for (int i = 0; i < 3; i++) controller.irAlPasoSiguiente(null);
            
            //closeAnyDialogAfterItOpens();
            controller.irAlPasoSiguiente(null);
            return null;
        });
        verify(baptismService).baptismRequestCreate(argThat(request ->
                request.getCandidate() != null
                && "Candidato".equals(request.getCandidate().getPersonData().getName())
                && "Prueba".equals(request.getCandidate().getPersonData().getSurname1())
                && LocalDate.of(2020, 3, 4).equals(request.getCandidate().getPersonData().getBirthday())
                && request.getFather() == null && request.getMother() == null));
    }

    @Test
    @Disabled("Step 4 validation currently does not validate required candidate data before saving")
    void doesNotCallSaveWhenRequiredCandidateDataIsMissing() {
        BaptismFormController c = form();
        clearInvocations(baptismService);
        onFxThread(() -> {
            setField(c, "pasoActual", 4);
            closeAnyDialogAfterItOpens();
            c.irAlPasoSiguiente(null);
            return null;
        });
        verify(baptismService, never()).baptismRequestCreate(org.mockito.ArgumentMatchers.any());
    }

    private static BaptismFormController form() {
    	/*
    	return load("/fxml/baptism-form.fxml", BaptismFormController.class);
    	*/
        BaptismFormController controller = spy(
        		load("/fxml/baptism-form.fxml", BaptismFormController.class));
        // Así evitamos que se muestre el cuadro de diálogo que muestra el controller real.
        doNothing().when(controller).mostrarInformativa(any(), any());
        doNothing().when(controller).mostrarAlerta(any(), any());
        

        return controller;
    }

    private static void fillRequiredCandidate(BaptismFormController c, LocalDate birthDate) {
        ((TextField) field(c, "txtCanNombre")).setText("Candidato");
        ((TextField) field(c, "txtCanApellido1")).setText("Prueba");
        ((DatePicker) field(c, "dpCanFechaNac")).setValue(birthDate);
    }

    private void assertBlockedWhenRequiredCandidateFieldIsMissing(String missingTextField, LocalDate ignored) {
        BaptismFormController c = form();
        onFxThread(() -> {
            fillRequiredCandidate(c, LocalDate.of(2020, 3, 4));
            if ("txtCanNombre".equals(missingTextField)) ((TextField) field(c, missingTextField)).clear();
            else if ("txtCanApellido1".equals(missingTextField)) ((TextField) field(c, missingTextField)).clear();
            else ((DatePicker) field(c, "dpCanFechaNac")).setValue(null);
            closeAnyDialogAfterItOpens();
            c.irAlPasoSiguiente(null);
            assertEquals(1, field(c, "pasoActual"));
            assertFalse((Boolean) invoke(c, "validarPaso", new Class<?>[]{int.class}, 1));
            return null;
        });
    }

    private static void closeAnyDialogAfterItOpens() {
//        Platform.runLater(() -> Window.getWindows().stream()
//                .filter(Window::isShowing)
//                .forEach(Window::hide));
        Platform.runLater(() -> new java.util.ArrayList<>(Window.getWindows()).stream()
                .filter(Window::isShowing)
                .forEach(Window::hide));
        
    }
    
    /**
     * Esta implementación crea un Timeline. 
     * Se crea un temporizador de JavaFX que revise cada 50ms durante un par de segundo y cierre cualquier diálogo 
     */
    private static void closeAnyDialogAfterItOpensV2() {
        javafx.animation.Timeline closer = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.millis(50), e -> {
                new java.util.ArrayList<>(Window.getWindows()).stream()
                        .filter(Window::isShowing)
                        .forEach(Window::hide);
            })
        );
        closer.setCycleCount(40); // Revisa durante 2 segundos (40 x 50ms)
        closer.play();
    }

    private static Person person(String name, GenderEnum sex) {
        Person p = new Person();
        p.setName(name);
        p.setSurname1("Prueba");
        p.setGender(sex);
        return p;
    }

    private static Address address(String street) {
        Address a = new Address();
        a.setStreetName(street);
        a.setStreetNumber("1");
        a.setCity("Madrid");
        a.setProvince("Madrid");
        a.setCountry("España");
        a.setPostalCode("28000");
        return a;
    }
}
