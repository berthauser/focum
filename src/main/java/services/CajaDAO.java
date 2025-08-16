package services;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.Caja;

public class CajaDAO {
	// *****************************************
	// VALIDO QUE NO HAYA CAJA ABIERTA 
	// *****************************************
	public static Boolean checkMovimientosAbiertos() throws SQLException, ClassNotFoundException {
		String selectStmt = "select apertura from caja where cierre is null";
		
		ResultSet resultSet = DBUtil.dbExecuteQuery(selectStmt);
		
		if (resultSet.next() ) {
		    return true; // hay caja abierta
		} else {
			return false;
		}
	}
	
	public static List<String> getMovimientoAbierto() throws SQLException, ClassNotFoundException {
		String selectStmt = "select idcaja, strftime('%Y', apertura) as anio, strftime('%m', apertura) as mes, strftime('%d', apertura) as dia, strftime('%Y-%m-%d', apertura) as fechaApertura from caja "
				+ "where cierre is null";

		ResultSet rs = DBUtil.dbExecuteQuery(selectStmt);

		if (rs.next() ) {
			List<String> listaCaja = List.of(rs.getString("idcaja"), rs.getString("anio"), rs.getString("mes"), rs.getString("dia"), rs.getString("fechaApertura"));
			return listaCaja;
		} else {
			return null;
		}
	}
	
	// *****************************************
	// VALIDO QUE LA FECHA ESTÉ DENTRO DEL MES 
	// *****************************************
	public static Boolean checkFecha(String fechaMovimiento) throws SQLException, ClassNotFoundException {
		String selectStmt = "select apertura from caja "
				+ "where '" + fechaMovimiento + "' between date(apertura,'start of month') and date(apertura,'start of month', '+1 month', '-1 day')"
				+ "and cierre is null";

		ResultSet resultSet = DBUtil.dbExecuteQuery(selectStmt);

		if (resultSet.next() ) {
			return true; // la fecha ingresada está bien
		} else {
			return false;
		}
	}
	
	// *****************************************
	// VALIDO QUE LA FECHA (MES) DEL MOVIMIENTO 
	// NO SE HAYA INGRESADO CON ANTERIORIDAD 
	// *****************************************
	public static ObservableList<Caja> checkExistenciaFechaAnterior(String fecha) throws SQLException, ClassNotFoundException {
		String selectStmt = "select apertura from caja where strftime('%m', apertura) = strftime('%m', '" + fecha + "')";
		try {
//			ObservableList<Caja> listaCaja = validarFechaAnterior(DBUtil.dbExecuteQuery(selectStmt));
			return validarFechaAnterior(DBUtil.dbExecuteQuery(selectStmt));
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Revise la conexión a la BD" + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	private static ObservableList<Caja> validarFechaAnterior(ResultSet rs) throws SQLException, ClassNotFoundException {
		ObservableList<Caja> listaFechaAnterior = FXCollections.observableArrayList();
		while (rs.next()) {
			Caja caja = new Caja();
			try {
//				caja.setApertura(new SimpleDateFormat("yyyy-MM-dd").parse(rs.getString("apertura")));
				caja.setApertura((LocalDate) rs.getObject("apertura"));
			} catch (SQLException e) {
				e.printStackTrace();
			}
			listaFechaAnterior.add(caja);
		}
		return listaFechaAnterior;
	}
	
	// *************************************
	// INSERT
	// *************************************
	public static void insertarFechaApertura(String fecha) throws SQLException, ClassNotFoundException {
		String insertStmt = "insert into caja (apertura) VALUES ('" + fecha + "')";
		try {
			DBUtil.dbExecuteUpdate(insertStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Alta la Caja " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}	

	// *************************************
	// UPDATE 
	// *************************************
	public static void cerrarCaja(Integer idcaja, String fecha) throws SQLException, ClassNotFoundException {
		String updateStmt = "update caja set cierre = '" + fecha + "'" + " WHERE idcaja = " + idcaja;
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible modificar la Caja " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	
	
	

}
