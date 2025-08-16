package controller;

import java.net.URL;
import java.sql.SQLException;
import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXTextField;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.stage.StageStyle;
import model.Configuracion;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import services.ConfiguracionDAO;
import services.DBUtil;

public class Configuraciones {
	@FXML
    private TableView<Configuracion> tblConfiguracion;
    @FXML
    private TableColumn<Configuracion, Number> colUnidadMedida;
    @FXML
    private TableColumn<Configuracion, Number> colCantConsultorios;
    @FXML
    private TableColumn<Configuracion, Number> colHorasModulo;
    @FXML
    private JFXTextField txtBuscar;
    @FXML
    private JFXButton btnCancelar;
    @FXML
    private JFXButton btnSalir;
    @FXML
    private JFXTextField txtUnidad;
    @FXML
    private JFXTextField txtCantConsultorios;
    @FXML
    private JFXTextField txtHorasPorModulo;
    @FXML
    private JFXButton btnImprimir;
    @FXML
    private JFXButton btnModificar;
    @FXML
    private JFXButton btnBorrar;
    @FXML
    private JFXButton btnInsertar;
    
    public Configuraciones() {
	
	}

    private int selectedIndex;
	private static final String MSG = "Requerido";
	private RequiredFieldValidator validator = new RequiredFieldValidator();
	ObservableList<Configuracion> listaConfiguraciones = FXCollections.observableArrayList();
    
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

		txtUnidad.getValidators().add(validator);

		txtUnidad.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtUnidad.validate();
			}
		});

		txtUnidad.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		txtCantConsultorios.getValidators().add(validator);

		txtCantConsultorios.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtCantConsultorios.validate();
			}
		});

		txtCantConsultorios.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		txtHorasPorModulo.getValidators().add(validator);

		txtHorasPorModulo.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtHorasPorModulo.validate();
			}
		});

		txtHorasPorModulo.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		inicializarTablaConfiguraciones();

		tblConfiguracion.getSelectionModel().selectedItemProperty()
		.addListener((observable, oldValue, newValue) -> {
			//			newValue puede ser nulo si no se selecciona nada
			modifiedProperty.set(false);

			if (newValue != null) {
				//			llena los controles con el departamento seleccionado
				txtUnidad.setText(String.valueOf(newValue.getUnidad_medida()));
				txtCantConsultorios.setText(String.valueOf(newValue.getCant_consultorios()));
				txtHorasPorModulo.setText(String.valueOf(newValue.getHoras_por_modulo()));
				selectedIndex = newValue.getIdconfiguracion();
			} else  {
				txtUnidad.clear();
				txtCantConsultorios.clear();
				txtHorasPorModulo.clear();
			}
		}
				);

		try {
			mostrarConfiguraciones();
			tblConfiguracion.setItems(listaConfiguraciones);
		} catch (ClassNotFoundException | SQLException e2) {
			e2.printStackTrace();
		}

		btnCancelar.setOnAction(event -> {
			tblConfiguracion.getSelectionModel().clearSelection();
			txtBuscar.clear();
			txtUnidad.requestFocus();
		});

		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});

		btnInsertar.setOnAction(event -> {
			try {
				insertarConfiguracion();
				tblConfiguracion.setItems(ConfiguracionDAO.buscarConfiguraciones());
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
							borrarConfiguracion(selectedIndex);
						} catch (ClassNotFoundException | SQLException e1) {
							e1.printStackTrace();
						}
					else {
						txtUnidad.requestFocus();
					}
				});
			}
		});

		btnModificar.setOnAction(event -> {
			try {
				modificarConfiguracion(selectedIndex);
				tblConfiguracion.setItems(ConfiguracionDAO.buscarConfiguraciones());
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
				tblConfiguracion.getSelectionModel().selectedItemProperty().isNotNull()
				.or(txtUnidad.textProperty().isEmpty())
				.or(txtCantConsultorios.textProperty().isEmpty())
				.or(txtHorasPorModulo.textProperty().isEmpty())
				);

		btnBorrar.disableProperty().bind(
				tblConfiguracion.getSelectionModel().selectedItemProperty().isNull()
				);

		btnModificar.disableProperty().bind(
				tblConfiguracion.getSelectionModel().selectedItemProperty().isNull()
				.or(modifiedProperty.not())
				.or(txtUnidad.textProperty().isEmpty())
				.or(txtCantConsultorios.textProperty().isEmpty())
				.or(txtHorasPorModulo.textProperty().isEmpty())
				);

		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});

		Platform.runLater(() -> txtUnidad.requestFocus());
	}

	private void mostrarConfiguraciones() throws ClassNotFoundException, SQLException {
		try {
			listaConfiguraciones = ConfiguracionDAO.buscarConfiguraciones();
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.INFORMATION);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Configuraciones " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}		
	}

	private void inicializarTablaConfiguraciones() {
		colUnidadMedida.setCellValueFactory(cellData -> cellData.getValue().unidad_medidaProperty());
		colCantConsultorios.setCellValueFactory(cellData -> cellData.getValue().cant_consultoriosProperty());
		colHorasModulo.setCellValueFactory(cellData -> cellData.getValue().horas_por_moduloProperty());
	}

	private void insertarConfiguracion() throws SQLException, ClassNotFoundException {
		try {
			ConfiguracionDAO.insertarConfiguracion(Double.valueOf(txtUnidad.getText().trim()), Integer.valueOf(txtCantConsultorios.getText().trim()), Integer.valueOf(txtHorasPorModulo.getText().trim()));
			txtUnidad.clear();
			txtCantConsultorios.clear();
			txtHorasPorModulo.clear();
			txtUnidad.requestFocus();
		} 
		catch (SQLException e) {
			throw e;
		}
	};

	private void borrarConfiguracion(Integer idconfiguracion) throws SQLException, ClassNotFoundException {
		ConfiguracionDAO.borrarConfiguracion(idconfiguracion);
		tblConfiguracion.getItems().remove(tblConfiguracion.getSelectionModel().getSelectedIndex());
	}

	private void modificarConfiguracion(Integer idconfiguracion) throws SQLException, ClassNotFoundException {
		try {
			if (idconfiguracion != null) {
				ConfiguracionDAO.modificarConfiguracion(idconfiguracion, Double.valueOf(txtUnidad.getText().trim()), Integer.valueOf(txtCantConsultorios.getText().trim()), Integer.valueOf(txtHorasPorModulo.getText().trim()));
				txtUnidad.clear();
				txtCantConsultorios.clear();
				txtHorasPorModulo.clear();
				txtBuscar.requestFocus();
			} else {
				Alert alert2 = new Alert(AlertType.INFORMATION);
				alert2.setTitle("Error de SQL");
				alert2.setContentText("Seleccione una Configuración para modificarla");
				alert2.showAndWait();
			}
		} catch (SQLException e) {
			throw e;
		}
	}

}