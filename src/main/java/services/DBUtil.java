package services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/*
 * Creado por bertH�user - 17/10/2017
 * 
 */

public class DBUtil {
	public static Connection conn = null;
	private static final String connStr = "jdbc:sqlite::resource:resources/data/focum.db";
	
	public static void dbConnect() throws SQLException, ClassNotFoundException {
		try {
			conn = DriverManager.getConnection(connStr);

			Alert alert = new Alert(AlertType.INFORMATION);
			alert.setTitle("Información");
			alert.setHeaderText(null);
			alert.setContentText("¡Conexión exitosa a la BD!");
			alert.showAndWait();
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de Conexión");
			alert2.setHeaderText("¡No hay conexión a la BD!");
			alert2.setContentText("Fallo en la Conexión - " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	public static void dbDisconnect() throws SQLException {
		try {
			if (conn != null && !conn.isClosed()) {
				conn.close();
			}		
		} catch (Exception e) {
			throw e;
		}
	}

	public static ResultSet dbExecuteQuery(String queryStmt) throws SQLException, ClassNotFoundException {
		Statement stmt = null;
		ResultSet resultSet = null;
		try {
			stmt = conn.createStatement();
			resultSet = stmt.executeQuery(queryStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Problema en la ejecución del Query " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
		return resultSet;
	}
	
	public static int dbExecuteSQL(String queryStmt) throws SQLException, ClassNotFoundException {
		Statement stmt = conn.createStatement();
		ResultSet valorRetorno = stmt.executeQuery(queryStmt);
		int count = 0;

		try {
			if(valorRetorno.next()) {
				count = valorRetorno.getInt(1);
			}
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Problema en la ejecución del Query " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
		return count;
	}
	
	public static Double executeSQL(String queryStmt) throws SQLException, ClassNotFoundException {
		Statement stmt = conn.createStatement();
		ResultSet valorRetorno = stmt.executeQuery(queryStmt);
		Double count = 0.0;
		
		try {
			if(valorRetorno.next()) {
				count = valorRetorno.getDouble(1);
			}
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Problema en la ejecución del Query " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
		return count;
	}

	public static void dbExecuteUpdate(String sqlStmt) throws SQLException, ClassNotFoundException {
		Statement stmt = null;
		try {
			stmt = conn.createStatement();
			stmt.executeUpdate(sqlStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Problema con operación de Update/Insert/Delete " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
}