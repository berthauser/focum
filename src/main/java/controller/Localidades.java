package controller;

import java.sql.SQLException;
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
import model.Localidad;
import services.LocalidadDAO;

public class Localidades {
	@FXML
	private TableView<Localidad> tblLocalidades;
	@FXML
	private TableColumn<Localidad, String> colLocalidad;
	@FXML
	private TableColumn<Localidad, Number> colCodigoPostal;
	@FXML
	private TableColumn<Localidad, String> colProvincia;
	@FXML
	private JFXTextField txtBuscar;
	@FXML
	private JFXButton btnCancelar;
	@FXML
	private JFXButton btnSalir;
	@FXML
	private JFXTextField txtLocalidad;
	@FXML
	private JFXTextField txtCodigoPostal;
	@FXML
	private JFXComboBox<String> cmbProvincia;
	@FXML
	private JFXButton btnImprimir;
	@FXML
	private JFXButton btnModificar;
	@FXML
	private JFXButton btnBorrar;
	@FXML
	private JFXButton btnInsertar;

	public Localidades() {

	}
	
	private int selectedIndex;
//	private Integer idLocalidad;
	private static final String MSG = "Requerido";
	private RequiredFieldValidator validator = new RequiredFieldValidator();
	ObservableList<Localidad> listaLocalidades = FXCollections.observableArrayList();
	
	private ObservableList<String> listaProvincias = FXCollections.observableArrayList("AR-B (Buenos Aires)",
			"AR-K (Catamarca)", "AR-H (Chaco)", "AR-U (Chubut)", "AR-X (Córdoba)", "AR-W (Corrientes)",
			"AR-E (Entre Ríos)", "AR-P (Formosa)", "AR-Y (Jujuy)", "AR-L (La Pampa)", "AR-F (La Rioja)",
			"AR-M (Mendoza)", "AR-N (Misiones)", "AR-Q (Neuquén)", "AR-R (Río Negro)", "AR-A (Salta)",
			"AR-J (San Juan)", "AR-D (San Luis)", "AR-Z (Santa Cruz)", "AR-S (Santa Fe)", "AR-G (Santiago del Estero)",
			"AR-V (Tierra del Fuego)", "AR-T (Tucumán)");
	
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
		
		txtLocalidad.getValidators().add(validator);

