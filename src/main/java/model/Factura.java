package model;
import java.time.LocalDate;

/**
 * Esta clase es usada para las facturas
 * de cada profesional. 
 * 
 */
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Factura {
	private SimpleObjectProperty<LocalDate> fecha_movimiento;
	private StringProperty descripcion;
	private DoubleProperty importe;
	private DoubleProperty proporcional;
	private SimpleObjectProperty<LocalDate> fecha_emision;
	private StringProperty profesional;
	private DoubleProperty cant_modulos;
	private DoubleProperty total;
	private DoubleProperty total_expensas;
	private DoubleProperty total_modulos;
	private DoubleProperty total_gastos_modulos;
	private DoubleProperty monto_expensas;
	private DoubleProperty alquiler;
	private DoubleProperty total_general;
	
	public Factura() {
		fecha_movimiento = new SimpleObjectProperty<>();
		descripcion = new SimpleStringProperty();
		importe = new SimpleDoubleProperty();
		proporcional = new SimpleDoubleProperty();
		fecha_emision = new SimpleObjectProperty<>();
		profesional = new SimpleStringProperty();
		cant_modulos = new SimpleDoubleProperty();
		total = new SimpleDoubleProperty();
		total_expensas = new SimpleDoubleProperty();
		total_modulos = new SimpleDoubleProperty();
		total_gastos_modulos = new SimpleDoubleProperty();
		monto_expensas = new SimpleDoubleProperty();
		alquiler = new SimpleDoubleProperty();
		total_general = new SimpleDoubleProperty();
	}

	public Factura(LocalDate fecha_movimiento, String descripcion, Double importe, Double proporcional, LocalDate fecha_emision, String profesional,
			Double cant_modulos, Double total, Double total_expensas, Double total_modulos, Double total_gastos_modulos, Double monto_expensas,
			Double alquiler, Double total_general) {
		this.fecha_movimiento = new SimpleObjectProperty<>(fecha_movimiento);
		this.descripcion = new SimpleStringProperty(descripcion);
		this.importe = new SimpleDoubleProperty(importe);
		this.proporcional = new SimpleDoubleProperty(proporcional);
		this.fecha_emision = new SimpleObjectProperty<>(fecha_emision);
		this.profesional = new SimpleStringProperty(profesional);
		this.cant_modulos = new SimpleDoubleProperty(cant_modulos);
		this.total = new SimpleDoubleProperty(total);
		this.total_expensas = new SimpleDoubleProperty(total_expensas);
		this.total_modulos = new SimpleDoubleProperty(total_modulos);
		this.total_gastos_modulos = new SimpleDoubleProperty(total_gastos_modulos);
		this.monto_expensas = new SimpleDoubleProperty(monto_expensas);
		this.alquiler = new SimpleDoubleProperty(alquiler);
		this.total_general = new SimpleDoubleProperty(total_general);
	}

	public SimpleObjectProperty<LocalDate> fecha_movimientoProperty() {
		return this.fecha_movimiento;
	}
	
	public LocalDate getFecha_movimiento() {
		return this.fecha_movimientoProperty().get();
	}
	
	public void setFecha_movimiento(final LocalDate fecha_movimiento) {
		this.fecha_movimientoProperty().set(fecha_movimiento);
	}
	
	public StringProperty descripcionProperty() {
		return this.descripcion;
	}
	
	public String getDescripcion() {
		return this.descripcionProperty().get();
	}
	
	public void setDescripcion(final String descripcion) {
		this.descripcionProperty().set(descripcion);
	}
	
	public DoubleProperty importeProperty() {
		return this.importe;
	}
	
	public double getImporte() {
		return this.importeProperty().get();
	}
	
	public void setImporte(final double importe) {
		this.importeProperty().set(importe);
	}
	
	public DoubleProperty proporcionalProperty() {
		return this.proporcional;
	}
	
	public double getProporcional() {
		return this.proporcionalProperty().get();
	}
	
	public void setProporcional(final double proporcional) {
		this.proporcionalProperty().set(proporcional);
	}
	
	public SimpleObjectProperty<LocalDate> fecha_emisionProperty() {
		return this.fecha_emision;
	}
	
	public LocalDate getFecha_emision() {
		return this.fecha_emisionProperty().get();
	}
	
	public void setFecha_emision(final LocalDate fecha_emision) {
		this.fecha_emisionProperty().set(fecha_emision);
	}
	
	public StringProperty profesionalProperty() {
		return this.profesional;
	}
	
	public String getProfesional() {
		return this.profesionalProperty().get();
	}
	
	public void setProfesional(final String profesional) {
		this.profesionalProperty().set(profesional);
	}
	
	public DoubleProperty cant_modulosProperty() {
		return this.cant_modulos;
	}
	
	public double getCant_modulos() {
		return this.cant_modulosProperty().get();
	}
	
	public void setCant_modulos(final double cant_modulos) {
		this.cant_modulosProperty().set(cant_modulos);
	}
	
	public DoubleProperty totalProperty() {
		return this.total;
	}
	
	public double getTotal() {
		return this.totalProperty().get();
	}
	
	public void setTotal(final double total) {
		this.totalProperty().set(total);
	}
	
	public DoubleProperty total_expensasProperty() {
		return this.total_expensas;
	}
	
	public double getTotal_expensas() {
		return this.total_expensasProperty().get();
	}
	
	public void setTotal_expensas(final double total_expensas) {
		this.total_expensasProperty().set(total_expensas);
	}
	
	public DoubleProperty total_modulosProperty() {
		return this.total_modulos;
	}
	
	public double getTotal_modulos() {
		return this.total_modulosProperty().get();
	}
	
	public void setTotal_modulos(final double total_modulos) {
		this.total_modulosProperty().set(total_modulos);
	}
	
	public DoubleProperty total_gastos_modulosProperty() {
		return this.total_gastos_modulos;
	}
	
	public double getTotal_gastos_modulos() {
		return this.total_gastos_modulosProperty().get();
	}
	
	public void setTotal_gastos_modulos(final double total_gastos_modulos) {
		this.total_gastos_modulosProperty().set(total_gastos_modulos);
	}
	
	public DoubleProperty monto_expensasProperty() {
		return this.monto_expensas;
	}
	
	public double getMonto_expensas() {
		return this.monto_expensasProperty().get();
	}
	
	public void setMonto_expensas(final double monto_expensas) {
		this.monto_expensasProperty().set(monto_expensas);
	}
	
	public DoubleProperty alquilerProperty() {
		return this.alquiler;
	}
	
	public double getAlquiler() {
		return this.alquilerProperty().get();
	}
	
	public void setAlquiler(final double alquiler) {
		this.alquilerProperty().set(alquiler);
	}
	
	public DoubleProperty total_generalProperty() {
		return this.total_general;
	}
	
	public double getTotal_general() {
		return this.total_generalProperty().get();
	}
	
	public void setTotal_general(final double total_general) {
		this.total_generalProperty().set(total_general);
	}
	
}