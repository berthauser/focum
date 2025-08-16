package model;

import java.time.LocalDate;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Movimiento {
	private IntegerProperty idmovimiento;
	private IntegerProperty idconcepto;
	private SimpleObjectProperty<LocalDate> fecha;
	private DoubleProperty importe;
	private StringProperty info_adicional;
//	atributos adicionales
	private StringProperty concepto;
	private StringProperty tipoMovimiento;
	
	public Movimiento() {
		idmovimiento = new SimpleIntegerProperty();
		idconcepto = new SimpleIntegerProperty();
		fecha = new SimpleObjectProperty<>();
		importe = new SimpleDoubleProperty();
		info_adicional = new SimpleStringProperty();
		concepto = new SimpleStringProperty();
		tipoMovimiento = new SimpleStringProperty();
	}

	public Movimiento(Integer idmovimiento, Integer idconcepto, LocalDate fecha, Double importe, String info_adicional, String concepto, String tipoMovimiento) {
		this.idmovimiento = new SimpleIntegerProperty(idmovimiento);
		this.idconcepto = new SimpleIntegerProperty(idconcepto);
		this.fecha = new SimpleObjectProperty<>(fecha);
		this.importe = new SimpleDoubleProperty(importe);
		this.info_adicional = new SimpleStringProperty(info_adicional);
		this.concepto = new SimpleStringProperty(concepto);
		this.tipoMovimiento = new SimpleStringProperty(tipoMovimiento);
	}

	public IntegerProperty idmovimientoProperty() {
		return this.idmovimiento;
	}

	public int getIdmovimiento() {
		return this.idmovimientoProperty().get();
	}

	public void setIdmovimiento(final int idmovimiento) {
		this.idmovimientoProperty().set(idmovimiento);
	}

	public IntegerProperty idconceptoProperty() {
		return this.idconcepto;
	}

	public int getIdconcepto() {
		return this.idconceptoProperty().get();
	}

	public void setIdconcepto(final int idconcepto) {
		this.idconceptoProperty().set(idconcepto);
	}

	public SimpleObjectProperty<LocalDate> fechaProperty() {
		return this.fecha;
	}
	
	public LocalDate getFecha() {
		return this.fechaProperty().get();
	}
	
	public void setFecha(final LocalDate fecha) {
		this.fechaProperty().set(fecha);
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
	
	public StringProperty info_adicionalProperty() {
		return this.info_adicional;
	}
	
	public String getInfo_adicional() {
		return this.info_adicionalProperty().get();
	}
	
	public void setInfo_adicional(final String info_adicional) {
		this.info_adicionalProperty().set(info_adicional);
	}
	
	public StringProperty conceptoProperty() {
		return this.concepto;
	}
	
	public String getConcepto() {
		return this.conceptoProperty().get();
	}
	
	public void setConcepto(final String concepto) {
		this.conceptoProperty().set(concepto);
	}
	
	public StringProperty tipoMovimientoProperty() {
		return this.tipoMovimiento;
	}
	
	public String getTipoMovimiento() {
		return this.tipoMovimientoProperty().get();
	}
	
	public void setTipoMovimiento(final String tipoMovimiento) {
		this.tipoMovimientoProperty().set(tipoMovimiento);
	}
	
}