package controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.function.Predicate;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXRadioButton;
import com.jfoenix.controls.JFXTextField;
import com.jfoenix.validation.RequiredFieldValidator;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.stage.StageStyle;
import model.Concepto;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import services.ConceptoDAO;
import services.DBUtil;

public class Conceptos {
	@FXML
	private TableView<Concepto> tblConceptos;
	@FXML
	private TableColumn<Concepto, String> colDescripcion;
	@FXML
	private TableColumn<Concepto, String> colTipoMovimiento;
	@FXML
	private JFXTextField txtBuscar;
	@FXML
	private JFXButton btnCancelar;
	@FXML
	private JFXButton btnSalir;
	@FXML
	private JFXTextField txtConcepto;
    @FXML
    private ToggleGroup tgTipoMovimiento;
	@FXML
	private JFXRadioButton rbIngreso;
	@FXML
	private JFXRadioButton rbEgreso;
	@FXML
	private JFXButton btnImprimir;
	@FXML
	private JFXButton btnModificar;
	@FXML
	private JFXButton btnBorrar;
	@FXML
	private JFXButton btnInsertar;

	public Conceptos() {

	}
	
	private int selectedIndex;
	private String rbTipo_Movimiento;
	private static final String MSG = "Requerido";
	private ObservableList<Concepto> conceptos = FXCollections.observableArrayList();
	private RequiredFieldValidator validator = new RequiredFieldValidator();

	/**
	 * "modifiedProperty" verifica si el usuario cambió cualquiera de los atributos 
	 * de texto del formulario. Reseteamos esa bandera cada vez que se selecciona 
	 * algo en el tableview y la volvemos a usar en una expresioón bind para 
	 * controlar la propiedad disable del botón "Modificar".
	 */
	
	private final BooleanProperty modifiedProperty = new SimpleBooleanProperty(false);
	
