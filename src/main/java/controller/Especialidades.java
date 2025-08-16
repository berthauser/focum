package controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.function.Predicate;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXComboBox;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.stage.StageStyle;
import model.Departamento;
import model.Especialidad;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import services.DBUtil;
import services.DepartamentoDAO;
import services.EspecialidadDAO;

public class Especialidades {
	@FXML
	private TableView<Especialidad> tblEspecialidad;
	@FXML
	private TableColumn<Especialidad, String> colEspecialidad;
	@FXML
	private TableColumn<Especialidad, Double> colMargenGanancia;
	@FXML
	private TableColumn<Especialidad, String> colDepartamento;
	@FXML
	private JFXTextField txtBuscar;
	@FXML
	private JFXButton btnCancelar;
	@FXML
	private JFXButton btnSalir;
	@FXML
	private JFXTextField txtEspecialidad;
	@FXML
	private JFXTextField txtMargen;
	@FXML
	private JFXComboBox<Departamento> cmbDepartamento;
	@FXML
	private JFXButton btnImprimir;
	@FXML
	private JFXButton btnModificar;
	@FXML
	private JFXButton btnBorrar;
	@FXML
	private JFXButton btnInsertar;
	
	public Especialidades() {

	}

	private int selectedIndex;
	private Integer idDepartamento;
	private static final String MSG = "Requerido";
	private RequiredFieldValidator validator = new RequiredFieldValidator();
	ObservableList<Especialidad> listaEspecialidades = FXCollections.observableArrayList();
	ObservableList<Departamento> listaDepartamentos = FXCollections.observableArrayList();
	
	/**
	 * Verifica si el usuario cambio cualquiera de los atributos de texto del formulario. 
	 * Reseteamos esa bandera cada vez que se selecciona algo en el tableview y la 
	 * volvemos a usar en una expresioón bind para controlar la propiedad disable del 
	 * botón "Modificar".
	 */
	
	private final BooleanProperty modifiedProperty = new SimpleBooleanProperty(false);

