package controller;

import java.io.FileNotFoundException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXComboBox;
import com.jfoenix.controls.JFXDatePicker;
import com.jfoenix.controls.JFXTextArea;
import com.jfoenix.controls.JFXTextField;
import com.jfoenix.validation.RequiredFieldValidator;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import model.Concepto;
import model.Movimiento;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import services.CajaDAO;
import services.ConceptoDAO;
import services.MovimientoDAO;
import services.DBUtil;

public class Movimientos {
    @FXML
    private JFXDatePicker dpFecha;
    @FXML
    private JFXComboBox<Concepto> cmbConcepto;
    @FXML
    private JFXTextField txtMonto;
    @FXML
    private JFXTextArea txaObservaciones;
    @FXML
    private TableView<Movimiento> tblMovimientos;
    @FXML
    private TableColumn<Movimiento, LocalDate> colFecha;
    @FXML
    private TableColumn<Movimiento, String> colConcepto;
    @FXML
    private TableColumn<Movimiento, Number> colMonto;
    @FXML
    private TableColumn<Movimiento, String> colTipoMovimiento;
    @FXML
    private TableColumn<Movimiento, String> colInfoAdicional;
    @FXML
    private JFXTextField txtTotal;
    @FXML
    private JFXButton btnModificar;
    @FXML
    private JFXButton btnBorrar;
    @FXML
    private JFXButton btnImprimir;
    @FXML
    private JFXButton btnSalir;
    @FXML
    private JFXButton btnGrabarMovimiento;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblHora;
    @FXML
    private Label lblMes;
    
    public Movimientos() {
	
	}
	
	private String concepto;
	private Integer idConcepto;
	private String fechaApertura;
	private Integer selectedIndex;
	private String tipoMovimiento;
	private static final String MSG = "Requerido";
	private List<String> listaFechas = new ArrayList<>();
	private RequiredFieldValidator validator = new RequiredFieldValidator();
	private DateTimeFormatter dtf =  DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private ObservableList<Concepto> listaConceptos = FXCollections.observableArrayList();
	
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
		
		dpFecha.setValue(localDate);
		
