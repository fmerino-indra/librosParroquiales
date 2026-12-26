package org.fmm.librosparroquiales.javafx.controller;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

import org.fmm.librosparroquiales.common.model.Address;
import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.model.BaptismalCandidate;
import org.fmm.librosparroquiales.common.model.Person;
import org.fmm.librosparroquiales.common.model.baptism.Father;
import org.fmm.librosparroquiales.common.model.baptism.GrandFather;
import org.fmm.librosparroquiales.common.model.baptism.GrandMother;
import org.fmm.librosparroquiales.common.model.baptism.Mother;
import org.fmm.librosparroquiales.common.service.BaptismRequestService;
import org.fmm.librosparroquiales.javafx.SpringFxmlLoader;
import org.fmm.librosparroquiales.javafx.controller.gender.GenderFragmentController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javafx.collections.ObservableMap;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

@Component
public class BaptismCertificateController extends AbstractFxController {

	@FXML private Label lblBadgeEdad;
    @FXML private VBox generarCertificado;
    @FXML private Button btnCancelar, btnGenerar;
    
    @FXML private TextField txtCandidato, txtSexo, txtEdad, txtEdadBautismo;
    @FXML private GenderFragmentController genderFragmentController;

    @FXML private TextField txtPadre, txtMadre;
    
    @FXML private TextField txtAbueloPadre,txtAbuelaPadre,txtAbueloMadre,txtAbuelaMadre;    
    @FXML private TextField txtPadrino, txtMadrina;
    @FXML private GridPane bloqueCondicional;
    @FXML private VBox rootMain;

    private boolean readOnly=true;
    
	private BaptismRequest baptismRequest;
	
    private BaptismalCandidate candidate = null;
    private Father father = null;
    private Mother mother = null;
    private Person godfather = null;
    private Person godmother = null;
    
    private GrandFather fatherGrandFather = null;
    private GrandMother fatherGrandMother = null;
    private GrandFather motherGrandFather = null;
    private GrandMother motherGrandMother = null;

    // Instancias de datos retenidas en el formulario principal
    private Address candidateAddress;
    private Address commonAddress;
    private Address fatherAddress;
    private Address motherAddress;
	
    
    private Person celebrant;

    private boolean esMayorEdad = true;
    private boolean esDireccionCommun = true;
    
    @Autowired
	private BaptismRequestService baptismRequestService;
	
	public BaptismCertificateController(ApplicationContext springContext, SpringFxmlLoader fxmlLoader) {
		super(springContext, fxmlLoader);
		// TODO Auto-generated constructor stub
	}

    @FXML
    void cancelar(ActionEvent event) {
    	
    }

    @FXML
    void generar(ActionEvent event) {
    	generateCertificate();
    }

    @FXML
    public void initialize() {
//    	this.getBaptismRequestServiceBean();    	
    	
    	ObservableMap<Object, Object> properties = rootMain.getProperties();
    	Boolean aux = (Boolean)rootMain.getProperties().get("readOnly");
    	
		this.setReadOnly(aux);
    }    	
    
	public void cargarDatosParaModificar(BaptismRequest seleccionado) {
			if (seleccionado == null)
				return;
			this.baptismRequest = seleccionado;
			
			candidate = seleccionado.getCandidate();
			father = seleccionado.getFather();
			mother = seleccionado.getMother();
			fatherGrandFather = seleccionado.getFatherGrandFather();
			fatherGrandMother = seleccionado.getFatherGrandMother();
			motherGrandFather = seleccionado.getMotherGrandFather();
			motherGrandMother = seleccionado.getMotherGrandMother();
			godfather = seleccionado.getGodFather();
			godmother = seleccionado.getGodMother();
			celebrant = seleccionado.getMinister();
			
	//		Address commonAddress = null;
	//		Address fatherAddress = null;
	//		Address motherAddress = null;
					
			// Poblar los controles visuales con el estado actual del objeto
			if (candidate != null) { 
				if (candidate.getPersonData() != null) {
					var pd = seleccionado.getCandidate().getPersonData();
					txtCandidato.setText(pd.getFullName());
					txtSexo.setText(candidate.getPersonData().getGender().getDescription());
					txtEdad.setText(pd.calcEdad().toString());
					if (baptismRequest.getAppointment() != null)
						txtEdadBautismo.setText(Person.calcEdad(candidate.getBirthday(), baptismRequest.getAppointment()).toString());
//					genderFragmentController.setGender(candidate.getPersonData().getGender());
				}
				
			} // can != null
			
			if (!Person.isAdultToday(candidate.getBirthday())) {
				if (father != null) {
					txtPadre.setText(father.getFullName());
				}
				if (mother != null) {
					txtMadre.setText(mother.getFullName());
				}
				if (fatherGrandFather != null)
					txtAbueloPadre.setText(fatherGrandFather.getFullName());
				if (fatherGrandMother != null)
					txtAbuelaPadre.setText(fatherGrandMother.getFullName());
				if (motherGrandFather != null)
					txtAbueloMadre.setText(motherGrandFather.getFullName());
				if (motherGrandMother != null)
					txtAbuelaMadre.setText(motherGrandMother.getFullName());
			}
			
			if (godfather != null) {
				txtPadrino.setText(godfather.getFullName());
			}
			if (godmother != null) {
				txtMadrina.setText(godmother.getFullName());
			}
			
			// Menores en bautizo
			mostrarFila(!Person.isAdult(candidate.getBirthday(),baptismRequest.getAppointment()), bloqueCondicional);
			
		}

