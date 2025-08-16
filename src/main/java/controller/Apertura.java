package controller;

import java.io.FileNotFoundException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXDatePicker;
import com.jfoenix.validation.RequiredFieldValidator;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.stage.StageStyle;
import model.Caja;
import services.CajaDAO;

public class Apertura {
	@FXML
	private JFXDatePicker dpFechaApertura;
	@FXML
	private JFXButton btnAbrirMovimiento;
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
	
	private boolean btnAbrirMovimientosClicked = false;
	
	private ObservableList<Caja> listaFechas = FXCollections.observableArrayList();
	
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

		dpFechaApertura.setValue(localDate);

		validator.setMessage(MSG);

		dpFechaApertura.getValidators().add(validator);

		dpFechaApertura.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				dpFechaApertura.validate();
			}
		});

		dpFechaApertura.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		btnAbrirMovimiento.disableProperty().bind(dpFechaApertura.valueProperty().isNull());

		btnAbrirMovimiento.setOnAction(event -> {
			try {
//				String fechaMovimiento = dtf.format(dpFechaApertura.getValue().atStartOfDay(ZoneId.systemDefault()));
				String fechaMovimiento = dpFechaApertura.getValue().format(dtf);

				listaFechas = CajaDAO.checkExistenciaFechaAnterior(fechaMovimiento);
				if (listaFechas.isEmpty()) { // si está vacía, la fecha ingresada está bien 
					try {
//						insertarAperturaMovimientos(dpFechaApertura.getValue().atStartOfDay(ZoneId.systemDefault()).toString());
						insertarAperturaMovimientos(fechaMovimiento);
					} catch (Exception e1) {
						e1.printStackTrace();
					}
					btnAbrirMovimientosClicked = true;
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
							btnAbrirMovimientosClicked = false;
							dpFechaApertura.requestFocus();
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

		Platform.runLater(() -> dpFechaApertura.requestFocus());

	}

	private void insertarAperturaMovimientos(String fechaApertura) throws Exception {
		try {
			CajaDAO.insertarFechaApertura(fechaApertura);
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
	public boolean isbtnAbrirMovimientosClicked() {
		return btnAbrirMovimientosClicked;
	}
}