	@FXML
	private void initialize() {

		validator.setMessage(MSG);
		
		txtEspecialidad.getValidators().add(validator);

		txtEspecialidad.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtEspecialidad.validate();
			}
		});

		txtEspecialidad.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		txtMargen.getValidators().add(validator);
		
		txtMargen.focusedProperty().addListener((o, oldVal, newVal) -> {
	        if (!newVal) {
	            txtMargen.validate();
	        }
	    });
		
		txtMargen.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});
		
		cmbDepartamento.getValidators().add(validator);
		
		cmbDepartamento.focusedProperty().addListener((o, oldVal, newVal) -> {
	        if (!newVal) {
	            cmbDepartamento.validate();
	        }
	    });
		
		cmbDepartamento.valueProperty().addListener((obs, oldItem, newItem) -> {
			if (!(newItem == null)) {
				idDepartamento = newItem.getIddepto();
				modifiedProperty.set(true);
			}
		});
		
		try {
			listaDepartamentos = DepartamentoDAO.buscarDepartamentos();
			cmbDepartamento.setItems(listaDepartamentos);
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
		
		inicializarTablaEspecialidades();
		
		tblEspecialidad.getSelectionModel().selectedItemProperty()
		.addListener((observable, oldValue, newValue) -> {
//			newValue puede ser nulo si no se selecciona nada
			modifiedProperty.set(false);

			if (newValue != null) {
//			llena los controles con el departamento seleccionado
				txtEspecialidad.setText(newValue.getNombre());
				txtMargen.setText(String.valueOf(newValue.getMargen_ganancia()));
				
				Predicate<Departamento> matcher = data1 -> {
					return (data1.getNombre()).equals(newValue.getDepartamento());
				};
				
				Optional<Departamento> opt = listaDepartamentos.stream().filter(matcher).findAny();
				cmbDepartamento.setValue(opt.get());
				selectedIndex = newValue.getIdespecialidad();
			} else  {
				txtEspecialidad.clear();
				txtMargen.clear();
				cmbDepartamento.setValue(null);
			}
		}
				);
		
		try {
			mostrarEspecialidades();
		} catch (ClassNotFoundException | SQLException e2) {
			e2.printStackTrace();
		}
		
		FilteredList<Especialidad> filteredData = new FilteredList<>(FXCollections.observableList(listaEspecialidades));
        tblEspecialidad.setItems(filteredData);
	    
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) ->
        filteredData.setPredicate(createPredicate(newValue))
        		);
        
		btnCancelar.setOnAction(event -> {
			tblEspecialidad.getSelectionModel().clearSelection();
			txtBuscar.clear();
			txtEspecialidad.requestFocus();
		});
		
		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});
		
		btnInsertar.setOnAction(event -> {
			try {
				insertarEspecialidad();
				tblEspecialidad.setItems(EspecialidadDAO.buscarEspecialidades());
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
							borrarEspecialidad(selectedIndex);
						} catch (ClassNotFoundException | SQLException e1) {
							e1.printStackTrace();
						}
					else {
						txtEspecialidad.requestFocus();
					}
				});
			}
		});
		
		btnModificar.setOnAction(event -> {
			try {
				modificarEspecialidad(selectedIndex);
				tblEspecialidad.setItems(EspecialidadDAO.buscarEspecialidades());
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		});
		
		btnImprimir.setOnAction(event -> {
			try {
				URL in = getClass().getResource("/resources/reports/rptEspecialidades.jasper");
				JasperReport jr = (JasperReport) JRLoader.loadObject(in);
				JasperPrint jp = JasperFillManager.fillReport(jr, null, DBUtil.conn);
				JasperViewer.viewReport(jp);
			} catch (JRException e) {
				e.printStackTrace();
			}
		});
		
		btnInsertar.disableProperty().bind(
				tblEspecialidad.getSelectionModel().selectedItemProperty().isNotNull()
				.or(txtEspecialidad.textProperty().isEmpty())
				.or(txtMargen.textProperty().isEmpty())
				.or(cmbDepartamento.valueProperty().isNull())
				);

		btnBorrar.disableProperty().bind(
				tblEspecialidad.getSelectionModel().selectedItemProperty().isNull()
				);

		btnModificar.disableProperty().bind(
				tblEspecialidad.getSelectionModel().selectedItemProperty().isNull()
				.or(modifiedProperty.not())
				.or(txtEspecialidad.textProperty().isEmpty())
				.or(txtMargen.textProperty().isEmpty())
				.or(cmbDepartamento.valueProperty().isNull())
				);
		
		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});
		
		Platform.runLater(() -> txtEspecialidad.requestFocus());
	}
	
	private Predicate<Especialidad> createPredicate(String searchText){
	    return especialidad -> {
	        if (searchText == null || searchText.isEmpty()) return true;
	        return searchFindsEspecialidad(especialidad, searchText);
	    };
	}
	
	private boolean searchFindsEspecialidad(Especialidad especialidad, String searchText){
        return (especialidad.getNombre().toLowerCase().contains(searchText));
//        return (departamento.getNombre().toLowerCase().contains(searchText)) ||
//        		Integer.valueOf(departamento.getId()).toString().equals(searchText);
    }
	
	private void mostrarEspecialidades() throws ClassNotFoundException, SQLException {
		try {
			listaEspecialidades = EspecialidadDAO.buscarEspecialidades();
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.INFORMATION);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Especialidades " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}		
	}

	private void inicializarTablaEspecialidades() {
		colEspecialidad.setCellValueFactory(cellData -> cellData.getValue().nombreProperty());
		colMargenGanancia.setCellValueFactory(cellData -> cellData.getValue().margen_gananciaProperty().asObject());
		colDepartamento.setCellValueFactory(cellData -> cellData.getValue().departamentoProperty());
	}
	
	private void insertarEspecialidad() throws SQLException, ClassNotFoundException {
		try {
			EspecialidadDAO.insertarEspecialidad(txtEspecialidad.getText().trim(), Double.valueOf(txtMargen.getText().trim()), idDepartamento);
			txtEspecialidad.clear();
			txtMargen.clear();
			cmbDepartamento.setValue(null);
			txtEspecialidad.requestFocus();
		} 
		catch (SQLException e) {
			throw e;
		}
	};
	
	private void borrarEspecialidad(Integer idespecialidad) throws SQLException, ClassNotFoundException {
		EspecialidadDAO.borrarEspecialidad(idespecialidad);
		tblEspecialidad.getItems().remove(tblEspecialidad.getSelectionModel().getSelectedIndex());
	}
	
	private void modificarEspecialidad(Integer idespecialidad) throws SQLException, ClassNotFoundException {
		try {
			if (idespecialidad != null) {
				EspecialidadDAO.modificarEspecialidad(idespecialidad, txtEspecialidad.getText().trim(), Double.valueOf(txtMargen.getText().trim()), idDepartamento);
				txtEspecialidad.clear();
				txtMargen.clear();
				cmbDepartamento.setValue(null);
				txtBuscar.requestFocus();
			} else {
				Alert alert2 = new Alert(AlertType.INFORMATION);
				alert2.setTitle("Error de SQL");
				alert2.setContentText("Seleccione una Especialidad para modificarla");
				alert2.showAndWait();
			}
		} catch (SQLException e) {
			throw e;
		}
	}
	
}