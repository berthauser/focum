package controller;

import java.io.FileNotFoundException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXComboBox;
import com.jfoenix.controls.JFXRadioButton;
import com.jfoenix.controls.JFXTabPane;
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
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import model.Especialidad;
import model.Localidad;
import model.Profesional;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import services.DBUtil;
import services.EspecialidadDAO;
import services.LocalidadDAO;
import services.ProfesionalDAO;

public class Profesionales {

    @FXML
    private JFXTabPane tpProfesionales;
	@FXML
    private Label lblTotalProfesionales;
    @FXML
    private Label lblCelular;
    @FXML
    private Label lblApellido;
    @FXML
    private Label lblNombre;
    @FXML
    private Label lblMatricula;
    @FXML
    private Label lblFijo;
    @FXML
    private Label lblEmail;
    @FXML
    private Label lblEspecialidad;
    @FXML
    private Label lblDepartamento;
    @FXML
    private Label lblEstado;
	@FXML
	private ToggleGroup tgEstado;
	@FXML
	private JFXRadioButton rbFactura;
	@FXML
	private ToggleGroup tgFacturacion;
	@FXML
	private JFXRadioButton rbRecibo;
	@FXML
    private TableView<Profesional> tblProfesionales;
	@FXML
	private TableColumn<Profesional, Number> colMatricula;	
	@FXML
	private TableColumn<Profesional, String> colApellido;
	@FXML
	private TableColumn<Profesional, String> colNombre;
	@FXML
	private TableColumn<Profesional, Number> colCantidadModulos;
	@FXML
	private TableColumn<Profesional, String> colEstado;
	@FXML
    private JFXTextField txtApellido;
    @FXML
    private JFXTextField txtNombres;
    @FXML
    private JFXComboBox<String> cmbTipoDocumento;
    @FXML
    private JFXTextField txtNroDocumento;
    @FXML
    private JFXTextField txtMatricula;
    @FXML
    private JFXComboBox<String> cmbCondicionIVA;
    @FXML
    private JFXTextField txtCantModulos;
    @FXML
    private JFXTextField txtTelefonoFijo;
    @FXML
    private JFXTextField txtTelefonoMovil;
    @FXML
    private JFXTextField txtDireccion;
    @FXML
    private TextField txtBuscar;
    @FXML
    private JFXComboBox<Localidad> cmbLocalidad;
    @FXML
    private JFXTextField txtCodigoPostal;
    @FXML
    private JFXTextField txtEmail;
    @FXML
    private JFXComboBox<Especialidad> cmbEspecializacion;
    @FXML
    private JFXRadioButton rbActivo;
    @FXML
    private JFXRadioButton rbBaja;
    @FXML
    private JFXButton btnCancelar;
    @FXML
    private JFXButton btnSalir;
    @FXML
    private JFXButton btnGrabar;
    @FXML
    private JFXButton btnModificar;
    @FXML
    private JFXButton btnImprimir;
    @FXML
    private ImageView imgDoctor;
	
    public Profesionales() {
	
	}
   
    private Integer idDocumento;
    private Integer idLocalidad;
    private Integer condicionIva;
    private Integer selectedIndex;
    private Integer idEspecialidad;
    private String rbTipoFacturacion;
    private String rbEstadoProfesional;
    private Boolean modificarClicked = false;  
    private static final String MSG = "Requerido";
    private List<Profesional> profesionales = new ArrayList<>();
	private RequiredFieldValidator validator = new RequiredFieldValidator();
	private ObservableList<Localidad> listaLocalidades = FXCollections.observableArrayList();
	private ObservableList<Especialidad> listaEspecialidades = FXCollections.observableArrayList();
	
	/**
	 * Propiedad boolean modifiedProperty verifica si el usuario cambio cualquiera de 
	 * los atributos de texto del formulario. Reseteamos esa bandera cada vez que se 
	 * selecciona algo en el tableview y y la volvemos a usar en una expresioón bind
	 * para controlar la propiedad disable del botón "Modificar".
	 */
	
