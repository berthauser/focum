package controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXTextField;
import com.jfoenix.validation.RequiredFieldValidator;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.stage.StageStyle;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Departamento;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import services.DBUtil;
import services.DepartamentoDAO;

public class Departamentos {
	
	@FXML
	private TableView<Departamento> tblDepartamento;
	@FXML
	private TableColumn<Departamento, String> colDepartamento;
	@FXML
	private JFXTextField txtBuscar;
	@FXML
	private JFXButton btnCancelar;
	@FXML
	private JFXButton btnSalir;
	@FXML
	private JFXTextField txtDepartamento;
	@FXML
	private JFXButton btnImprimir;
	@FXML
	private JFXButton btnModificar;
	@FXML
	private JFXButton btnBorrar;
	@FXML
	private JFXButton btnInsertar;

	public Departamentos() {

	}
	
	private int selectedIndex;
	private static final String MSG = "Requerido";
	private RequiredFieldValidator validator = new RequiredFieldValidator();
	private List<Departamento> departamentos = new ArrayList<>();
	
	/**
	 * Propiedad boolean modifiedProperty verifica si el usuario cambio cualquiera de 
	 * los atributos de texto del formulario. Reseteamos esa bandera cada vez que se 
	 * selecciona algo en el tableview y y la volvemos a usar en una expresioón bind
	 * para controlar la propiedad disable del botón "Modificar".
	 */
	
	private final BooleanProperty modifiedProperty = new SimpleBooleanProperty(false);
	
	@FXML
	private void initialize() {

		validator.setMessage(MSG);
		
		txtDepartamento.getValidators().add(validator);
		
		txtDepartamento.focusedProperty().addListener((o, oldVal, newVal) -> {
	        if (!newVal) {
	            txtDepartamento.validate();
	        }
	    });
		
		txtDepartamento.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});
		
		inicializarTablaDepartamentos();
		
		tblDepartamento.getSelectionModel().selectedItemProperty()
		.addListener((observable, oldValue, newValue) -> {
			//			newValue puede ser nulo si no se selecciona nada
			Departamento selectedDepartamento = newValue;
			modifiedProperty.set(false);

			if (newValue != null) {
				//			llena los controles con el departamento seleccionado
				txtDepartamento.setText(selectedDepartamento.getNombre());
				selectedIndex = selectedDepartamento.getIddepto();
			} else  {
				txtDepartamento.clear();
			}
		}
				);
		
		try {
			mostrarDepartamentos();
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
		
		FilteredList<Departamento> filteredData = new FilteredList<>(FXCollections.observableList(departamentos));
        tblDepartamento.setItems(filteredData);
	    
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) ->
        filteredData.setPredicate(createPredicate(newValue))
        		);
        
		Platform.runLater(() -> txtDepartamento.requestFocus());
		
		btnCancelar.setOnAction(event -> {
			tblDepartamento.getSelectionModel().clearSelection();
			txtBuscar.clear();
			txtDepartamento.requestFocus();
		});

		btnImprimir.setOnAction(event -> {
			try {
				URL in = getClass().getResource("/resources/reports/rptDepartamentos.jasper");
				JasperReport jr = (JasperReport) JRLoader.loadObject(in);
				JasperPrint jp = JasperFillManager.fillReport(jr, null, DBUtil.conn);
				JasperViewer.viewReport(jp);
			} catch (JRException e) {
				e.printStackTrace();
			}
		});
		
		btnInsertar.setOnAction(event -> {
			try {
				insertarDepartamento();
				tblDepartamento.setItems(DepartamentoDAO.buscarDepartamentos());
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
							borrarDepartamento(selectedIndex);
						} catch (ClassNotFoundException | SQLException e1) {
							e1.printStackTrace();
						}
					else {
						txtDepartamento.requestFocus();
					}
				});
			}
		});
		
		btnModificar.setOnAction(event -> {
			try {
				modificarDepartamento(selectedIndex);
				tblDepartamento.setItems(DepartamentoDAO.buscarDepartamentos());
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		});
		
		btnInsertar.disableProperty().bind(
				tblDepartamento.getSelectionModel().selectedItemProperty().isNotNull()
				.or(txtDepartamento.textProperty().isEmpty())
				);

		btnBorrar.disableProperty().bind(
				tblDepartamento.getSelectionModel().selectedItemProperty().isNull()
				);

		btnModificar.disableProperty().bind(
				tblDepartamento.getSelectionModel().selectedItemProperty().isNull()
				.or(modifiedProperty.not())
				.or(txtDepartamento.textProperty().isEmpty())
				);
		
		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});

	}

	private void inicializarTablaDepartamentos() {
		colDepartamento.setCellValueFactory(cellData -> cellData.getValue().nombreProperty());
	}
	
	private Predicate<Departamento> createPredicate(String searchText){
	    return departamento -> {
	        if (searchText == null || searchText.isEmpty()) return true;
	        return searchFindsDepartamento(departamento, searchText);
	    };
	}
	
	private boolean searchFindsDepartamento(Departamento departamento, String searchText){
        return (departamento.getNombre().toLowerCase().contains(searchText));
//        return (departamento.getNombre().toLowerCase().contains(searchText)) ||
//        		(departamento.getState().toLowerCase().contains(searchText)) ||
//        		Integer.valueOf(departamento.getId()).toString().equals(searchText);
    }
	
	private void mostrarDepartamentos() throws SQLException, ClassNotFoundException {
		try {
//			tblDepartamento.setItems(DepartamentoDAO.buscarDepartamentos());
			departamentos = DepartamentoDAO.buscarDepartamentos();
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.INFORMATION);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Departamentos " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	private void insertarDepartamento() throws SQLException, ClassNotFoundException {
		try {
			DepartamentoDAO.insertarDepartamento(txtDepartamento.getText().trim());
			txtDepartamento.clear();
			txtDepartamento.requestFocus();
		} 
		catch (SQLException e) {
			throw e;
		}
	};
	
	private void borrarDepartamento(Integer idDepartamento) throws SQLException, ClassNotFoundException {
		DepartamentoDAO.borrarDepartamento(idDepartamento);
		tblDepartamento.getItems().remove(tblDepartamento.getSelectionModel().getSelectedIndex());
	}
	
	private void modificarDepartamento(Integer idDepartamento) throws SQLException, ClassNotFoundException {
		try {
			if (idDepartamento != null) {
				DepartamentoDAO.modificarDepartamento(idDepartamento, txtDepartamento.getText().trim());
				txtDepartamento.setText(null);
				txtBuscar.requestFocus();
			} else {
				Alert alert2 = new Alert(AlertType.INFORMATION);
				alert2.setTitle("Error de SQL");
				alert2.setContentText("Seleccione un Departamento para modificarlo");
				alert2.showAndWait();
			}
		} catch (SQLException e) {
			throw e;
		}
	}
	
}