	public boolean isReadOnly() {
		return readOnly;
	}

	public void setReadOnly(boolean readOnly) {
		this.readOnly = readOnly;
		
		setTextFieldReadOnly(txtCandidato, readOnly);
		setTextFieldReadOnly(txtEdad, readOnly);
		setTextFieldReadOnly(txtEdadBautismo, readOnly);
		setTextFieldReadOnly(txtSexo, readOnly);
		
		setTextFieldReadOnly(txtPadre, readOnly);
		setTextFieldReadOnly(txtMadre, readOnly);

		setTextFieldReadOnly(txtAbueloPadre, readOnly);
		setTextFieldReadOnly(txtAbuelaPadre, readOnly);
		setTextFieldReadOnly(txtAbueloMadre, readOnly);
		setTextFieldReadOnly(txtAbuelaMadre, readOnly);
		
		setTextFieldReadOnly(txtPadrino, readOnly);
		setTextFieldReadOnly(txtMadrina, readOnly);
		//genderFragmentController.setReadOnly(readOnly);		
	}
	
	private void setTextFieldReadOnly(TextField textField, boolean readOnly) {
		textField.setEditable(!readOnly);
        textField.setMouseTransparent(readOnly);   // Ignora clics y hover del ratón
        textField.setFocusTraversable(!readOnly);  // Evita llegar a él con Tab y activarlo con Espacio/Enter
	}
	private void mostrarFila(boolean condicion, Node... nodosDeLaFila) {
	    for (Node nodo : nodosDeLaFila) {
	        nodo.setVisible(condicion);
	        nodo.setManaged(condicion);
	    }
	}	
	
	private void generateCertificate() {
        // 1. Obtener la partida seleccionada de la lista del dashboard

        BaptismRequest partidaSeleccionada = baptismRequest;

        if (partidaSeleccionada == null) {
            mostrarAlerta("Atención", "Selección requerida", "Por favor, selecciona una partida de la lista para imprimir.");
            return;
        }

        // 2. Ejecutar la generación en segundo plano (Task) para no congelar el hilo de JavaFX
        Task<File> jasperTask = new Task<>() {
            @Override
            protected File call() throws Exception {
                Map<String, Object> parametros = new HashMap<>();
                parametros.put("ID_PARTIDA", partidaSeleccionada.getId()); 
                parametros.put("BaptismRequest", partidaSeleccionada);
//                Parish parish = null;
                /* Pendiente de inicializar */
//                parametros.put("Parish", parish); 
//                parametros.put("ParishPriest", parish.getParishPriestList().getFirst()); 

                // Generamos los bytes del PDF usando el servicio que ya tenías
                byte[] pdfBytes = baptismRequestService.exportToPdf(parametros, partidaSeleccionada);

                // Almacenamiento en archivo temporal
                File tempPdf = File.createTempFile("certificado_bautismo_" + partidaSeleccionada.getId() + "_", ".pdf");
                try (FileOutputStream fos = new FileOutputStream(tempPdf)) {
                    fos.write(pdfBytes);
                }
                return tempPdf;
            }
        };

        // Si la generación termina con éxito
        jasperTask.setOnSucceeded(event -> {
//            btnCertificate.setDisable(false);
            File pdfFile = jasperTask.getValue();
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(pdfFile); // Abre el visor de PDF del sistema
                } else {
                	this.getHostServices().showDocument(pdfFile.getAbsolutePath());
                }
            } catch (Exception e) {
                mostrarAlerta("Error", "Error al abrir", "No se pudo abrir el lector de PDF.");
            }
        });

        // Si falla (error en la query de Jasper, base de datos abajo, etc.)
        jasperTask.setOnFailed(event -> {
//            btnCertificate.setDisable(false);
            Throwable e = jasperTask.getException();
            e.printStackTrace();
            mostrarAlerta("Error", "Error en Reporte", "No se pudo generar el certificado: " + e.getMessage());
        });

        // Arrancar el hilo
        Thread thread = new Thread(jasperTask);
        thread.setDaemon(true);
        thread.start();
    }

}