        lblFecha.setText(localDate.format(DateTimeFormatter.ofPattern("E dd MMM yyyy")));
        
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {        
        	LocalTime currentTime = LocalTime.now();
        	lblHora.setText(currentTime.getHour() + ":" + currentTime.getMinute() + ":" + currentTime.getSecond());
        }), new KeyFrame(Duration.seconds(1))
        		);
        
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
        
		validator.setMessage(MSG);
		
		dpFecha.getValidators().add(validator);
		
		dpFecha.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				dpFecha.validate();
			}
		});

		dpFecha.setOnKeyReleased(e -> {
			modifiedProperty.set(true);
		});
		
		dpFecha.setOnAction(f -> {
			try {
				if (!CajaDAO.checkFecha(dpFecha.getValue().toString())) { // la fecha NO está dentro del mes de movimientos
					Alert alert2 = new Alert(AlertType.ERROR);
					alert2.setTitle("Error de Fecha");
					alert2.setContentText("La fecha del movimiento no está dentro del mes");
					alert2.show();
					dpFecha.setValue(localDate);
					dpFecha.requestFocus();
				}
			} catch (ClassNotFoundException | SQLException e1) {
				e1.printStackTrace();
			}
		});
		
		cmbConcepto.getValidators().add(validator);
		
		cmbConcepto.focusedProperty().addListener((o, oldVal, newVal) -> {
	        if (!newVal) {
	            cmbConcepto.validate();
	        }
	    });
		
		cmbConcepto.valueProperty().addListener((obs, oldItem, newItem) -> {
			if (!(newItem == null)) {
				idConcepto = newItem.getIdconcepto();
				concepto = newItem.getDescripcion();
				tipoMovimiento = newItem.getTipomovimiento();
				modifiedProperty.set(true);
			}
		});

		txtMonto.getValidators().add(validator);

		txtMonto.focusedProperty().addListener((o, oldVal, newVal) -> {
			if (!newVal) {
				txtMonto.validate();
			}
		});
				
		try {
			listaConceptos = ConceptoDAO.buscarConceptos();
			cmbConcepto.setItems(listaConceptos);
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
		
		inicializarTablaMovimientos();
		
		tblMovimientos.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
			
			modifiedProperty.set(false);

			if (newValue != null) {
				
				Predicate<Concepto> matcher = data1 -> {
					return (data1.getDescripcion()).equals(newValue.getConcepto());
				};

				dpFecha.setValue(newValue.getFecha());

				Optional<Concepto> opt = listaConceptos.stream().filter(matcher).findAny();
				cmbConcepto.setValue(opt.get());

				txtMonto.setText(String.valueOf(newValue.getImporte()));
				txaObservaciones.setText(newValue.getInfo_adicional());
				selectedIndex = newValue.getIdmovimiento();
			} else  {
				cmbConcepto.setValue(null);
				txtMonto.clear();
				txaObservaciones.clear();
			}
		}
				);
		
		try {
			listaFechas = CajaDAO.getMovimientoAbierto();
			
			String mes = listaFechas.get(2);
			fechaApertura = listaFechas.get(4);
			
			switch(mes)	{ 
			case "01": 
				lblMes.setText("ENERO");
				break; 
			case "02":
				lblMes.setText("FEBRERO");
				break; 
			case "03": 
				lblMes.setText("MARZO");
				break; 
			case "04": 
				lblMes.setText("ABRIL");
				break; 
			case "05": 
				lblMes.setText("MAYO");
				break; 
			case "06": 
				lblMes.setText("JUNIO");
				break;
			case "07": 
				lblMes.setText("JULIO");
				break;
			case "08": 
				lblMes.setText("AGOSTO");
				break;
			case "09": 
				lblMes.setText("SEPTIEMBRE");
				break;
			case "10": 
				lblMes.setText("OCTUBRE");
				break;
			case "11": 
				lblMes.setText("NOVIEMBRE");
				break;
			case "12": 
				lblMes.setText("DICIEMBRE");
				break;
			default: 
				lblMes.setText("ERROR. VERIFICAR MES"); 
			} 
			
		} catch (ClassNotFoundException | SQLException e2) {
			e2.printStackTrace();
		}
		
		try {
			tblMovimientos.setItems(MovimientoDAO.buscarMovimientos());
			calcularTotales();
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}

		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});
		
		btnGrabarMovimiento.setOnAction(event -> {
			try {
				insertarMovimiento();
				tblMovimientos.setItems(MovimientoDAO.buscarMovimientos());
				calcularTotales();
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
							borrarMovimiento(selectedIndex);
						} catch (ClassNotFoundException | SQLException e1) {
							e1.printStackTrace();
						}
					else {
						dpFecha.requestFocus();
					}
				});
			}
		});
		
		btnModificar.setOnAction(event -> {
			try {
				modificarMovimiento(selectedIndex);
				tblMovimientos.setItems(MovimientoDAO.buscarMovimientos());
				calcularTotales();
				dpFecha.setValue(localDate);
				dpFecha.requestFocus();
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		});
		
		btnImprimir.setOnAction(event -> {
			try {
				URL in = getClass().getResource("/resources/reports/rptMovimientos.jasper");
				JasperReport jr = (JasperReport) JRLoader.loadObject(in);
				
				Map<String, Object> map = new HashMap<>();
				
				map.put("Mes", lblMes.getText());
				map.put("Fecha", fechaApertura);
				
				JasperPrint jp = JasperFillManager.fillReport(jr, map, DBUtil.conn);
				JasperViewer.viewReport(jp, false);
			} catch (JRException e) {
				e.printStackTrace();
			}
		});
		
		btnGrabarMovimiento.disableProperty().bind(
				(dpFecha.valueProperty().isNull())
				.or(txtMonto.textProperty().isEmpty())
				.or(cmbConcepto.valueProperty().isNull())
				);
		
		btnBorrar.disableProperty().bind(
				tblMovimientos.getSelectionModel().selectedItemProperty().isNull()
				);

		btnModificar.disableProperty().bind(
				tblMovimientos.getSelectionModel().selectedItemProperty().isNull()
				.or(modifiedProperty.not())
				.or(dpFecha.valueProperty().isNull())
				.or(txtMonto.textProperty().isEmpty())
				.or(cmbConcepto.valueProperty().isNull())
				);
		
		btnSalir.setOnAction(event -> {
			((Node) (event.getSource())).getScene().getWindow().hide();
		});
		
		Platform.runLater(() -> dpFecha.requestFocus());
		
	}
	
	private void calcularTotales() {
		double total = 0.0;
		total = tblMovimientos.getItems().stream().map(
				(item) -> item.getImporte()).reduce(total, (accumulator, _item) -> accumulator + _item);
		txtTotal.setText(String.valueOf(total));
	}

	private void inicializarTablaMovimientos() {
		colFecha.setCellValueFactory(cellData -> cellData.getValue().fechaProperty());
		colConcepto.setCellValueFactory(cellData -> cellData.getValue().conceptoProperty());
		colMonto.setCellValueFactory(cellData -> cellData.getValue().importeProperty());
		colTipoMovimiento.setCellValueFactory(cellData -> cellData.getValue().tipoMovimientoProperty());
		colInfoAdicional.setCellValueFactory(cellData -> cellData.getValue().info_adicionalProperty());
	}
	
	private void insertarMovimiento() throws SQLException, ClassNotFoundException {
		try {
			String fechaMovimiento = dpFecha.getValue().format(dtf);
			MovimientoDAO.insertarMovimiento(idConcepto, fechaMovimiento, Double.valueOf(txtMonto.getText().trim()), txaObservaciones.getText().trim());
			limpiarCampos();
		} 
		catch (SQLException e) {
			throw e;
		}
	};
	
	private void borrarMovimiento(Integer idmovimiento) throws SQLException, ClassNotFoundException {
		MovimientoDAO.borrarMovimiento(idmovimiento);
		tblMovimientos.getItems().remove(tblMovimientos.getSelectionModel().getSelectedIndex());
	}
	
	private void modificarMovimiento(Integer idmovimiento) throws SQLException, ClassNotFoundException {
		try {
			if (idmovimiento!= null) {
				MovimientoDAO.modificarMovimiento(idmovimiento, idConcepto, dpFecha.getValue().format(dtf), Double.valueOf(txtMonto.getText().trim()), txaObservaciones.getText().trim());
				limpiarCampos();
			} else {
				Alert alert2 = new Alert(AlertType.INFORMATION);
				alert2.setTitle("Error de SQL");
				alert2.setContentText("Seleccione un Movimiento para modificarlo");
				alert2.showAndWait();
			}
		} catch (SQLException e) {
			throw e;
		}
	}

	private void limpiarCampos() {
		txaObservaciones.clear();
		txtMonto.clear();
		cmbConcepto.setValue(null);
	};
	
}  