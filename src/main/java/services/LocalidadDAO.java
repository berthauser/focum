package services;

import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.Localidad;

public class LocalidadDAO {
	// *************************************
	// SELECT (con LIKE) 
	// *************************************
	public static ObservableList<Localidad> buscarLocalidad(String cadena)
			throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT * FROM localidades WHERE lower(nombre) LIKE lower('%" + cadena + "%')";
		// lower(nombre) LIKE lower('%nal Parana%')
		try {
			ResultSet rsLocalidades = DBUtil.dbExecuteQuery(selectStmt);
			ObservableList<Localidad> listaLocalidades = getLocalidades(rsLocalidades);
			return listaLocalidades;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Localidades " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// SELECT * 
	// *************************************
	public static ObservableList<Localidad> buscarLocalidades() throws SQLException, ClassNotFoundException {
		String selectStmt = "select * from localidades ";
		try {
			//					ResultSet rsDepartamentos = DBUtil.dbExecuteQuery(selectStmt);
			//					ObservableList<Departamento> departamentoList = getDepartamentos(rsDepartamentos);
			ObservableList<Localidad> listaLocalidades = getLocalidades(DBUtil.dbExecuteQuery(selectStmt));
			return listaLocalidades;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Localidades " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	private static ObservableList<Localidad> getLocalidades(ResultSet rs) throws SQLException, ClassNotFoundException {
		ObservableList<Localidad> listaLocalidades = FXCollections.observableArrayList();
		while (rs.next()) {
			Localidad localidad = new Localidad();
			localidad.setIdlocalidad(rs.getInt("idlocalidad"));
			localidad.setNombre(rs.getString("nombre"));
			localidad.setCodigo_postal(rs.getInt("codigo_postal"));
			localidad.setProvincia(rs.getString("provincia"));
			listaLocalidades.add(localidad);
		}
		return listaLocalidades;
	}

	// *************************************
	// INSERT
	// *************************************
	public static void insertarLocalidad(String nombre, Integer codigo_postal, String provincia) throws SQLException, ClassNotFoundException {
		String insertStmt = "INSERT INTO localidades (nombre, codigo_postal, provincia) VALUES ('"+nombre+"', '"+codigo_postal+"', '"+provincia+"')";
		try {
			DBUtil.dbExecuteUpdate(insertStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Alta la Localidad " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// UPDATE 
	// *************************************
	public static void modificarLocalidad(Integer idlocalidad, String nombre, Integer codigo_postal, String provincia) throws SQLException, ClassNotFoundException {
		String updateStmt = "UPDATE localidades set nombre = '" + nombre + "', " + "codigo_postal = '" + codigo_postal+"', "+ "provincia = '" + provincia +"' WHERE idlocalidad = " + idlocalidad;
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible modificar la Localidad " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// DELETE
	// *************************************
	public static void borrarLocalidad(Integer idlocalidad) throws SQLException, ClassNotFoundException {
		String deleteStmt = "DELETE FROM localidades"
				+ " WHERE idlocalidad = " + idlocalidad;
		try {
			DBUtil.dbExecuteUpdate(deleteStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Baja la Localidad " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

}