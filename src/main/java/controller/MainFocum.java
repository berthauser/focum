package controller;
/**
 * Este es el controlador de toda el Área
 * pricipal de trabajo. Abarca los eventos de:
 * 
 *  1. TabHeader
 *  2. Menú Cascada
 *  3. Menú Accordion
 * 
 * 
 */

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXDrawer;
import com.jfoenix.controls.JFXHamburger;
import com.jfoenix.transitions.hamburger.HamburgerSlideCloseTransition;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.Especialidad;
import model.Factura;
import model.Mensual;
import model.Profesional;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import services.CajaDAO;
import services.DBUtil;
import services.EspecialidadDAO;
import services.MovimientoDAO;
import services.ProfesionalDAO;

public class MainFocum {
    @FXML
    private Label lblDataBase;
    @FXML
    private Label lblGaleno;
    @FXML
    private Label lblGastosMes;
    @FXML
    private Label lblModulosMes;
    @FXML
    private Label lblGastosModulo;
    @FXML
    private Label lblTotalAlquileres;
	@FXML
    private JFXHamburger hamburger;
	@FXML
	private JFXButton btnLogin;
	@FXML
	private JFXButton btnSalir;
	@FXML
	private JFXButton btnMovimientos;
	@FXML
	private JFXButton btnVerMovimientos;
	@FXML
	private JFXButton btnBorrarAdmitido;
	@FXML
	private JFXButton btnImprimirMovimientos;
	@FXML
	private JFXButton btnImprimirRecibos;
	@FXML
	private TableView<Mensual> tblMovimientos;
	@FXML
	private TableColumn<Mensual, Number> colModulos;
	@FXML
	private TableColumn<Mensual, String> colProfesional;
	@FXML
	private TableColumn<Mensual, Number> colExpensas;
	@FXML
	private TableColumn<Mensual, Number> colAlquiler;
	@FXML
	private TableColumn<Mensual, Number> colTotal;
	@FXML
	private TableView<Especialidad> tblMargenes;
	@FXML
	private TableColumn<Especialidad, String> colEspecialidad;
	@FXML
	private TableColumn<Especialidad, Double> colMargen;
	@FXML
    private JFXDrawer drawer;
    @FXML
    private JFXButton btnProfesionales;
    @FXML
    private JFXButton btnConceptos;
    @FXML
    private JFXButton btnDepartamentos;
    @FXML
    private JFXButton btnEspecializacion;
    @FXML
    private JFXButton btnDepProvincia;
    @FXML
    private JFXButton btnLocalidades;
    @FXML
    private JFXButton btnConfiguracion;
    @FXML
    private JFXButton btnAbrirMovimientos;
    @FXML
    private JFXButton btnCerrarMovimientos;
    @FXML
    private JFXButton btnAbout;	
    @FXML
    private ImageView imgDrawer;
    @FXML
    private ImageView imgLogo;
	
	public MainFocum() {

	}
	
	private static double dragOffsetX = 0;
	private static double dragOffsetY = 0;
	
	private String fechaApertura;
	private List<String> listaFechas = new ArrayList<>();
	private ObservableList<Factura> facturas = FXCollections.observableArrayList();
	private ObservableList<Mensual> mensuales = FXCollections.observableArrayList();
	private ObservableList<Especialidad> especialidades = FXCollections.observableArrayList();
	private ObservableList<Profesional> profesionalesActivos = FXCollections.observableArrayList();
	
