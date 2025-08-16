package services;

import java.sql.ResultSet;
import java.sql.SQLException;

import model.Departamento;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class DepartamentoDAO {
	// *************************************
	// SELECT (con LIKE) 
	// *************************************
	public static ObservableList<Departamento> buscarDepartamento(String cadena)
			throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT * FROM departamentos WHERE lower(nombre) LIKE lower('%" + cadena + "%')";
		// lower(nombre) LIKE lower('%nal Parana%')
		try {
			ResultSet rsDepartamentos = DBUtil.dbExecuteQuery(selectStmt);
			ObservableList<Departamento> deptoList = getDepartamentos(rsDepartamentos);
			return deptoList;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Departamentos" + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// SELECT * 
	// *************************************
	public static ObservableList<Departamento> buscarDepartamentos() throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT * FROM departamentos";
		try {
//			ResultSet rsDepartamentos = DBUtil.dbExecuteQuery(selectStmt);
//			ObservableList<Departamento> departamentoList = getDepartamentos(rsDepartamentos);
			ObservableList<Departamento> departamentoList = getDepartamentos(DBUtil.dbExecuteQuery(selectStmt));
			return departamentoList;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Departamentos " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	private static ObservableList<Departamento> getDepartamentos(ResultSet rs)	throws SQLException, ClassNotFoundException {
		ObservableList<Departamento> departamentoList = FXCollections.observableArrayList();
		while (rs.next()) {
			Departamento departamento = new Departamento();
			departamento.setIddepto(rs.getInt("iddepto"));
			departamento.setNombre(rs.getString("nombre"));
			departamentoList.add(departamento);
		}
		return departamentoList;
	}

	// *************************************
	// INSERT
	// *************************************
	public static void insertarDepartamento(String nombre) throws SQLException, ClassNotFoundException {
		String updateStmt = "INSERT INTO departamentos (nombre) VALUES ('" + nombre + "')";

		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Alta el Departamento" + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// UPDATE 
	// *************************************
	public static void modificarDepartamento(Integer idDepto, String nombre)	throws SQLException, ClassNotFoundException {
		String updateStmt = "UPDATE departamentos set nombre = '" + nombre + "' WHERE iddepto = " + idDepto;
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible modificar el Departamento " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// DELETE
	// *************************************
	public static void borrarDepartamento(Integer idDepto) throws SQLException, ClassNotFoundException {
		String updateStmt = "DELETE FROM departamentos"
				+ " WHERE iddepto = " + idDepto;
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Baja el Departamento " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
}