package services;

import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.Configuracion;

public class ConfiguracionDAO {

	// *************************************
	// SELECT (con LIKE) 
	// *************************************
	public static ObservableList<Configuracion> buscarConfiguracion(String cadena)
			throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT * FROM configuracion WHERE unidad_medida LIKE ('%" + cadena + "%')";
		// lower(nombre) LIKE lower('%nal Parana%')
		try {
			ResultSet rsConfiguraciones = DBUtil.dbExecuteQuery(selectStmt);
			ObservableList<Configuracion> listaConfiguraciones = getConfiguraciones(rsConfiguraciones);
			return listaConfiguraciones;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Configuraciones " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// SELECT * 
	// *************************************
	public static ObservableList<Configuracion> buscarConfiguraciones() throws SQLException, ClassNotFoundException {
		String selectStmt = "select * from configuracion"; 
		try {
			//					ResultSet rsDepartamentos = DBUtil.dbExecuteQuery(selectStmt);
			//					ObservableList<Departamento> departamentoList = getDepartamentos(rsDepartamentos);
			ObservableList<Configuracion> listaConfiguraciones = getConfiguraciones(DBUtil.dbExecuteQuery(selectStmt));
			return listaConfiguraciones;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Configuraciones " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	private static ObservableList<Configuracion> getConfiguraciones(ResultSet rs) throws SQLException, ClassNotFoundException {
		ObservableList<Configuracion> listaConfiguraciones = FXCollections.observableArrayList();
		while (rs.next()) {
			Configuracion configuracion = new Configuracion();
			configuracion.setIdconfiguracion(rs.getInt("idconfiguracion"));
			configuracion.setUnidad_medida(rs.getDouble("unidad_medida"));
			configuracion.setCant_consultorios(rs.getInt("cant_consultorios"));
			configuracion.setHoras_por_modulo(rs.getInt("horas_por_modulo"));
			listaConfiguraciones.add(configuracion);
		}
		return listaConfiguraciones;
	}

	// *************************************
	// INSERT
	// *************************************
	public static void insertarConfiguracion(Double unidad_medida, Integer cant_consultorios, Integer horas_por_modulo) throws SQLException, ClassNotFoundException {
		String insertStmt = "INSERT INTO configuracion (unidad_medida, cant_consultorios, horas_por_modulo) VALUES ('"+unidad_medida+"', '"+cant_consultorios+"', '"+horas_por_modulo+"')";
		try {
			DBUtil.dbExecuteUpdate(insertStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Alta la Configuracion " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// UPDATE 
	// *************************************
	public static void modificarConfiguracion(Integer idconfiguracion, Double unidad_medida, Integer cant_consultorios, Integer horas_por_modulo) throws SQLException, ClassNotFoundException {
		String updateStmt = "UPDATE configuracion set unidad_medida = '" + unidad_medida + "', " + "cant_consultorios = '" + cant_consultorios +"', "+ "horas_por_modulo = '" + horas_por_modulo +"' WHERE idconfiguracion = " + idconfiguracion;
		//				UPDATE configuraciones set nombre = 'Cardiología', margen_ganancia = '45.0', iddepto = '1'+ WHERE idconfiguracion = 0
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible modificar la Configuracion " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// DELETE
	// *************************************
	public static void borrarConfiguracion(Integer idconfiguracion) throws SQLException, ClassNotFoundException {
		String deleteStmt = "DELETE FROM configuracion"
				+ " WHERE idconfiguracion = " + idconfiguracion;
		try {
			DBUtil.dbExecuteUpdate(deleteStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Baja la Configuracion " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

}