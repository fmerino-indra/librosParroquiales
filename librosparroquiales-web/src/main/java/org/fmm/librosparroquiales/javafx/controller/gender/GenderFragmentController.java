package org.fmm.librosparroquiales.javafx.controller.gender;

import org.fmm.librosparroquiales.common.util.enums.GenderEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javafx.collections.MapChangeListener;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

@Component
public class GenderFragmentController {

    @FXML private ToggleGroup sexoGroup;
    @FXML private ToggleButton btnVaron;
    @FXML private ToggleButton btnMujer;
    @FXML private Label labelSexo;
    @FXML private VBox root;

    private boolean readOnly=true;
	protected Logger logger = LoggerFactory.getLogger(this.getClass());

    
    @FXML
    public void initialize() {
    	ObservableMap<Object, Object> properties = root.getProperties();
    	properties.addListener((MapChangeListener.Change<? extends Object, ? extends Object> change) -> {
    		Boolean aux2 = null;
    		if ("enabled".equals(change.getKey())) {
    			aux2=(Boolean)change.getValueAdded();
    			this.setReadOnly(aux2);
    		}
    	});
    	
        // Detectar cuándo cambia la selección
        sexoGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                ToggleButton botonSeleccionado = (ToggleButton) newValue;
                String genero = botonSeleccionado.getText();
                logger.debug(String.format("Opción seleccionada: %s", genero));
                //System.out.println("Opción seleccionada: " + genero);
            }
        });
    }
    public void setLabelText(String text) {
    	labelSexo.setText(text);
    }
    public boolean isMale() {
		return btnVaron.isSelected();
    }
    
    public boolean isFemale() {
    	return btnMujer.isSelected();
    }
    
    public boolean hasGender() {
    	return sexoGroup.getSelectedToggle() != null;
    }
    
    public GenderEnum getGender() {
    	if (isMale())
    		return GenderEnum.M;
    	if (isFemale())
    		return GenderEnum.F;
    	
    	return GenderEnum.N;
    }
    
    public void setGender(GenderEnum gender) {
    	if (gender == GenderEnum.M)
    		sexoGroup.selectToggle(btnVaron);
    	else if (gender == GenderEnum.F)
    		sexoGroup.selectToggle(btnMujer);
    	else
    		sexoGroup.selectToggle(null);
    }
    
    public void clear() {
    	setGender(null);
    }
	public boolean isReadOnly() {
		return readOnly;
	}
	public void setReadOnly(boolean readOnly) {
		this.readOnly = readOnly;
		
//    	this.btnVaron.setDisable(!enabled);
//    	this.btnMujer.setDisable(!enabled);
		setToggleGroupReadOnly(sexoGroup, readOnly);
	}
	
	private void setToggleGroupReadOnly(ToggleGroup group, boolean readOnly) {
	    group.getToggles().forEach(toggle -> {
	        Node node = (Node) toggle;
	        node.setMouseTransparent(readOnly);   // Ignora clics y hover del ratón
	        node.setFocusTraversable(!readOnly);  // Evita llegar a él con Tab y activarlo con Espacio/Enter
	    });
	}
}

