package controller;

import java.io.FileNotFoundException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXDatePicker;
import com.jfoenix.validation.RequiredFieldValidator;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.stage.StageStyle;
import services.CajaDAO;

public class Cierre {
    @FXML
    private JFXDatePicker dpFechaCierre;
    @FXML
    private JFXButton btnCerrarMovimiento;
    @FXML
    private JFXButton btnSalir;

    private RequiredFieldValidator validator = new RequiredFieldValidator();
    /**
     * El tipo DATE en SQLite puede almacenar la fecha en formato dd-mm-yyyy hh:mm:ss.
     * Como uso la función 'strftime' de SQLite que precisa ese formato, estoy 
     * obligado a usar un "formatter" para el "DatePicker" que almacena internamente la 
     * fecha en formato 'LocalDate", sin la hora.
     */
    //	private DateTimeFormatter dtf =  DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss").withZone(ZoneId.systemDefault());
    //	private DateTimeFormatter dtf =  DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault());
    private DateTimeFormatter dtf =  DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private boolean btnCerrarMovimientosClicked = false;

    private List<String> listaFechas = new ArrayList<>();

    private static final String MSG = "Requerido";

    /**
     * Verifica si el usuario cambio cualquiera de los atributos de texto del formulario. 
     * Reseteamos esa bandera cada vez que se selecciona algo en el tableview y la 
     * volvemos a usar en una expresioón bind para controlar la propiedad disable del 
     * botón "Modificar".
     */

    private final BooleanProperty modifiedProperty = new SimpleBooleanProperty(false);

    @FXML
    private void initialize() throws FileNotFoundException {

    	LocalDate localDate = LocalDate.now();

    	dpFechaCierre.setValue(localDate);

    	validator.setMessage(MSG);

    	dpFechaCierre.getValidators().add(validator);

    	dpFechaCierre.focusedProperty().addListener((o, oldVal, newVal) -> {
    		if (!newVal) {
    			dpFechaCierre.validate();
    		}
    	});

    	dpFechaCierre.setOnKeyReleased(e -> {
    		modifiedProperty.set(true);
    	});

    	btnCerrarMovimiento.disableProperty().bind(dpFechaCierre.valueProperty().isNull());

    	btnCerrarMovimiento.setOnAction(event -> {
    		try {
    			String fechaMovimiento = dpFechaCierre.getValue().format(dtf);

    			listaFechas = CajaDAO.getMovimientoAbierto();
    			if (!listaFechas.isEmpty()) { // si no está vacía, hay un movimiento abierto 
    				try {
    					grabarCierreMovimientos(Integer.valueOf(listaFechas.get(0)), fechaMovimiento);
    				} catch (Exception e1) {
    					e1.printStackTrace();
    				}
    				btnCerrarMovimientosClicked = true;
    				((Node) (event.getSource())).getScene().getWindow().hide();
    			} else {
    				Alert alert = new Alert(AlertType.ERROR);
    				alert.initStyle(StageStyle.UNDECORATED);
    				alert.setHeaderText("ERROR");
    				alert.setContentText("Ya existen Movimientos en ese MES");
    				ButtonType ok = new ButtonType("Ok", ButtonData.OK_DONE);
    				alert.getButtonTypes().setAll(ok);
    				alert.showAndWait().ifPresent(answer -> {
    					if (answer == ok) {
    						btnCerrarMovimientosClicked = false;
    						dpFechaCierre.requestFocus();
    					}
    				});
    			}
    		} catch (NumberFormatException | ClassNotFoundException | SQLException e1) {
    			e1.printStackTrace();
    		}
    	});

    	btnSalir.setOnAction(event -> {
    		((Node) (event.getSource())).getScene().getWindow().hide();
    	});

    	Platform.runLater(() -> dpFechaCierre.requestFocus());

    }

    private void grabarCierreMovimientos(Integer id, String fechaApertura) throws Exception {
    	try {
    		CajaDAO.cerrarCaja(id, fechaApertura);
    	} 
    	catch (SQLException | ClassNotFoundException e) {
    		e.printStackTrace();
    	}
    }
    /**
     * Devuelve true si el usuario clickeó en "Abrir Movimientos", 
     * false de otra manera.
     *
     * @return
     */
    public boolean isbtnCerrarMovimientosClicked() {
    	return btnCerrarMovimientosClicked;
    }
	
}