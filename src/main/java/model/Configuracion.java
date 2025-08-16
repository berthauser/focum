package model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class Configuracion {
	IntegerProperty idconfiguracion;
	DoubleProperty unidad_medida;
	IntegerProperty cant_consultorios;
	IntegerProperty horas_por_modulo;
	
	public Configuracion() {
		 idconfiguracion = new SimpleIntegerProperty();
		 unidad_medida = new SimpleDoubleProperty();
		 cant_consultorios = new SimpleIntegerProperty();
		 horas_por_modulo = new SimpleIntegerProperty();
	}

	public Configuracion(Integer idconfiguracion, Double unidad_medida, Integer cant_consultorios, Integer horas_por_modulo) {
		this.idconfiguracion.set(idconfiguracion);
		this.unidad_medida.set(unidad_medida);
		this.cant_consultorios.set(cant_consultorios);
		this.horas_por_modulo.set(horas_por_modulo);
	}

	public IntegerProperty idconfiguracionProperty() {
		return this.idconfiguracion;
	}
	
	public int getIdconfiguracion() {
		return this.idconfiguracionProperty().get();
	}
	
	public void setIdconfiguracion(final int idconfiguracion) {
		this.idconfiguracionProperty().set(idconfiguracion);
	}
	
	public DoubleProperty unidad_medidaProperty() {
		return this.unidad_medida;
	}
	
	public double getUnidad_medida() {
		return this.unidad_medidaProperty().get();
	}
	
	public void setUnidad_medida(final double unidad_medida) {
		this.unidad_medidaProperty().set(unidad_medida);
	}
	
	public IntegerProperty cant_consultoriosProperty() {
		return this.cant_consultorios;
	}
	
	public int getCant_consultorios() {
		return this.cant_consultoriosProperty().get();
	}
	
	public void setCant_consultorios(final int cant_consultorios) {
		this.cant_consultoriosProperty().set(cant_consultorios);
	}
	
	public IntegerProperty horas_por_moduloProperty() {
		return this.horas_por_modulo;
	}
	
	public int getHoras_por_modulo() {
		return this.horas_por_moduloProperty().get();
	}
	
	public void setHoras_por_modulo(final int horas_por_modulo) {
		this.horas_por_moduloProperty().set(horas_por_modulo);
	}
	
}