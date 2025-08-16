package model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Especialidad {
	IntegerProperty idespecialidad;
	StringProperty nombre;
	DoubleProperty margen_ganancia;
	IntegerProperty iddepto;
	// atributos auxiliares	
	private StringProperty departamento;
	
	public Especialidad() {
		idespecialidad = new SimpleIntegerProperty();
		nombre= new SimpleStringProperty();
		margen_ganancia= new SimpleDoubleProperty();
		iddepto = new SimpleIntegerProperty();
		departamento = new SimpleStringProperty();
	}

	public Especialidad(Integer idespecialidad, String nombre, Double margen_ganancia, Integer iddepto, String departamento) {
		this.idespecialidad = new SimpleIntegerProperty(idespecialidad);
		this.nombre= new SimpleStringProperty(nombre);
		this.margen_ganancia= new SimpleDoubleProperty(margen_ganancia);
		this.iddepto = new SimpleIntegerProperty(iddepto);
		this.departamento = new SimpleStringProperty(departamento);
	}
	
	public IntegerProperty idespecialidadProperty() {
		return this.idespecialidad;
	}
	
	public int getIdespecialidad() {
		return this.idespecialidadProperty().get();
	}
	
	public void setIdespecialidad(final int idespecialidad) {
		this.idespecialidadProperty().set(idespecialidad);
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
	
	public DoubleProperty margen_gananciaProperty() {
		return this.margen_ganancia;
	}
	
	public double getMargen_ganancia() {
		return this.margen_gananciaProperty().get();
	}
	
	public void setMargen_ganancia(final double margen_ganancia) {
		this.margen_gananciaProperty().set(margen_ganancia);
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

	public StringProperty departamentoProperty() {
		return this.departamento;
	}
	

	public String getDepartamento() {
		return this.departamentoProperty().get();
	}
	
	public void setDepartamento(final String departamento) {
		this.departamentoProperty().set(departamento);
	}
	
	@Override
	public String toString() {
		return nombreProperty().get();
	}
	
	
	
}