		txtLocalidad.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtLocalidad.validate();
			}
		});

		txtLocalidad.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});
		
		txtCodigoPostal.getValidators().add(validator);

		txtCodigoPostal.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtCodigoPostal.validate();
			}
		});

		txtCodigoPostal.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		cmbProvincia.setItems(listaProvincias);
		
		cmbProvincia.getValidators().add(validator);

		cmbProvincia.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				cmbProvincia.validate();
			}
		});

		cmbProvincia.valueProperty().addListener((obs, oldItem, newItem) -> {
			if (!(newItem == null)) {
				modifiedProperty.set(true);
			}
		});
		
		inicializarTablaLocalidades();
		
		tblLocalidades.getSelectionModel().selectedItemProperty()
		.addListener((observable, oldValue, newValue) -> {
//			newValue puede ser nulo si no se selecciona nada
			modifiedProperty.set(false);

			if (newValue != null) {
//			llena los controles con el departamento seleccionado
				txtLocalidad.setText(newValue.getNombre());
				txtCodigoPostal.setText(String.valueOf(newValue.getCodigo_postal()));
				cmbProvincia.setValue(newValue.getProvincia());
				
//				Predicate<Departamento> matcher = data1 -> {
//					return (data1.getNombre()).equals(newValue.getDepartamento());
//				};
//				
//				Optional<Departamento> opt = listaDepartamentos.stream().filter(matcher).findAny();
//				cmbDepartamento.setValue(opt.get());
				selectedIndex = newValue.getIdlocalidad();
			} else  {
				txtLocalidad.clear();
				txtCodigoPostal.clear();
				cmbProvincia.setValue(null);
			}
		}
				);
		
		try {
			mostrarLocalidades();
		} catch (ClassNotFoundException | SQLException e2) {
			e2.printStackTrace();
		}
		
		FilteredList<Localidad> filteredData = new FilteredList<>(FXCollections.observableList(listaLocalidades));
        tblLocalidades.setItems(filteredData);
	    
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) ->
        filteredData.setPredicate(createPredicate(newValue))
        		);
        
		btnCancelar.setOnAction(event -> {
			tblLocalidades.getSelectionModel().clearSelection();
			txtBuscar.clear();
			txtLocalidad.requestFocus();
		});
		
		btnInsertar.setOnAction(event -> {
			try {
				insertarLocalidad();
				tblLocalidades.setItems(LocalidadDAO.buscarLocalidades());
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
							borrarLocalidad(selectedIndex);
						} catch (ClassNotFoundException | SQLException e1) {
							e1.printStackTrace();
						}
					else {
						txtLocalidad.requestFocus();
					}
				});
			}
		});
		
		btnModificar.setOnAction(event -> {
			try {
				modificarLocalidad(selectedIndex);
				tblLocalidades.setItems(LocalidadDAO.buscarLocalidades());
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		});
		
		btnImprimir.setOnAction(event -> {
//			try {
//				URL in = getClass().getResource("/resources/reports/rptLocalidades.jasper");
//				JasperReport jr = (JasperReport) JRLoader.loadObject(in);
//				JasperPrint jp = JasperFillManager.fillReport(jr, null, DBUtil.conn);
//				JasperViewer.viewReport(jp);
//			} catch (JRException e) {
//				e.printStackTrace();
//			}
		});
		
		btnInsertar.disableProperty().bind(
				tblLocalidades.getSelectionModel().selectedItemProperty().isNotNull()
				.or(txtLocalidad.textProperty().isEmpty())
				.or(txtCodigoPostal.textProperty().isEmpty())
				.or(cmbProvincia.valueProperty().isNull())
				);

		btnBorrar.disableProperty().bind(
				tblLocalidades.getSelectionModel().selectedItemProperty().isNull()
				);

		btnModificar.disableProperty().bind(
				tblLocalidades.getSelectionModel().selectedItemProperty().isNull()
				.or(modifiedProperty.not())
				.or(txtLocalidad.textProperty().isEmpty())
				.or(txtCodigoPostal.textProperty().isEmpty())
				.or(cmbProvincia.valueProperty().isNull())
				);
		
		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});
		
		Platform.runLater(() -> txtLocalidad.requestFocus());
	}

	private Predicate<Localidad> createPredicate(String searchText){
	    return localidad -> {
	        if (searchText == null || searchText.isEmpty()) return true;
	        return searchFindsLocalidad(localidad, searchText);
	    };
	}
	
	private boolean searchFindsLocalidad(Localidad localidad, String searchText){
        return (localidad.getNombre().toLowerCase().contains(searchText));
//        return (departamento.getNombre().toLowerCase().contains(searchText)) ||
//        		Integer.valueOf(departamento.getId()).toString().equals(searchText);
    }
	
	private void mostrarLocalidades() throws ClassNotFoundException, SQLException {
		try {
			listaLocalidades = LocalidadDAO.buscarLocalidades();
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.INFORMATION);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Localidades " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}		
	}
	
	private void inicializarTablaLocalidades() {
		colLocalidad.setCellValueFactory(cellData -> cellData.getValue().nombreProperty());
		colCodigoPostal.setCellValueFactory(cellData -> cellData.getValue().codigo_postalProperty());
		colProvincia.setCellValueFactory(cellData -> cellData.getValue().provinciaProperty());
	}
	
	private void insertarLocalidad() throws SQLException, ClassNotFoundException {
		try {
			LocalidadDAO.insertarLocalidad(txtLocalidad.getText().trim(), Integer.valueOf(txtCodigoPostal.getText().trim()), cmbProvincia.getValue());
			txtLocalidad.clear();
			txtCodigoPostal.clear();
			cmbProvincia.setValue(null);
			txtLocalidad.requestFocus();
		} 
		catch (SQLException e) {
			throw e;
		}
	};
	
	private void borrarLocalidad(Integer idlocalidad) throws SQLException, ClassNotFoundException {
		LocalidadDAO.borrarLocalidad(idlocalidad);
		tblLocalidades.getItems().remove(tblLocalidades.getSelectionModel().getSelectedIndex());
	}
	
	private void modificarLocalidad(Integer idlocalidad) throws SQLException, ClassNotFoundException {
		try {
			if (idlocalidad != null) {
				LocalidadDAO.modificarLocalidad(idlocalidad, txtLocalidad.getText().trim(), Integer.valueOf(txtCodigoPostal.getText().trim()), cmbProvincia.getValue());
				txtLocalidad.clear();
				txtCodigoPostal.clear();
				cmbProvincia.setValue(null);
				txtBuscar.requestFocus();
			} else {
				Alert alert2 = new Alert(AlertType.INFORMATION);
				alert2.setTitle("Error de SQL");
				alert2.setContentText("Seleccione una Localidad para modificarla");
				alert2.showAndWait();
			}
		} catch (SQLException e) {
			throw e;
		}
	}
	
};