package model;
/**
 * Esta clase es usada para el total de expensas y alquiler
 * de cada profesional.
 * La uso en un TableView 
 * 
 */
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Mensual {
	private IntegerProperty cant_modulos;
	private StringProperty profesional;
	private DoubleProperty expensas;
	private DoubleProperty alquiler;
	private DoubleProperty total;
	
	public Mensual() {
		cant_modulos = new SimpleIntegerProperty();
		profesional = new SimpleStringProperty();
		expensas = new SimpleDoubleProperty();
		alquiler = new SimpleDoubleProperty();
		total = new SimpleDoubleProperty();
	}

	public Mensual(Integer cant_modulos, String profesional, Double expensas, Double alquiler, Double total) {
		this.cant_modulos =  new SimpleIntegerProperty(cant_modulos);
		this.profesional = new SimpleStringProperty(profesional);
		this.expensas = new SimpleDoubleProperty(expensas);
		this.alquiler = new SimpleDoubleProperty(alquiler);
		this.total = new SimpleDoubleProperty(total);
	}

	public IntegerProperty cant_modulosProperty() {
		return this.cant_modulos;
	}
	
	public int getCant_modulos() {
		return this.cant_modulosProperty().get();
	}
	
	public void setCant_modulos(final int cant_modulos) {
		this.cant_modulosProperty().set(cant_modulos);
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
	
	public DoubleProperty expensasProperty() {
		return this.expensas;
	}
	
	public double getExpensas() {
		return this.expensasProperty().get();
	}
	
	public void setExpensas(final double expensas) {
		this.expensasProperty().set(expensas);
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
	
	public DoubleProperty totalProperty() {
		return this.total;
	}
	
	public double getTotal() {
		return this.totalProperty().get();
	}
	
	public void setTotal(final double total) {
		this.totalProperty().set(total);
	}
	
}