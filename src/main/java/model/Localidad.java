package model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Localidad {
	IntegerProperty idlocalidad;
	StringProperty nombre;
	IntegerProperty codigo_postal;
	StringProperty provincia;
	
	public Localidad() {
		idlocalidad = new SimpleIntegerProperty();
		nombre = new SimpleStringProperty();
		codigo_postal = new SimpleIntegerProperty();
		provincia = new SimpleStringProperty();
	}

	public Localidad(Integer idlocalidad, String nombre, Integer codigo_postal,	String provincia) {
		this.idlocalidad.set(idlocalidad);
		this.nombre.set(nombre);
		this.codigo_postal.set(codigo_postal);
		this.provincia.set(provincia);
	}

	public IntegerProperty idlocalidadProperty() {
		return this.idlocalidad;
	}

	public int getIdlocalidad() {
		return this.idlocalidadProperty().get();
	}
	
	public void setIdlocalidad(final int idlocalidad) {
		this.idlocalidadProperty().set(idlocalidad);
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
	
	public IntegerProperty codigo_postalProperty() {
		return this.codigo_postal;
	}
	
	public int getCodigo_postal() {
		return this.codigo_postalProperty().get();
	}
	
	public void setCodigo_postal(final int codigo_postal) {
		this.codigo_postalProperty().set(codigo_postal);
	}
	
	public StringProperty provinciaProperty() {
		return this.provincia;
	}
	
	public String getProvincia() {
		return this.provinciaProperty().get();
	}
	
	public void setProvincia(final String provincia) {
		this.provinciaProperty().set(provincia);
	}

	@Override
	public String toString() {
		return nombreProperty().get();
	}
	
}