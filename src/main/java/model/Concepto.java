package model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Concepto {
	
	private IntegerProperty idconcepto;
	private StringProperty descripcion;
	private StringProperty tipomovimiento;
	
	public Concepto() {
    	idconcepto = new SimpleIntegerProperty();
		descripcion = new SimpleStringProperty();
		tipomovimiento = new SimpleStringProperty();
	}

	public Concepto(Integer idconcepto, String descripcion, String tipomovimiento) {
		this.idconcepto = new  SimpleIntegerProperty(idconcepto);
		this.descripcion = new SimpleStringProperty(descripcion);
		this.tipomovimiento = new SimpleStringProperty(tipomovimiento);
	}

	public void setIdconcepto(final int idconcepto) {
		this.idconceptoProperty().set(idconcepto);
	}
	
	public IntegerProperty idconceptoProperty() {
		return this.idconcepto;
	}
	
	public int getIdconcepto() {
		return this.idconceptoProperty().get();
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
	
	public StringProperty tipomovimientoProperty() {
		return this.tipomovimiento;
	}
	
	public String getTipomovimiento() {
		return this.tipomovimientoProperty().get();
	}
	
	public void setTipomovimiento(final String tipomovimiento) {
		this.tipomovimientoProperty().set(tipomovimiento);
	}
	
	@Override
	public String toString() {
		return descripcionProperty().get();
	}
}