	/**
	 * Initializes the controller class. This method is automatically called
	 * after the fxml file has been loaded.
	 */
	@FXML
	public void initialize() throws FileNotFoundException {
		imgDrawer.setImage(new Image("/resources/images/cool-background.png"));
	    imgDrawer.setSmooth(true);
	    imgDrawer.setPreserveRatio(true);
	    
	    imgLogo.setImage(new Image("/resources/images/hands.png"));
	    imgLogo.setSmooth(true);
	    imgLogo.setPreserveRatio(true);
		
	    inicializarTablaMovimientos();
	    
		inicializarTablaEspecialidades();
		
		Platform.runLater(() -> {
			try {
				DBUtil.dbConnect();
				if (CajaDAO.checkMovimientosAbiertos()) { // hay movimientos abiertos
					btnAbrirMovimientos.setDisable(true);
					btnCerrarMovimientos.setDisable(false);
				} else {
					btnAbrirMovimientos.setDisable(false);
					btnCerrarMovimientos.setDisable(true);
				}
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		});
		
	    HamburgerSlideCloseTransition transition = new HamburgerSlideCloseTransition(hamburger);
        transition.setRate(-1);
        
        hamburger.addEventHandler(MouseEvent.MOUSE_PRESSED, (MouseEvent e) -> {
            transition.setRate(transition.getRate() * -1);
            transition.play();
            
            if (drawer.isOpened()) {
                drawer.close();
            } else {
                drawer.open();
            }
        });
		
		btnLogin.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/login.fxml"));

				Stage stage = new Stage(StageStyle.UNDECORATED);
				stage.initModality(Modality.APPLICATION_MODAL);

				Scene scene = new Scene(root);
				scene.getStylesheets().add("/resources/styles/style.css");
				
				scene.setOnMousePressed(e1 -> {
					dragOffsetX = e1.getSceneX();
					dragOffsetY = e1.getSceneY();
				});

				scene.setOnMouseDragged(e1 -> {
					stage.setX(e1.getScreenX() - dragOffsetX);
					stage.setY(e1.getScreenY() - dragOffsetY);
				});
				
				stage.centerOnScreen();
				stage.setScene(scene);
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}
		});

		btnProfesionales.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/profesionales.fxml"));

				Stage stage = new Stage(StageStyle.UNDECORATED);
				stage.initModality(Modality.APPLICATION_MODAL);
				
				Scene scene = new Scene(root);
				scene.getStylesheets().add("/resources/styles/style.css");
				
				scene.setOnMousePressed(e1 -> {
    				dragOffsetX = e1.getSceneX();
    				dragOffsetY = e1.getSceneY();
    			});

    			scene.setOnMouseDragged(e1 -> {
    				stage.setX(e1.getScreenX() - dragOffsetX);
    				stage.setY(e1.getScreenY() - dragOffsetY);
    			});

    			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
    				if (KeyCode.ESCAPE == ev.getCode()) {
    					stage.close();
    				}
    			});
    			
				stage.centerOnScreen();
				stage.setScene(scene);
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}
		});
		
		btnAbout.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/about.fxml"));
				
				Stage stage = new Stage();
				stage.setAlwaysOnTop(true);
				stage.setResizable(false);
				stage.initStyle(StageStyle.UNDECORATED);
    			stage.initModality(Modality.APPLICATION_MODAL);
				
    			Scene scene = new Scene(root);
    			scene.getStylesheets().add("/resources/styles/style.css");
				
				scene.setOnMousePressed(e1 -> {
    				dragOffsetX = e1.getSceneX();
    				dragOffsetY = e1.getSceneY();
    			});

    			scene.setOnMouseDragged(e1 -> {
    				stage.setX(e1.getScreenX() - dragOffsetX);
    				stage.setY(e1.getScreenY() - dragOffsetY);
    			});

    			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
    				if (KeyCode.ESCAPE == ev.getCode()) {
    					stage.close();
    				}
    			});

				stage.centerOnScreen();
				stage.setScene(scene);
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}

		});
		
		btnConfiguracion.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/configuracion.fxml"));

				
				Stage stage = new Stage();
				stage.initStyle(StageStyle.UNDECORATED);
				stage.initModality(Modality.APPLICATION_MODAL);
				Scene scene = new Scene(root);
				scene.getStylesheets().add("/resources/styles/style.css");

				scene.setOnMousePressed(e1 -> {
    				dragOffsetX = e1.getSceneX();
    				dragOffsetY = e1.getSceneY();
    			});

    			scene.setOnMouseDragged(e1 -> {
    				stage.setX(e1.getScreenX() - dragOffsetX);
    				stage.setY(e1.getScreenY() - dragOffsetY);
    			});

    			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
    				if (KeyCode.ESCAPE == ev.getCode()) {
    					stage.close();
    				}
    			});
				
				stage.setScene(scene);
				stage.centerOnScreen();
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}
		});

		btnMovimientos.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/movimientos.fxml"));

				Stage stage = new Stage();
				stage.initStyle(StageStyle.UNDECORATED);
				stage.initModality(Modality.APPLICATION_MODAL);
				
				Scene scene = new Scene(root);
				scene.getStylesheets().add("/resources/styles/style.css");
				
				scene.setOnMousePressed(e1 -> {
    				dragOffsetX = e1.getSceneX();
    				dragOffsetY = e1.getSceneY();
    			});

    			scene.setOnMouseDragged(e1 -> {
    				stage.setX(e1.getScreenX() - dragOffsetX);
    				stage.setY(e1.getScreenY() - dragOffsetY);
    			});

    			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
    				if (KeyCode.ESCAPE == ev.getCode()) {
    					stage.close();
    				}
    			});
				
				stage.setScene(scene);
				stage.centerOnScreen();
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}
		});

		btnConceptos.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/conceptos.fxml"));
				
				Stage stage = new Stage();
				stage.initStyle(StageStyle.UNDECORATED);
				stage.initModality(Modality.APPLICATION_MODAL);
				
				Scene scene = new Scene(root);
				scene.getStylesheets().add("/resources/styles/style.css");
				
				scene.setOnMousePressed(e1 -> {
    				dragOffsetX = e1.getSceneX();
    				dragOffsetY = e1.getSceneY();
    			});

    			scene.setOnMouseDragged(e1 -> {
    				stage.setX(e1.getScreenX() - dragOffsetX);
    				stage.setY(e1.getScreenY() - dragOffsetY);
    			});

    			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
    				if (KeyCode.ESCAPE == ev.getCode()) {
    					stage.close();
    				}
    			});
				
				stage.setScene(scene);
				stage.centerOnScreen();
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}
		});

		btnDepartamentos.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/departamento.fxml"));

				Stage stage = new Stage();
				stage.initStyle(StageStyle.UNDECORATED);
				stage.initModality(Modality.APPLICATION_MODAL);
				
				Scene scene = new Scene(root);
				scene.getStylesheets().add("/resources/styles/style.css");
				
				scene.setOnMousePressed(e1 -> {
    				dragOffsetX = e1.getSceneX();
    				dragOffsetY = e1.getSceneY();
    			});

    			scene.setOnMouseDragged(e1 -> {
    				stage.setX(e1.getScreenX() - dragOffsetX);
    				stage.setY(e1.getScreenY() - dragOffsetY);
    			});

    			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
    				if (KeyCode.ESCAPE == ev.getCode()) {
    					stage.close();
    				}
    			});
				
				stage.setScene(scene);
				stage.centerOnScreen();
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}
		});

		btnEspecializacion.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/especialidades.fxml"));

				Stage stage = new Stage();
				stage.initStyle(StageStyle.UNDECORATED);
				stage.initModality(Modality.APPLICATION_MODAL);
				
				Scene scene = new Scene(root);
				scene.getStylesheets().add("/resources/styles/style.css");
				
				scene.setOnMousePressed(e1 -> {
    				dragOffsetX = e1.getSceneX();
    				dragOffsetY = e1.getSceneY();
    			});

    			scene.setOnMouseDragged(e1 -> {
    				stage.setX(e1.getScreenX() - dragOffsetX);
    				stage.setY(e1.getScreenY() - dragOffsetY);
    			});

    			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
    				if (KeyCode.ESCAPE == ev.getCode()) {
    					stage.close();
    				}
    			});
				
				stage.setScene(scene);
				stage.centerOnScreen();
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}
		});

		btnLocalidades.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader();
				Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/localidades.fxml"));

				Stage stage = new Stage();
				stage.initStyle(StageStyle.UNDECORATED);
				stage.initModality(Modality.APPLICATION_MODAL);
				
				Scene scene = new Scene(root);
				scene.getStylesheets().add("/resources/styles/style.css");
				
				scene.setOnMousePressed(e1 -> {
    				dragOffsetX = e1.getSceneX();
    				dragOffsetY = e1.getSceneY();
    			});

    			scene.setOnMouseDragged(e1 -> {
    				stage.setX(e1.getScreenX() - dragOffsetX);
    				stage.setY(e1.getScreenY() - dragOffsetY);
    			});

    			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
    				if (KeyCode.ESCAPE == ev.getCode()) {
    					stage.close();
    				}
    			});
				
				stage.setScene(scene);
				stage.centerOnScreen();
				stage.show();

			} catch (IOException e1) {
				e1.printStackTrace();
			}
		});
		
		btnAbrirMovimientos.setOnAction(event -> {
			if (showAperturaMovimientos()) {
				btnAbrirMovimientos.setDisable(true);
				btnCerrarMovimientos.setDisable(false);
			}
		});
		
		btnCerrarMovimientos.setOnAction(event -> {
			if (showCierreMovimientos()) {
				btnAbrirMovimientos.setDisable(false);
				btnCerrarMovimientos.setDisable(true);
			}
		});
		
		btnVerMovimientos.setOnAction(event -> {
			final Double totalGastoModulo;
			final Double galeno;
			try {
				lblGastosMes.setText(String.format("%.2f", MovimientoDAO.totalGastos()));
				lblModulosMes.setText(String.valueOf(MovimientoDAO.totalModulosMes()));
				
				totalGastoModulo = MovimientoDAO.totalGastosModulo();
				lblGastosModulo.setText(String.format("%.2f", totalGastoModulo));
				
				galeno = MovimientoDAO.getGaleno();
				lblGaleno.setText(String.format("%.2f", galeno));
				
				lblTotalAlquileres.setText(String.format("%.2f", MovimientoDAO.getTotalAlquileres()));
				
				mensuales = MovimientoDAO.movimientosMensuales(totalGastoModulo, galeno);
				tblMovimientos.setItems(mensuales);
				
				especialidades = EspecialidadDAO.buscarEspecialidades();
				tblMargenes.setItems(especialidades);
				
			} catch (ClassNotFoundException | SQLException e) {
				e.printStackTrace();
			}
		});
		
		btnImprimirMovimientos.setOnAction(event -> {
			JRBeanCollectionDataSource bcDs = new JRBeanCollectionDataSource(mensuales);
			try {
				URL in = getClass().getResource("/resources/reports/rptGastosMensuales.jasper");
				JasperReport jr = (JasperReport) JRLoader.loadObject(in);
				JasperPrint jp = JasperFillManager.fillReport(jr, null, bcDs);
				JasperViewer.viewReport(jp, false);
			} catch (JRException e) {
				e.printStackTrace();
			}
		});
		
		btnImprimirRecibos.setOnAction(event -> {
			try {
				listaFechas = CajaDAO.getMovimientoAbierto();
				fechaApertura = listaFechas.get(4);
				profesionalesActivos = ProfesionalDAO.getProfesionalesActivos();

				Map<String, Object> mapParam = new HashMap<>();

				profesionalesActivos.forEach((profesionalActivo) -> {

					mapParam.put("fecha", DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).format(LocalDate.now()));
					mapParam.put("profesional", profesionalActivo.profesionalProperty().getValue());
					mapParam.put("modulosContratados", profesionalActivo.cant_modulosProperty().getValue());

					String mes = listaFechas.get(2);
					String anio = listaFechas.get(1);

					switch(mes)	{ 
					case "01": 
						mapParam.put("periodo", "ENERO/" + anio);
						break; 
					case "02":
						mapParam.put("periodo", "FEBRERO/" + anio);
						break; 
					case "03": 
						mapParam.put("periodo", "MARZO/" + anio);
						break; 
					case "04": 
						mapParam.put("periodo", "ABRIL/" + anio);
						break; 
					case "05": 
						mapParam.put("periodo", "MAYO/" + anio);
						break; 
					case "06": 
						mapParam.put("periodo", "JUNIO/" + anio);
						break;
					case "07": 
						mapParam.put("periodo", "JULIO/" + anio);
						break;
					case "08": 
						mapParam.put("periodo", "AGOSTO/" + anio);
						break;
					case "09": 
						mapParam.put("periodo", "SEPTIEMBRE/" + anio);
						break;
					case "10": 
						mapParam.put("periodo", "OCTUBRE/" + anio);
						break;
					case "11": 
						mapParam.put("periodo", "NOVIEMBRE/" + anio);
						break;
					case "12": 
						mapParam.put("periodo", "DICIEMBRE/" + anio);
						break;
					default: 
						mapParam.put("periodo", "ERROR. VERIFICAR MES"); 
					} 

					mapParam.put("totalExpensas", Double.parseDouble(lblGastosMes.getText().replace(",", ".")));
					mapParam.put("totalModulos", Double.parseDouble(lblModulosMes.getText()));
					mapParam.put("totalGastosModulo", Double.parseDouble(lblGastosModulo.getText().replace(",", ".")));
					
					try {
						facturas = MovimientoDAO.getMovimientosMensuales(Double.valueOf(lblModulosMes.getText().replace(",", ".")),
								Double.valueOf(lblGastosModulo.getText().replace(",", ".")), 
								Double.valueOf(lblGaleno.getText().replace(",", ".")), 
								fechaApertura, 
								profesionalActivo.getMatricula());
					} catch (NumberFormatException | ClassNotFoundException | SQLException e2) {
						e2.printStackTrace();
					}
					
					JRBeanCollectionDataSource bcDs = new JRBeanCollectionDataSource(facturas);
					
					try {
						URL in = getClass().getResource("/resources/reports/rptFactura.jasper");
						JasperReport jr = (JasperReport) JRLoader.loadObject(in);
						JasperPrint jp = JasperFillManager.fillReport(jr, mapParam, bcDs);
						JasperPrintManager.printReport(jp,false);
						tblMovimientos.getItems().clear();
						
					} catch (JRException e2) {
						e2.printStackTrace();
					}
						
				});
			} catch (ClassNotFoundException | SQLException e1) {
				e1.printStackTrace();
			}

		});
		
		btnSalir.setOnAction(event -> {
			try {
				DBUtil.dbDisconnect();
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
			Platform.exit();
			System.exit(0);
		});
		
		final BooleanBinding selected = Bindings.isNull(tblMovimientos.getSelectionModel().selectedItemProperty());
		
		btnMovimientos.disableProperty().bind(btnAbrirMovimientos.disableProperty().not());
		btnImprimirRecibos.disableProperty().bind(selected);

	}
	
	private boolean showAperturaMovimientos() {
		try {
			FXMLLoader loader = new FXMLLoader();
			Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/aperturaMovimientos.fxml"));
			
			Stage stage = new Stage();
			stage.initStyle(StageStyle.UNDECORATED);
			stage.initModality(Modality.APPLICATION_MODAL);
			
			Scene scene = new Scene(root);
			scene.getStylesheets().add("/styles/style.css");
			
			scene.setOnMousePressed(e1 -> {
				dragOffsetX = e1.getSceneX();
				dragOffsetY = e1.getSceneY();
			});
			
			scene.setOnMouseDragged(e1 -> {
				stage.setX(e1.getScreenX() - dragOffsetX);
				stage.setY(e1.getScreenY() - dragOffsetY);
			});
			
			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
				if (KeyCode.ESCAPE == ev.getCode()) {
					stage.close();
				}
			});
			
			stage.setScene(scene);
			stage.centerOnScreen();
			stage.showAndWait();

			Apertura apertura = loader.getController();
			
			return apertura.isbtnAbrirMovimientosClicked();
			
		} catch (IOException e1) {
			e1.printStackTrace();
			return false;
		}
	}
	
	private boolean showCierreMovimientos() {
		try {
			FXMLLoader loader = new FXMLLoader();
			Parent root = (Parent) loader.load(getClass().getResourceAsStream("/resources/fxml/cierreMovimientos.fxml"));
			
			Stage stage = new Stage();
			stage.initStyle(StageStyle.UNDECORATED);
			stage.initModality(Modality.APPLICATION_MODAL);
			
			Scene scene = new Scene(root);
			scene.getStylesheets().add("/resources/styles/style.css");
			
			scene.setOnMousePressed(e1 -> {
				dragOffsetX = e1.getSceneX();
				dragOffsetY = e1.getSceneY();
			});
			
			scene.setOnMouseDragged(e1 -> {
				stage.setX(e1.getScreenX() - dragOffsetX);
				stage.setY(e1.getScreenY() - dragOffsetY);
			});
			
			stage.addEventHandler(KeyEvent.KEY_PRESSED, (KeyEvent ev) -> {
				if (KeyCode.ESCAPE == ev.getCode()) {
					stage.close();
				}
			});
			
			stage.setScene(scene);
			stage.centerOnScreen();
			stage.showAndWait();
			
			Cierre cierre = loader.getController();
			
			return cierre.isbtnCerrarMovimientosClicked();
			
		} catch (IOException e1) {
			e1.printStackTrace();
			return false;
		}
	}
	
	private void inicializarTablaMovimientos() {
		colModulos.setCellValueFactory(data -> data.getValue().cant_modulosProperty());
		colProfesional.setCellValueFactory(data -> data.getValue().profesionalProperty());
		colExpensas.setCellValueFactory(data ->  data.getValue().expensasProperty());
		colAlquiler.setCellValueFactory(data -> data.getValue().alquilerProperty());
		colTotal.setCellValueFactory(data -> data.getValue().totalProperty());
	};
	
	private void inicializarTablaEspecialidades() {
		colEspecialidad.setCellValueFactory(cellData -> cellData.getValue().nombreProperty());
		colMargen.setCellValueFactory(cellData -> cellData.getValue().margen_gananciaProperty().asObject());
	}
		
}