	@FXML
	private void initialize() {

		validator.setMessage(MSG);

		txtConcepto.getValidators().add(validator);

		txtConcepto.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtConcepto.validate();
			}
		});

		txtConcepto.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});
		
		inicializarTablaConceptos();
		
		tblConceptos.getSelectionModel().selectedItemProperty()
		.addListener((observable, oldValue, newValue) -> {
//			newValue puede ser nulo si no se selecciona nada
			Concepto selectedConcepto = newValue;
			modifiedProperty.set(false);

			if (newValue != null) {
//			llena los controles con el concepto seleccionado
				txtConcepto.setText(selectedConcepto.getDescripcion());
				selectedIndex = selectedConcepto.getIdconcepto();
			} else  {
				txtConcepto.clear();
			}
		}
				);
		
		try {
			mostrarConceptos();
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
		
		FilteredList<Concepto> filteredData = new FilteredList<>(FXCollections.observableList(conceptos));
        tblConceptos.setItems(filteredData);
	    
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) ->
        filteredData.setPredicate(createPredicate(newValue))
        		);
		
        RadioButton rbTipoMovimiento = (RadioButton) tgTipoMovimiento.getSelectedToggle();
		rbTipo_Movimiento = rbTipoMovimiento.getText();

		tgTipoMovimiento.selectedToggleProperty().addListener(i -> {
			RadioButton rbTipoMov = (RadioButton) tgTipoMovimiento.getSelectedToggle();
			rbTipo_Movimiento = rbTipoMov.getText();
		});
		
        Platform.runLater(() -> txtConcepto.requestFocus());
		
		btnCancelar.setOnAction(event -> {
			tblConceptos.getSelectionModel().clearSelection();
			txtBuscar.clear();
			txtConcepto.requestFocus();
		});

		btnImprimir.setOnAction(event -> {
			try {
				URL in = getClass().getResource("/resources/reports/rptConceptos.jasper");
				JasperReport jr = (JasperReport) JRLoader.loadObject(in);
				JasperPrint jp = JasperFillManager.fillReport(jr, null, DBUtil.conn);
				JasperViewer.viewReport(jp);
			} catch (JRException e) {
				e.printStackTrace();
			}
		});
		
		btnInsertar.setOnAction(event -> {
			try {
				insertarConcepto();
				tblConceptos.setItems(ConceptoDAO.buscarConceptos());
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		});
		
		btnBorrar.setOnAction(event -> {
			if (selectedIndex > 0) {
				Alert alert = new Alert(AlertType.CONFIRMATION);
				alert.initStyle(StageStyle.UNDECORATED);
				alert.setHeaderText("Confirme por favor!");
				alert.setContentText("¿Desea borrar este item?");
				ButtonType ok = new ButtonType("Ok", ButtonData.OK_DONE);
				ButtonType cancel = new ButtonType("Cancelar", ButtonData.CANCEL_CLOSE);

				alert.getButtonTypes().setAll(ok, cancel);
				alert.showAndWait().ifPresent(answer -> {
					if (answer == ok)
						try {
							borrarConcepto(selectedIndex);
						} catch (ClassNotFoundException | SQLException e1) {
							e1.printStackTrace();
						}
					else {
						txtConcepto.requestFocus();
					}
				});
			}
		});
		
		btnModificar.setOnAction(event -> {
			try {
				modificarConcepto(selectedIndex);
				tblConceptos.setItems(ConceptoDAO.buscarConceptos());
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		});
		
		btnInsertar.disableProperty().bind(
				tblConceptos.getSelectionModel().selectedItemProperty().isNotNull()
				.or(txtConcepto.textProperty().isEmpty())
				);

		btnBorrar.disableProperty().bind(
				tblConceptos.getSelectionModel().selectedItemProperty().isNull()
				);

		btnModificar.disableProperty().bind(
				tblConceptos.getSelectionModel().selectedItemProperty().isNull()
				.or(modifiedProperty.not())
				.or(txtConcepto.textProperty().isEmpty())
				);
		
		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});

	}  

	private void inicializarTablaConceptos() {
		colDescripcion.setCellValueFactory(cellData -> cellData.getValue().descripcionProperty());
		colTipoMovimiento.setCellValueFactory(cellData -> cellData.getValue().tipomovimientoProperty());
	}
	
	private Predicate<Concepto> createPredicate(String searchText){
	    return concepto -> {
	        if (searchText == null || searchText.isEmpty()) return true;
	        return searchFindsConcepto(concepto, searchText);
	    };
	}
	
	private boolean searchFindsConcepto(Concepto concepto, String searchText){
        return (concepto.getDescripcion().toLowerCase().contains(searchText));
//        return (departamento.getNombre().toLowerCase().contains(searchText)) ||
//        		(departamento.getState().toLowerCase().contains(searchText)) ||
//        		Integer.valueOf(departamento.getId()).toString().equals(searchText);
    }
	
	private void mostrarConceptos() throws SQLException, ClassNotFoundException {
		try {
			conceptos = ConceptoDAO.buscarConceptos();
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.INFORMATION);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Conceptos " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	private void insertarConcepto() throws SQLException, ClassNotFoundException {
		try {
			ConceptoDAO.insertarConcepto(txtConcepto.getText().trim(), rbTipo_Movimiento);
			txtConcepto.clear();
			tgTipoMovimiento.selectToggle(rbIngreso);
			txtConcepto.requestFocus();
		} 
		catch (SQLException e) {
			throw e;
		}
	};
	
	private void borrarConcepto(Integer idConcepto) throws SQLException, ClassNotFoundException {
		ConceptoDAO.borrarConcepto(idConcepto);
//		tblConceptos.getItems().remove(tblConceptos.getSelectionModel().getSelectedIndex());
		
//		filteredData.getSource().remove(selectedIndex);
//		articulosData.remove(filteredData.getSourceIndex(
//				sortedData.getSourceIndex(tblArticulos.getSelectionModel().getSelectedIndex())
//				));
//		
	};
	
	private void modificarConcepto(Integer idConcepto) throws SQLException, ClassNotFoundException {
		try {
			if (idConcepto != null) {
				ConceptoDAO.modificarConcepto(idConcepto, txtConcepto.getText().trim(), rbTipo_Movimiento);
				txtConcepto.clear();
				tgTipoMovimiento.selectToggle(rbIngreso);
				txtBuscar.requestFocus();
			} else {
				Alert alert2 = new Alert(AlertType.INFORMATION);
				alert2.setTitle("Error de SQL");
				alert2.setContentText("Seleccione un Concepto para modificarlo");
				alert2.showAndWait();
			}
		} catch (SQLException e) {
			throw e;
		}
	}
	
}