	private final BooleanProperty modifiedProperty = new SimpleBooleanProperty(false);
    
    private ObservableList<String> listaDocumentos = FXCollections.observableArrayList("CUIT", "CDI", "CI Extranjera", "Pasaporte", "DNI", "Sin identificar/venta global diaria");
//  80, 87, 91, 94, 96, 99

    private ObservableList<String> listaCondicionIVA = FXCollections.observableArrayList("IVA Responsable Inscripto", "IVA Responsable No Inscripto", "IVA No Responsable",
			"IVA Sujeto Exento", "Consumidor Final", "Responsable Monotributo", "Sujeto No Categorizado", "Proveedor del Exterior", "IVA Liberado - Ley 19.640",
			"IVA Responsable Inscripto – Agente de Percepción", "Pequeño Contribuyente Eventual", "Monotributista Social", "Pequeño Contribuyente Eventual Social");
//    1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14 default 6

	@FXML
	private void initialize() throws FileNotFoundException {
//		Cargo las imágenes
		
		imgDoctor.setImage(new Image("/resources/images/doctor.png"));
	    imgDoctor.setSmooth(true);
	    imgDoctor.setPreserveRatio(true);
		
		validator.setMessage(MSG);

		txtApellido.getValidators().add(validator);

		txtApellido.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtApellido.validate();
			}
		});

		txtApellido.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});
		
		txtNombres.getValidators().add(validator);
		
		txtNombres.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtNombres.validate();
			}
		});
		
		txtNombres.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});
		
		cmbTipoDocumento.getValidators().add(validator);

		cmbTipoDocumento.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				cmbTipoDocumento.validate();
			}
		});

		cmbTipoDocumento.valueProperty().addListener((obs, oldItem, newItem) -> {
			if (!(newItem == null)) {
				switch(newItem)	{ 
				case "CUIT": 
					idDocumento = 80; 
					break; 
				case "CDI": 
					idDocumento = 87; 
					break; 
				case "CI Extranjera": 
					idDocumento = 91; 
					break; 
				case "Pasaporte": 
					idDocumento = 94; 
					break; 
				case "DNI": 
					idDocumento = 96; 
					break; 
				case "Sin identificar/venta global diaria": 
					idDocumento = 99; 
					break; 
				default: 
					idDocumento = 96; 
				} 
				modifiedProperty.set(true);
			}
		});
		
		txtNroDocumento.getValidators().add(validator);

		txtNroDocumento.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtNroDocumento.validate();
			}
		});

		txtNroDocumento.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		cmbCondicionIVA.getValidators().add(validator);

		cmbCondicionIVA.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				cmbCondicionIVA.validate();
			}
		});

		cmbCondicionIVA.valueProperty().addListener((obs, oldItem, newItem) -> {
			if (!(newItem == null)) {
				switch(newItem)	{ 
				case "IVA Responsable Inscripto": 
					condicionIva = 1; 
					break; 
				case "IVA Responsable No Inscripto": 
					condicionIva = 2; 
					break; 
				case "IVA No Responsable": 
					condicionIva = 4; 
					break; 
				case "IVA Sujeto Exento": 
					condicionIva = 5; 
					break; 
				case "Consumidor Final": 
					condicionIva = 6; 
					break; 
				case "Responsable Monotributo": 
					condicionIva = 7; 
					break; 
				case "Sujeto No Categorizado": 
					condicionIva = 8; 
					break; 
				case "Proveedor del Exterior": 
					condicionIva = 9; 
					break; 
				case "IVA Liberado - Ley 19.640": 
					condicionIva = 10; 
					break; 
				case "IVA Responsable Inscripto – Agente de Percepción": 
					condicionIva = 11; 
					break; 
				case "Pequeño Contribuyente Eventual": 
					condicionIva = 12; 
					break; 
				case "Monotributista Social": 
					condicionIva = 13; 
					break; 
				case "Pequeño Contribuyente Eventual Social": 
					condicionIva = 14; 
					break; 
				default: 
					condicionIva = 6; 
				} 
				modifiedProperty.set(true);
			}
		});
		
		txtCantModulos.getValidators().add(validator);

		txtCantModulos.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtCantModulos.validate();
			}
		});

		txtCantModulos.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		txtDireccion.getValidators().add(validator);

		txtDireccion.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtDireccion.validate();
			}
		});

		txtDireccion.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});

		cmbLocalidad.getValidators().add(validator);

		cmbLocalidad.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				cmbLocalidad.validate();
			}
		});

		cmbLocalidad.valueProperty().addListener((obs, oldItem, newItem) -> {
			if (!(newItem == null)) {
				idLocalidad = newItem.getIdlocalidad();
				modifiedProperty.set(true);
			}
		});
		
		cmbEspecializacion.getValidators().add(validator);

		cmbEspecializacion.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				cmbEspecializacion.validate();
			}
		});

		cmbEspecializacion.valueProperty().addListener((obs, oldItem, newItem) -> {
			if (!(newItem == null)) {
				idEspecialidad = newItem.getIdespecialidad();
				modifiedProperty.set(true);
			}
		});
		
		inicializarTablaProfesionales();
		
		tblProfesionales.getSelectionModel().selectedItemProperty()
		.addListener((observable, oldValue, newValue) -> {
			//			newValue puede ser nulo si no se selecciona nada
			Profesional selectedProfesional = newValue;
			modifiedProperty.set(false);

			if (newValue != null) {
				lblApellido.setText(selectedProfesional.getApellido());
				lblNombre.setText(selectedProfesional.getNombre());
				lblMatricula.setText(String.valueOf(selectedProfesional.getMatricula()));
				lblCelular.setText(selectedProfesional.getTelefono_dos());
				lblFijo.setText(selectedProfesional.getTelefono_uno());
				lblEmail.setText(selectedProfesional.getEmail());
				lblEspecialidad.setText(selectedProfesional.getEspecializacion());
				lblDepartamento.setText(selectedProfesional.getDepartamento());
				lblEstado.setText(selectedProfesional.getEstado());

				txtApellido.setText(selectedProfesional.getApellido());
				txtNombres.setText(selectedProfesional.getNombre());

				switch(selectedProfesional.getTipo_documento())	{ 
				case 80: 
					cmbTipoDocumento.setValue("CUIT");
					break; 
				case 87:
					cmbTipoDocumento.setValue("CDI");
					break; 
				case 91: 
					cmbTipoDocumento.setValue("CI Extranjera");
					break; 
				case 94: 
					cmbTipoDocumento.setValue("Pasaporte");
					break; 
				case 96: 
					cmbTipoDocumento.setValue("DNI");
					break; 
				case 99: 
					cmbTipoDocumento.setValue("Sin identificar/venta global diaria");
					break; 
				default: 
					cmbTipoDocumento.setValue("DNI"); 
				} 

				txtNroDocumento.setText(String.valueOf(selectedProfesional.getNro_documento()));
				txtMatricula.setText(String.valueOf(selectedProfesional.getMatricula()));
				txtCantModulos.setText(String.valueOf(selectedProfesional.getCant_modulos()));
				txtTelefonoFijo.setText(selectedProfesional.getTelefono_uno());
				txtTelefonoMovil.setText(selectedProfesional.getTelefono_dos());
				txtDireccion.setText(selectedProfesional.getDireccion());

				Predicate<Localidad> matcher = data1 -> {
					return (data1.getNombre()).equals(selectedProfesional.getLocalidad());
				};

				Optional<Localidad> opt = listaLocalidades.stream().filter(matcher).findAny();

				cmbLocalidad.setValue(opt.get());

				switch(selectedProfesional.getCondicion_iva())	{ 
				case 1:
					cmbCondicionIVA.setValue("IVA Responsable Inscripto");
					break; 
				case 2: 
					cmbCondicionIVA.setValue("IVA Responsable No Inscripto");
					break; 
				case 4: 
					cmbCondicionIVA.setValue("IVA No Responsable");
					break; 
				case 5: 
					cmbCondicionIVA.setValue("IVA Sujeto Exento");
					break; 
				case 6: 
					cmbCondicionIVA.setValue("Consumidor Final");
					break; 
				case 7: 
					cmbCondicionIVA.setValue("Responsable Monotributo");
					break; 
				case 8: 
					cmbCondicionIVA.setValue("Sujeto No Categorizado");
					break; 
				case 9: 
					cmbCondicionIVA.setValue("Proveedor del Exterior");
					break; 
				case 10: 
					cmbCondicionIVA.setValue("IVA Liberado - Ley 19.640");
					break; 
				case 11: 
					cmbCondicionIVA.setValue("IVA Responsable Inscripto – Agente de Percepción");
					break; 
				case 12: 
					cmbCondicionIVA.setValue("Pequeño Contribuyente Eventual");
					break; 
				case 13: 
					cmbCondicionIVA.setValue("Monotributista Social");
					break; 
				case 14:
					cmbCondicionIVA.setValue("Pequeño Contribuyente Eventual Social");
					break; 
				default: 
					cmbCondicionIVA.setValue("Responsable Monotributo"); 
				}

				txtCodigoPostal.setText(selectedProfesional.getCodigo_postal());
				txtEmail.setText(selectedProfesional.getEmail());

				Predicate<Especialidad> match = especialidad -> {
					return (especialidad.getNombre()).equals(selectedProfesional.getEspecializacion());
				};

				Optional<Especialidad> especialidad = listaEspecialidades.stream().filter(match).findAny();

				cmbEspecializacion.setValue(especialidad.get());

				switch(selectedProfesional.getEstado())	{ 
				case "Activo": 
					rbActivo.setSelected(true); 
					break; 
				case "Baja": 
					rbBaja.setSelected(true); 
					break; 
				default: 
					rbActivo.setSelected(true); 
				}

				switch(selectedProfesional.getCondicion_fac())	{ 
				case "Factura": 
					rbFactura.setSelected(true); 
					break; 
				case "Recibo": 
					rbRecibo.setSelected(true); 
					break; 
				default: 
					rbFactura.setSelected(true); 
				} 
				txtApellido.requestFocus();
				selectedIndex = selectedProfesional.getIdprofesional();
			} else  {
				lblApellido.setText(null);
				lblNombre.setText(null);
				lblMatricula.setText(null);
				lblCelular.setText(null);
				lblFijo.setText(null);
				lblEmail.setText(null);
				lblEspecialidad.setText(null);
				lblDepartamento.setText(null);
				lblEstado.setText(null);
			}
		}
				);
		
		try {
			listaEspecialidades = EspecialidadDAO.buscarNombreEspecialidad();
			cmbEspecializacion.setItems(listaEspecialidades);
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}

		try {
			lblTotalProfesionales.setText(String.valueOf(calcularTotalProfesionales()));
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
		
		try {
			listaLocalidades = LocalidadDAO.buscarLocalidades();
			cmbLocalidad.setItems(listaLocalidades);
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
		
		RadioButton rbFacturacion = (RadioButton) tgFacturacion.getSelectedToggle();
		rbTipoFacturacion = rbFacturacion.getText();

		tgFacturacion.selectedToggleProperty().addListener(i -> {
			RadioButton rbTipoMov = (RadioButton) tgFacturacion.getSelectedToggle();
			rbTipoFacturacion = rbTipoMov.getText();
		});
		
		RadioButton rbEstado = (RadioButton) tgEstado.getSelectedToggle();
		rbEstadoProfesional = rbEstado.getText();
		
		tgEstado.selectedToggleProperty().addListener(i -> {
			RadioButton rbEstadoProf = (RadioButton) tgEstado.getSelectedToggle();
			rbEstadoProfesional = rbEstadoProf.getText();
		});
		
		cmbTipoDocumento.setItems(listaDocumentos);
		
		cmbCondicionIVA.setItems(listaCondicionIVA);

		try {
			mostrarProfesionales();
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
		
		btnCancelar.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});

		FilteredList<Profesional> filteredData = new FilteredList<>(FXCollections.observableList(profesionales));
        tblProfesionales.setItems(filteredData);
	    
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) ->
        filteredData.setPredicate(createPredicate(newValue))
        		);

		Platform.runLater(() -> txtApellido.requestFocus());
	
		btnCancelar.setOnAction(event -> {
			limpiarCampos();
		});
	
		btnImprimir.setOnAction(event -> {
			try {
				URL in = getClass().getResource("/resources/reports/rptProfesionales.jasper");
				JasperReport jr = (JasperReport) JRLoader.loadObject(in);
				JasperPrint jp = JasperFillManager.fillReport(jr, null, DBUtil.conn);
				JasperViewer.viewReport(jp);
			} catch (JRException e) {
				e.printStackTrace();
			}
		});
		
		btnGrabar.setOnAction(event -> {
			try {
				Integer valor = null;
				valor = ProfesionalDAO.buscarProfesional(Integer.valueOf(txtMatricula.getText().trim()));
				switch(valor) { 
				case 0: // la matrícula es única
					if (modificarClicked) { 
						modificarProfesional(selectedIndex);
						modificarClicked = false;
					} else {
						insertarProfesional();
					}
					lblTotalProfesionales.setText(String.valueOf(calcularTotalProfesionales()));
					break; 
				case 1: // la matrícula está repetida, lo tomo como una modificación 
					modificarProfesional(selectedIndex);
					modificarClicked = false;
					break; 
				default: 
				}
				tblProfesionales.setItems(ProfesionalDAO.buscarProfesionales());
			} catch (NumberFormatException | ClassNotFoundException | SQLException e1) {
				e1.printStackTrace();
			}
		});
		
		btnModificar.setOnAction(event -> {
			modificarClicked = true;
			btnGrabar.disableProperty().unbind();
			btnGrabar.setDisable(false);
			tpProfesionales.getSelectionModel().select(0);
		});
		
		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});
		
		btnGrabar.disableProperty().bind(
				tblProfesionales.getSelectionModel().selectedItemProperty().isNotNull()
				.or(txtApellido.textProperty().isEmpty())
				.or(txtNombres.textProperty().isEmpty())
				.or(cmbTipoDocumento.valueProperty().isNull())
				.or(txtNroDocumento.textProperty().isEmpty())
				.or(txtCantModulos.textProperty().isEmpty())
				.or(txtDireccion.textProperty().isEmpty())
				.or(cmbLocalidad.valueProperty().isNull())
				.or(cmbEspecializacion.valueProperty().isNull())
				);
		
		btnModificar.disableProperty().bind(
				tblProfesionales.getSelectionModel().selectedItemProperty().isNull()
				.or(modifiedProperty.not())
				);
	
	}  

	private Predicate<Profesional> createPredicate(String searchText){
	    return profesional -> {
	        if (searchText == null || searchText.isEmpty()) return true;
	        return searchFindProfesional(profesional, searchText);
	    };
	}
	
	private boolean searchFindProfesional(Profesional profesional, String searchText){
        return (profesional.getNombre().toLowerCase().contains(searchText));
//        return (departamento.getNombre().toLowerCase().contains(searchText)) ||
//        		Integer.valueOf(departamento.getId()).toString().equals(searchText);
    }
	
	private void inicializarTablaProfesionales() {
		colMatricula.setCellValueFactory(cellData -> cellData.getValue().matriculaProperty());
		colApellido.setCellValueFactory(cellData -> cellData.getValue().apellidoProperty());
		colNombre.setCellValueFactory(cellData -> cellData.getValue().nombreProperty());
		colCantidadModulos.setCellValueFactory(cellData -> cellData.getValue().cant_modulosProperty());
		colCantidadModulos.setCellValueFactory(cellData -> cellData.getValue().cant_modulosProperty());
		colEstado.setCellValueFactory(cellData -> cellData.getValue().estadoProperty());
	}
	
	private int calcularTotalProfesionales() throws ClassNotFoundException, SQLException {
		try {
			return ProfesionalDAO.totalProfesionales();
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.INFORMATION);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Localidades " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}		
	}
	
	private void mostrarProfesionales() throws SQLException, ClassNotFoundException {
		try {
//			tblDepartamento.setItems(DepartamentoDAO.buscarDepartamentos());
			profesionales = ProfesionalDAO.buscarProfesionales();
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.INFORMATION);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Profesionales " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	private void insertarProfesional() throws SQLException, ClassNotFoundException {
		try {
			ProfesionalDAO.insertarProfesional(idEspecialidad, idDocumento, Long.valueOf(txtNroDocumento.getText().trim()), Integer.valueOf(txtMatricula.getText().trim()), 
					condicionIva, rbTipoFacturacion, Integer.valueOf(txtCantModulos.getText().trim()), txtApellido.getText().trim(), txtNombres.getText().trim(), 
					txtDireccion.getText().trim(), txtCodigoPostal.getText().trim(), txtTelefonoFijo.getText().trim(), txtTelefonoMovil.getText().trim(), idLocalidad, 
					txtEmail.getText().trim(), rbEstadoProfesional);
			limpiarCampos();
		} 
		catch (SQLException e) {
			throw e;
		}
	};
	
	private void modificarProfesional(Integer idprofesional) throws SQLException, ClassNotFoundException {
		try {
			if (idprofesional != null) {
				ProfesionalDAO.modificarProfesional(idprofesional, idEspecialidad, idDocumento, Long.valueOf(txtNroDocumento.getText().trim()),
						Integer.valueOf(txtMatricula.getText().trim()), condicionIva, rbTipoFacturacion, Integer.valueOf(txtCantModulos.getText().trim()), 
						txtApellido.getText().trim(), txtNombres.getText().trim(), txtDireccion.getText().trim(), txtCodigoPostal.getText().trim(), 
						txtTelefonoFijo.getText().trim(), txtTelefonoMovil.getText().trim(), idLocalidad, txtEmail.getText().trim(), rbEstadoProfesional);
				limpiarCampos();
				txtBuscar.requestFocus();
			} else {
				Alert alert2 = new Alert(AlertType.INFORMATION);
				alert2.setTitle("Error de SQL");
				alert2.setContentText("Seleccione un Profesional para modificarlo");
				alert2.showAndWait();
			}
		} catch (SQLException e) {
			throw e;
		}
	}
	
	private void limpiarCampos() {
		tblProfesionales.getSelectionModel().clearSelection();
		txtBuscar.clear();
		txtApellido.clear();
		txtNombres.clear();
		cmbTipoDocumento.setValue(null);
		txtNroDocumento.clear();
		txtMatricula.clear();
		txtCantModulos.clear();
		txtTelefonoFijo.clear();
		txtTelefonoMovil.clear();
		txtDireccion.clear();
		cmbLocalidad.setValue(null);
		cmbCondicionIVA.setValue(null);
		txtCodigoPostal.clear();
		txtEmail.clear();
		cmbEspecializacion.setValue(null);
		rbActivo.setSelected(true);
		rbFactura.setSelected(true);
		txtApellido.requestFocus();
	}
	
}