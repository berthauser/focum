package model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Profesional {
	private IntegerProperty idprofesional;
	private IntegerProperty idespecialidad;
	private IntegerProperty tipo_documento;
	private LongProperty nro_documento;
	private IntegerProperty matricula;
	private IntegerProperty condicion_iva;
	private StringProperty condicion_fac;
	private IntegerProperty cant_modulos;
	private StringProperty apellido;
	private StringProperty nombre;
	private StringProperty direccion;
	private StringProperty codigo_postal;
	private StringProperty telefono_uno;
	private StringProperty telefono_dos;
	private IntegerProperty idlocalidad;
	private StringProperty email;
	private StringProperty estado;
	// atributos auxiliares	
	private StringProperty especializacion;
	private StringProperty departamento;
	private StringProperty localidad;
	private StringProperty profesional;

	public Profesional() {
		idprofesional = new SimpleIntegerProperty();
		idespecialidad = new SimpleIntegerProperty();
		tipo_documento = new SimpleIntegerProperty();
		nro_documento = new SimpleLongProperty();
		matricula = new SimpleIntegerProperty();
		condicion_iva = new SimpleIntegerProperty();
		condicion_fac = new SimpleStringProperty();
		cant_modulos = new SimpleIntegerProperty();
		apellido = new SimpleStringProperty();
		nombre = new SimpleStringProperty();
		direccion = new SimpleStringProperty();
		codigo_postal = new SimpleStringProperty();
		telefono_uno = new SimpleStringProperty();
		telefono_dos = new SimpleStringProperty();
		idlocalidad = new SimpleIntegerProperty();
		email = new SimpleStringProperty();
		estado = new SimpleStringProperty();
		especializacion = new SimpleStringProperty();
		departamento = new SimpleStringProperty();
		localidad = new SimpleStringProperty();
		profesional = new SimpleStringProperty();
	}
	
	public Profesional(Integer idprofesional, Integer idespecialidad, Integer tipo_documento, Long nro_documento, Integer matricula, Integer condicion_iva, String condicion_fac, 
			Integer cant_modulos, String apellido, String nombre, String direccion, String codigo_postal, String telefono_uno, String telefono_dos, 
			Integer idlocalidad, String email, String estado, String especializacion, String departamento, String localidad, String profesional) {
		this.idprofesional = new SimpleIntegerProperty(idprofesional);
		this.idespecialidad = new SimpleIntegerProperty(idespecialidad);
		this.tipo_documento = new SimpleIntegerProperty(tipo_documento);
		this.nro_documento = new SimpleLongProperty(nro_documento);
		this.matricula = new SimpleIntegerProperty(matricula);
		this.condicion_iva = new SimpleIntegerProperty(condicion_iva);
		this.condicion_fac = new SimpleStringProperty(condicion_fac);
		this.cant_modulos = new SimpleIntegerProperty(cant_modulos);
		this.apellido = new SimpleStringProperty(apellido);
		this.nombre = new SimpleStringProperty(nombre);
		this.direccion = new SimpleStringProperty(direccion);
		this.codigo_postal = new SimpleStringProperty(codigo_postal);
		this.telefono_uno = new SimpleStringProperty(telefono_uno);
		this.telefono_dos = new SimpleStringProperty(telefono_dos);
		this.idlocalidad = new SimpleIntegerProperty(idlocalidad);
		this.email = new SimpleStringProperty(email);
		this.estado = new SimpleStringProperty(estado);
		this.especializacion = new SimpleStringProperty(especializacion);
		this.departamento = new SimpleStringProperty(departamento);
		this.localidad = new SimpleStringProperty(localidad);
		this.profesional = new SimpleStringProperty(profesional);
	}

	public IntegerProperty idprofesionalProperty() {
		return this.idprofesional;
	}
	
	public int getIdprofesional() {
		return this.idprofesionalProperty().get();
	}

	public void setIdprofesional(final int idprofesional) {
		this.idprofesionalProperty().set(idprofesional);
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
	
	public IntegerProperty tipo_documentoProperty() {
		return this.tipo_documento;
	}

	public int getTipo_documento() {
		return this.tipo_documentoProperty().get();
	}
	
	public void setTipo_documento(final int tipo_documento) {
		this.tipo_documentoProperty().set(tipo_documento);
	}
	
	public LongProperty nro_documentoProperty() {
		return this.nro_documento;
	}
	
	public long getNro_documento() {
		return this.nro_documentoProperty().get();
	}
	
	public void setNro_documento(final long nro_documento) {
		this.nro_documentoProperty().set(nro_documento);
	}
	
	public IntegerProperty matriculaProperty() {
		return this.matricula;
	}

	public int getMatricula() {
		return this.matriculaProperty().get();
	}
	
	public void setMatricula(final int matricula) {
		this.matriculaProperty().set(matricula);
	}
	
	public IntegerProperty condicion_ivaProperty() {
		return this.condicion_iva;
	}
	
	public int getCondicion_iva() {
		return this.condicion_ivaProperty().get();
	}
	
	public void setCondicion_iva(final int condicion_iva) {
		this.condicion_ivaProperty().set(condicion_iva);
	}
	
	public StringProperty condicion_facProperty() {
		return this.condicion_fac;
	}
	
	public String getCondicion_fac() {
		return this.condicion_facProperty().get();
	}
	
	public void setCondicion_fac(final String condicion_fac) {
		this.condicion_facProperty().set(condicion_fac);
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
	
	public StringProperty apellidoProperty() {
		return this.apellido;
	}
	
	public String getApellido() {
		return this.apellidoProperty().get();
	}
	
	public void setApellido(final String apellido) {
		this.apellidoProperty().set(apellido);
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
	
	public StringProperty direccionProperty() {
		return this.direccion;
	}
	
	public String getDireccion() {
		return this.direccionProperty().get();
	}
	
	public void setDireccion(final String direccion) {
		this.direccionProperty().set(direccion);
	}
	
	public StringProperty codigo_postalProperty() {
		return this.codigo_postal;
	}
	
	public String getCodigo_postal() {
		return this.codigo_postalProperty().get();
	}
	
	public void setCodigo_postal(final String codigo_postal) {
		this.codigo_postalProperty().set(codigo_postal);
	}
	
	public StringProperty telefono_unoProperty() {
		return this.telefono_uno;
	}
	
	public String getTelefono_uno() {
		return this.telefono_unoProperty().get();
	}
	
	public void setTelefono_uno(final String telefono_uno) {
		this.telefono_unoProperty().set(telefono_uno);
	}
	
	public StringProperty telefono_dosProperty() {
		return this.telefono_dos;
	}
	
	public String getTelefono_dos() {
		return this.telefono_dosProperty().get();
	}
	
	public void setTelefono_dos(final String telefono_dos) {
		this.telefono_dosProperty().set(telefono_dos);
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
	
	public StringProperty emailProperty() {
		return this.email;
	}
	
	public String getEmail() {
		return this.emailProperty().get();
	}
	
	public void setEmail(final String email) {
		this.emailProperty().set(email);
	}
	
	public StringProperty estadoProperty() {
		return this.estado;
	}
	
	public String getEstado() {
		return this.estadoProperty().get();
	}
	
	public void setEstado(final String estado) {
		this.estadoProperty().set(estado);
	}

	public StringProperty especializacionProperty() {
		return this.especializacion;
	}
	
	public String getEspecializacion() {
		return this.especializacionProperty().get();
	}
	
	public void setEspecializacion(final String especializacion) {
		this.especializacionProperty().set(especializacion);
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

	public StringProperty localidadProperty() {
		return this.localidad;
	}
	
	public String getLocalidad() {
		return this.localidadProperty().get();
	}

	public void setLocalidad(final String localidad) {
		this.localidadProperty().set(localidad);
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
}