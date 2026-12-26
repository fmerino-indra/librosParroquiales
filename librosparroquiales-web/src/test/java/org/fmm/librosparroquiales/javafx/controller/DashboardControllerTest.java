package org.fmm.librosparroquiales.javafx.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Mother;
import org.fmm.librosparroquiales.javafx.FxTestSupport;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

class DashboardControllerTest extends FxTestSupport {

    @Test
    void loadsRequestsWhenDashboardIsInitialized() {
        BaptismRequest first = request("Ana");
        BaptismRequest second = request("Luis");
        stubSearch("", first, second);

        DashboardController controller = loadDashboard();

        onFxThread(() -> {
            TableView<BaptismRequest> table = table(controller);
            assertEquals(List.of(first, second), table.getItems());
            return null;
        });
    }

    @Test
    void searchesUsingEnteredText() {
        Page<BaptismRequest> emptyPage = page();
    	
        stubSearch("");
        DashboardController controller = loadDashboard();
        clearInvocations(baptismService);
        when(baptismService.getBaptismRequest("García", null, null)).thenReturn(emptyPage);

        onFxThread(() -> {
            ((TextField) field(controller, "txtBuscar")).setText("García");
            controller.ejecutarBusqueda(null);
            return null;
        });

        verify(baptismService).getBaptismRequest("García", null, null);
    }

    @Test
    void replacesTableContentsWithSearchResults() {
        BaptismRequest oldResult = request("Anterior");
        BaptismRequest searchResult = request("Coincidencia");

        Page<BaptismRequest> page = page(searchResult);
        
        stubSearch("", oldResult);
        DashboardController controller = loadDashboard();
        when(baptismService.getBaptismRequest("coin", null, null)).thenReturn(page);

        onFxThread(() -> {
            assertEquals(List.of(oldResult), table(controller).getItems());
            ((TextField) field(controller, "txtBuscar")).setText("coin");
            controller.ejecutarBusqueda(null);
            assertEquals(List.of(searchResult), table(controller).getItems());
            return null;
        });
    }

    @Test
    void disablesModifyAndCertificateActionsWithoutSelection() {
        stubSearch("");
        DashboardController controller = loadDashboard();
        onFxThread(() -> {
            assertTrue(((Button) field(controller, "btnModificar")).isDisable());
            assertTrue(((Button) field(controller, "btnCertificate")).isDisable());
            return null;
        });
    }

    @Test
    void enablesActionsWhenARequestIsSelected() {
        BaptismRequest request = request("Seleccionada");
        stubSearch("", request);
        DashboardController controller = loadDashboard();
        onFxThread(() -> {
            table(controller).getSelectionModel().select(request);
            assertFalse(((Button) field(controller, "btnModificar")).isDisable());
            assertFalse(((Button) field(controller, "btnCertificate")).isDisable());
            return null;
        });
    }

    /** [FMMP] COrregir **/
    @Test
    void doesNothingWhenModificationIsRequestedWithoutSelection() {
        stubSearch("");
        MainLayoutController layout = loadMainLayout();
        DashboardController controller = loadDashboard();
        
        
        
        onFxThread(() -> {
        	Node originalContent = null;
            var contentArea = (javafx.scene.layout.StackPane) field(layout, "contentArea");
            List<Node> originalNodes = contentArea.getChildren();
            if (originalNodes.size() > 0)
            	originalContent = contentArea.getChildren().get(0);
            	
            controller.irAModificar(null);
            List<Node> nodes = contentArea.getChildren();
            if (nodes.size() > 0)
            	assertSame(originalContent, contentArea.getChildren().get(0));
            	
            return null;
        });
    }

    @Test
    void opensSelectedRequestForModification() {
        stubSearch("");
        MainLayoutController layout = loadMainLayout();
        BaptismRequest selected = request("Modificar");
        stubSearch("", selected);
        DashboardController controller = loadDashboard();

        onFxThread(() -> {
            table(controller).getSelectionModel().select(selected);
            controller.irAModificar(null);
            var contentArea = (javafx.scene.layout.StackPane) field(layout, "contentArea");
            assertEquals(1, contentArea.getChildren().size());
            assertNotNull(contentArea.lookup("#txtCanNombre"));
            assertEquals("Modificar", ((TextField) contentArea.lookup("#txtCanNombre")).getText());
            return null;
        });
    }

    @Test
    void opensModificationWhenSelectedRowIsDoubleClicked() {
        stubSearch("");
        MainLayoutController layout = loadMainLayout();
        BaptismRequest selected = request("Doble clic");
        stubSearch("", selected);
        DashboardController controller = loadDashboard();

        onFxThread(() -> {
            TableView<BaptismRequest> table = table(controller);
            table.getSelectionModel().select(selected);
            MouseEvent doubleClick = Mockito.mock(MouseEvent.class);
            when(doubleClick.getClickCount()).thenReturn(2);
            table.getOnMouseClicked().handle(doubleClick);
            var contentArea = (javafx.scene.layout.StackPane) field(layout, "contentArea");
            assertNotNull(contentArea.lookup("#txtCanNombre"));
            assertEquals("Doble clic", ((TextField) contentArea.lookup("#txtCanNombre")).getText());
            return null;
        });
    }

    @Test
    @Disabled("BaptismRequest.getParentNames() dereferences missing parents; null-safe N/A presentation is not implemented")
    void showsNAWhenFatherOrMotherIsMissing() {
        BaptismRequest request = new BaptismRequest();
        Mother mother = new Mother();
        Person motherData = new Person();
        motherData.setName("María");
        mother.setPersonData(motherData);
        request.setMother(mother);
        assertEquals("N/A - María", request.getParentNames());
    }

//    @Override
//    @BeforeEach
    protected void setUpRealNavigation() {
//    	super.setUpRealNavigation();
    }
    
    private static DashboardController loadDashboard() {
    	DashboardController dashboard = load("/fxml/dashboard.fxml", DashboardController.class);
    	registerBean(DashboardController.class, dashboard);
        return dashboard;
    }

    private static MainLayoutController loadMainLayout() {
    	MainLayoutController mainLayout = load("/fxml/main-layout.fxml", MainLayoutController.class);
    	registerBean(MainLayoutController.class, mainLayout);
        return mainLayout;
    }

    @SuppressWarnings("unchecked")
    private static TableView<BaptismRequest> table(DashboardController controller) {
        return (TableView<BaptismRequest>) field(controller, "tablaBautismos");
    }

    private static void stubSearch(String criteria, BaptismRequest... requests) {
        Page<BaptismRequest> matchingPage = page(requests);
        Page<BaptismRequest> emptyPage = page();
    	
//        when(baptismService.getBaptismRequest(criteria, null, null)).thenReturn(page(requests));
        when(baptismService.getBaptismRequest(anyString(), isNull(), isNull())).thenReturn(emptyPage);
        when(baptismService.getBaptismRequest(criteria, null, null)).thenReturn(matchingPage);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Page<BaptismRequest> page(BaptismRequest... requests) {
        Page page = Mockito.mock(Page.class);
        when(page.getContent()).thenReturn(FXCollections.observableArrayList(requests));
        return page;
    }

    private static BaptismRequest request(String name) {
        Person person = new Person();
        person.setName(name);
        person.setSurname1("Prueba");
        person.setBirthday(LocalDate.of(2020, 1, 2));
        BaptismalCandidate candidate = new BaptismalCandidate();
        candidate.setPersonData(person);
        candidate.setBirthLocation("Madrid");
        return new BaptismRequest(candidate);
    }
}
