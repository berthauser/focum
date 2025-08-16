package model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Departamento {
	private IntegerProperty iddepto;
	private StringProperty nombre;
	
	public Departamento() {
		iddepto = new SimpleIntegerProperty();
		nombre = new SimpleStringProperty();
	}

	public Departamento(Integer iddepto, String nombre) {
		this.iddepto = new  SimpleIntegerProperty(iddepto);
		this.nombre = new SimpleStringProperty(nombre);
	}

	public IntegerProperty iddeptoProperty() {
		return this.iddepto;
	}
	
	public int getIddepto() {
		return this.iddeptoProperty().get();
	}
	
	public void setIddepto(final int iddepto) {
		this.iddeptoProperty().set(iddepto);
	}
	
	public StringProperty nombreProperty() {
		return this.nombre;
	}
	
	public String getNombre() {
		return this.nombreProperty().get();
	}
	
	public void setNombre(final String nombre) {
		this.nombreProperty().set(nombre);
	}
	
	@Override
	public String toString() {
		return nombreProperty().get();
	}
	
}	