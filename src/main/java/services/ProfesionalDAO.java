package services;

import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.Profesional;

public class ProfesionalDAO {

	// *************************************
	// SELECT (con LIKE) 
	// *************************************
	public static Integer buscarProfesional(Integer matricula) throws SQLException, ClassNotFoundException {
		Integer valor = null;
		String selectStmt = "SELECT EXISTS(SELECT * FROM profesionales WHERE matricula = " + matricula + ") as matricula";

		ResultSet rsMatricula = DBUtil.dbExecuteQuery(selectStmt);

		if (rsMatricula.next()) {
			valor = rsMatricula.getInt("matricula");
		}
		return valor;
	}
	
	// *************************************
	// SELECT (count) 
	// *************************************
	public static int totalProfesionales() throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT count(*) FROM profesionales";
		try {
			Integer rsProfesionales = DBUtil.dbExecuteSQL(selectStmt);
			return rsProfesionales;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Profesionales " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	public static ObservableList<Profesional> getProfesionalesActivos() throws SQLException, ClassNotFoundException {
		String selectStmt = "select p.matricula, (p.apellido || ', ' || p.nombre) as profesional, p.cant_modulos "
				+ "from profesionales p "
				+ "where p.estado = 'Activo'";
		try {
			return getProfesionalesHabilitados(DBUtil.dbExecuteQuery(selectStmt));
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Profesionales Activos " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	private static ObservableList<Profesional> getProfesionalesHabilitados(ResultSet rs) throws SQLException, ClassNotFoundException {
		ObservableList<Profesional> listaProfesionalesActivos = FXCollections.observableArrayList();
		while (rs.next()) {
			Profesional profesional = new Profesional();
			profesional.setMatricula(rs.getInt("matricula"));
			profesional.setProfesional(rs.getString("profesional"));
			profesional.setCant_modulos(rs.getInt("cant_modulos"));
			listaProfesionalesActivos.add(profesional);
		}
		rs.close();
		return listaProfesionalesActivos;
	}
	
	// *************************************
	// SELECT * 
	// *************************************
	public static ObservableList<Profesional> buscarProfesionales() throws SQLException, ClassNotFoundException {
		String selectStmt = "select e.nombre as especialidad, d.nombre as departamento, p.idprofesional, p.idespecialidad, p.tipo_documento, p.nro_documento, p.matricula, "
				+ "p.condicion_iva, p.condicion_fac, p.cant_modulos, p.apellido, p.nombre, p.direccion, p.direccion, p.codigo_postal, p.telefono_uno, p.telefono_dos, "
				+ "p.idlocalidad, l.nombre as localidad, l.provincia, p.email, p.estado from profesionales p " 
				+ "join especialidades e on e.idespecialidad = p.idespecialidad " 
				+ "join departamentos d on d.iddepto = e.iddepto "
				+ "join localidades l on l.idlocalidad = p.idlocalidad";
		try {
//					ResultSet rsDepartamentos = DBUtil.dbExecuteQuery(selectStmt);
//					ObservableList<Departamento> departamentoList = getDepartamentos(rsDepartamentos);
			ObservableList<Profesional> listaProfesionales = getProfesionales(DBUtil.dbExecuteQuery(selectStmt));
			return listaProfesionales;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Profesionales " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	private static ObservableList<Profesional> getProfesionales(ResultSet rs)	throws SQLException, ClassNotFoundException {
		ObservableList<Profesional> listaProfesionales = FXCollections.observableArrayList();
		while (rs.next()) {
			Profesional profesional = new Profesional();
			profesional.setIdprofesional(rs.getInt("idprofesional"));
			profesional.setIdespecialidad(rs.getInt("idespecialidad"));
			profesional.setEspecializacion(rs.getString("especialidad"));
			profesional.setDepartamento(rs.getString("departamento"));
			profesional.setTipo_documento(rs.getInt("tipo_documento"));
			profesional.setNro_documento(rs.getLong("nro_documento"));
			profesional.setMatricula(rs.getInt("matricula"));
			profesional.setCondicion_iva(rs.getInt("condicion_iva"));
			profesional.setCondicion_fac(rs.getString("condicion_fac"));
			profesional.setCant_modulos(rs.getInt("cant_modulos"));
			profesional.setApellido(rs.getString("apellido"));
			profesional.setNombre(rs.getString("nombre"));
			profesional.setDireccion(rs.getString("direccion"));
			profesional.setCodigo_postal(rs.getString("codigo_postal"));
			profesional.setTelefono_uno(rs.getString("telefono_uno"));
			profesional.setTelefono_dos(rs.getString("telefono_dos"));
			profesional.setIdlocalidad(rs.getInt("idlocalidad"));
			profesional.setLocalidad(rs.getString("localidad"));
			profesional.setEmail(rs.getString("email"));
			profesional.setEstado(rs.getString("estado"));
			listaProfesionales.add(profesional);
		}
		rs.close();
		return listaProfesionales;
	}

	// *************************************
	// INSERT
	// *************************************
	public static void insertarProfesional(Integer idespecialidad, Integer tipoDocumento, Long nroDocumento, Integer matricula, Integer condicionIva, String condicionFac,
			Integer cantModulos, String apellido, String nombre, String direccion, String codigoPostal, String telefonoUno, String telefonoDos, Integer idLocalidad,
			String email, String estado) throws SQLException, ClassNotFoundException {
		String insertStmt = "INSERT INTO profesionales (idespecialidad, tipo_documento, nro_documento, matricula, condicion_iva, condicion_fac, cant_modulos, apellido, nombre, direccion,"
				+ "codigo_postal, telefono_uno, telefono_dos, idlocalidad, email, estado) VALUES ("
				+ idespecialidad + "," + tipoDocumento + "," + nroDocumento + "," + matricula + "," + condicionIva + "," + "'"+condicionFac+"'," + cantModulos + "," +"'"+apellido+"'," + "'"+nombre+"'," 
				+"'"+direccion+"'," + "'"+codigoPostal+"'," + "'"+telefonoUno+"'," + "'"+telefonoDos+"'," + idLocalidad + "," + "'"+email+"'," + "'"+estado+"' )";
		try {
			DBUtil.dbExecuteUpdate(insertStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Alta el Profesional " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// UPDATE 
	// *************************************
	public static void modificarProfesional(Integer idprofesional, Integer idespecialidad, Integer tipoDocumento, Long nroDocumento, Integer matricula, Integer condicionIva, 
			String condicionFac, Integer cantModulos, String apellido, String nombre, String direccion, String codigoPostal, String telefonoUno, String telefonoDos, 
			Integer idLocalidad, String email, String estado) throws SQLException, ClassNotFoundException {
		String updateStmt = "UPDATE profesionales set idespecialidad = " + idespecialidad + ", " + "tipo_documento = " + tipoDocumento + ", " + "nro_documento = " + 
			nroDocumento + ", " + "matricula = " + matricula + ", " + "condicion_iva = " + condicionIva + ", " + "condicion_fac = '" + condicionFac + "', " +
			"cant_modulos = " + cantModulos + ", " + "apellido = '" + apellido + "', " + "nombre = '" + nombre + "', " + "direccion = '" + direccion + "', " + 
			"codigo_postal = '" + codigoPostal + "', " + "telefono_uno = '" + telefonoUno + "', " + "telefono_dos = '" + telefonoDos + "', " + 
			"idlocalidad = " + idLocalidad + ", " + "email = '" + email + "', " + "estado = '" + estado +	"' WHERE idprofesional = " + idprofesional;
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible modificar el Profesional " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// DELETE
	// *************************************
	public static void borrarProfesional(Integer idprofesional) throws SQLException, ClassNotFoundException {
		String deleteStmt = "DELETE FROM profesionales"
				+ " WHERE idprofesional = " + idprofesional;
		try {
			DBUtil.dbExecuteUpdate(deleteStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Baja la Profesional " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
}