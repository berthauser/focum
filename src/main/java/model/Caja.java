package model;

import java.time.LocalDate;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

public class Caja {
	IntegerProperty idcaja;
	SimpleObjectProperty<LocalDate> apertura;
	SimpleObjectProperty<LocalDate> cierre;
	
	public Caja () {
		idcaja = new SimpleIntegerProperty();
		apertura = new SimpleObjectProperty<>();
		cierre = new SimpleObjectProperty<>();
	}
	
	public Caja(Integer idcaja, LocalDate apertura, LocalDate cierre) {
		this.idcaja.set(idcaja);
		this.apertura.set(apertura);
		this.cierre.set(cierre);
	}

	public IntegerProperty idcajaProperty() {
		return this.idcaja;
	}
	
	public int getIdcaja() {
		return this.idcajaProperty().get();
	}
	
	public void setIdcaja(final int idcaja) {
		this.idcajaProperty().set(idcaja);
	}
	
	public SimpleObjectProperty<LocalDate> aperturaProperty() {
		return this.apertura;
	}
	
	public LocalDate getApertura() {
		return this.aperturaProperty().get();
	}
	
	public void setApertura(final LocalDate apertura) {
		this.aperturaProperty().set(apertura);
	}
	
	public SimpleObjectProperty<LocalDate> cierreProperty() {
		return this.cierre;
	}
	
	public LocalDate getCierre() {
		return this.cierreProperty().get();
	}
	
	public void setCierre(final LocalDate cierre) {
		this.cierreProperty().set(cierre);
	}

}