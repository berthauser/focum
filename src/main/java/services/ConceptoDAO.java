package services;

import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.Concepto;

public class ConceptoDAO {
	
	// *************************************
	// SELECT (con LIKE) 
	// *************************************
	public static ObservableList<Concepto> buscarConcepto(String cadena)
			throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT * FROM Conceptos WHERE lower(nombre) LIKE lower('%" + cadena + "%')";
		// lower(nombre) LIKE lower('%nal Parana%')
		try {
			ResultSet rsConceptos = DBUtil.dbExecuteQuery(selectStmt);
			ObservableList<Concepto> deptoList = getConceptos(rsConceptos);
			return deptoList;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Conceptos" + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// SELECT * 
	// *************************************
	public static ObservableList<Concepto> buscarConceptos() throws SQLException, ClassNotFoundException {
		String selectStmt = "SELECT * FROM Conceptos";
		try {
			//				ResultSet rsConceptos = DBUtil.dbExecuteQuery(selectStmt);
			//				ObservableList<Concepto> ConceptoList = getConceptos(rsConceptos);
			ObservableList<Concepto> ConceptoList = getConceptos(DBUtil.dbExecuteQuery(selectStmt));
			return ConceptoList;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Conceptos " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	private static ObservableList<Concepto> getConceptos(ResultSet rs)	throws SQLException, ClassNotFoundException {
		ObservableList<Concepto> ConceptoList = FXCollections.observableArrayList();
		while (rs.next()) {
			Concepto Concepto = new Concepto();
			Concepto.setIdconcepto(rs.getInt("idconcepto"));
			Concepto.setDescripcion(rs.getString("descripcion"));
			Concepto.setTipomovimiento(rs.getString("tipo_movimiento"));
			ConceptoList.add(Concepto);
		}
		return ConceptoList;
	}

	// *************************************
	// INSERT
	// *************************************
	public static void insertarConcepto(String descripcion, String tipo_movimiento) throws SQLException, ClassNotFoundException {
		String updateStmt = "INSERT INTO conceptos (descripcion, tipo_movimiento) VALUES ('" + descripcion +"', '" + tipo_movimiento + "')";
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Alta el Concepto" + e);
			e.printStackTrace();
			alert2.showAndWait();
			//				throw e;
		}
	}

	// *************************************
	// UPDATE 
	// *************************************
	public static void modificarConcepto(Integer idConcepto, String descripcion, String tipo_movimiento) throws SQLException, ClassNotFoundException {
		String updateStmt = "UPDATE conceptos set descripcion = '" + descripcion + "'," + "tipo_movimiento = '" + tipo_movimiento + "' WHERE idconcepto = " + idConcepto;
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible modificar el Concepto " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// DELETE
	// *************************************
	public static void borrarConcepto(Integer idConcepto) throws SQLException, ClassNotFoundException {
		String updateStmt = "DELETE FROM Conceptos"
				+ " WHERE idconcepto = " + idConcepto;
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Baja el Concepto " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

}