package services;

import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.Especialidad;

public class EspecialidadDAO {

	// *************************************
	// SELECT (con LIKE) 
	// *************************************
	public static ObservableList<Especialidad> buscarEspecialidad(String cadena)
			throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT * FROM especialidades WHERE lower(nombre) LIKE lower('%" + cadena + "%')";
		// lower(nombre) LIKE lower('%nal Parana%')
		try {
			ResultSet rsEspecialidades = DBUtil.dbExecuteQuery(selectStmt);
			ObservableList<Especialidad> listaEspecialidades = getEspecialidades(rsEspecialidades);
			return listaEspecialidades;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Especialidades " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// SELECT (con dos columnas) 
	// *************************************
	public static ObservableList<Especialidad> buscarNombreEspecialidad()
			throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT e.idespecialidad, e.nombre FROM especialidades e";
		try {
			ObservableList<Especialidad> listaEspecialidades = getNombresEspecialidades(DBUtil.dbExecuteQuery(selectStmt));
			return listaEspecialidades;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Especialidades " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// SELECT * 
	// *************************************
	public static ObservableList<Especialidad> buscarEspecialidades() throws SQLException, ClassNotFoundException {
		String selectStmt = "select e.idespecialidad, e.nombre, e.margen_ganancia, d.nombre as departamento from especialidades e"
				+ " join departamentos d on d.iddepto = e.iddepto"; 
		try {
			//				ResultSet rsDepartamentos = DBUtil.dbExecuteQuery(selectStmt);
			//				ObservableList<Departamento> departamentoList = getDepartamentos(rsDepartamentos);
			ObservableList<Especialidad> listaEspecialidades = getEspecialidades(DBUtil.dbExecuteQuery(selectStmt));
			return listaEspecialidades;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Especialidades " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	private static ObservableList<Especialidad> getEspecialidades(ResultSet rs)	throws SQLException, ClassNotFoundException {
		ObservableList<Especialidad> listaEspecialidades = FXCollections.observableArrayList();
		while (rs.next()) {
			Especialidad especialidad = new Especialidad();
			especialidad.setIdespecialidad(rs.getInt("idespecialidad"));
			especialidad.setNombre(rs.getString("nombre"));
			especialidad.setMargen_ganancia(rs.getDouble("margen_ganancia"));
			especialidad.setDepartamento(rs.getString("departamento"));
			listaEspecialidades.add(especialidad);
		}
		return listaEspecialidades;
	}

	private static ObservableList<Especialidad> getNombresEspecialidades(ResultSet rs)	throws SQLException, ClassNotFoundException {
		ObservableList<Especialidad> listaEspecialidades = FXCollections.observableArrayList();
		while (rs.next()) {
			Especialidad especialidad = new Especialidad();
			especialidad.setIdespecialidad(rs.getInt("idespecialidad"));
			especialidad.setNombre(rs.getString("nombre"));
			listaEspecialidades.add(especialidad);
		}
		return listaEspecialidades;
	}

	// *************************************
	// INSERT
	// *************************************
	public static void insertarEspecialidad(String nombre, Double margen_ganancia, Integer iddepto) throws SQLException, ClassNotFoundException {
		String insertStmt = "INSERT INTO especialidades (nombre, margen_ganancia, iddepto) VALUES ('"+nombre+"', '"+margen_ganancia+"', '"+iddepto+"')";

		try {
			DBUtil.dbExecuteUpdate(insertStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Alta la Especialidad " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// UPDATE 
	// *************************************
	public static void modificarEspecialidad(Integer idespecialidad, String nombre, Double margen_ganancia, Integer iddepto) throws SQLException, ClassNotFoundException {
		String updateStmt = "UPDATE especialidades set nombre = '" + nombre + "', " + "margen_ganancia = '" + margen_ganancia +"', "+ "iddepto = '" + iddepto +"' WHERE idespecialidad = " + idespecialidad;
		//			UPDATE especialidades set nombre = 'Cardiología', margen_ganancia = '45.0', iddepto = '1'+ WHERE idespecialidad = 0

		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible modificar la Especialidad " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// DELETE
	// *************************************
	public static void borrarEspecialidad(Integer idespecialidad) throws SQLException, ClassNotFoundException {
		String deleteStmt = "DELETE FROM especialidades"
				+ " WHERE idespecialidad = " + idespecialidad;
		try {
			DBUtil.dbExecuteUpdate(deleteStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Baja la Especialidad " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

}