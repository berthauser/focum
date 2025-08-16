package services;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.Factura;
import model.Mensual;
import model.Movimiento;

public class MovimientoDAO {
	// *************************************
	// SELECT * 
	// *************************************
	public static ObservableList<Movimiento> buscarMovimientos() throws SQLException, ClassNotFoundException {
		String selectStmt = "select m.idmovimiento, strftime('%Y-%m-%d', m.fecha) as fecha_ingreso, c.descripcion, c.tipo_movimiento, m.importe, m.info_adicional from movimientos m"
				+ " join conceptos c on c.idconcepto = m.idconcepto"; 
		try {
			return getMovimientos(DBUtil.dbExecuteQuery(selectStmt));
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Movimientos " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	private static ObservableList<Movimiento> getMovimientos(ResultSet rs)	throws SQLException, ClassNotFoundException {
		ObservableList<Movimiento> listaMovimientos = FXCollections.observableArrayList();
		while (rs.next()) {
			Movimiento movimiento = new Movimiento();
//			DoubleAccumulator total = new DoubleAccumulator(Double::sum, 0L); 
//			total.accumulate(rs.getDouble("importe"));
			movimiento.setIdmovimiento(rs.getInt("idmovimiento"));
			movimiento.setFecha(LocalDate.parse(rs.getString("fecha_ingreso")));
			movimiento.setConcepto(rs.getString("descripcion"));
			movimiento.setTipoMovimiento(rs.getString("tipo_movimiento"));
			movimiento.setImporte(rs.getDouble("importe"));
			movimiento.setInfo_adicional(rs.getString("info_adicional"));
//			movimiento.setTotal(total.get());
			listaMovimientos.add(movimiento);
		}
		return listaMovimientos;
	}
	
	// *************************************
	// INSERT
	// *************************************
	public static void insertarMovimiento(Integer idconcepto, String fecha, Double importe, String infoAdicional) throws SQLException, ClassNotFoundException {
		String insertStmt = "INSERT INTO movimientos (idconcepto, fecha, importe, info_adicional) VALUES (" + idconcepto + ", '" + fecha + "', " + importe + ", '" + infoAdicional + "')";
		try {
			DBUtil.dbExecuteUpdate(insertStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Alta el Movimiento " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// UPDATE 
	// *************************************
	public static void modificarMovimiento(Integer idmovimiento, Integer idconcepto, String fecha, Double importe, String infoAdicional) throws SQLException, ClassNotFoundException {
		String updateStmt = "UPDATE movimientos set idconcepto = " + idconcepto + ", " + "fecha = '" + fecha + "', "+ "importe = " + importe + ", " + "info_adicional = '" + infoAdicional + "'" + " WHERE idmovimiento = " + idmovimiento;
		try {
			DBUtil.dbExecuteUpdate(updateStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible modificar el Movimiento " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	// *************************************
	// DELETE
	// *************************************
	public static void borrarMovimiento(Integer idmovimiento) throws SQLException, ClassNotFoundException {
		String deleteStmt = "DELETE FROM movimientos"
				+ " WHERE idmovimiento = " + idmovimiento;
		try {
			DBUtil.dbExecuteUpdate(deleteStmt);
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible dar de Baja el Movimiento " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	public static Double totalGastos() throws SQLException, ClassNotFoundException {
		String selectStmt = "select sum(m.importe) from movimientos m "
				+ "where (select c.apertura from caja c where c.cierre is NULL) "
				+ "between date(m.fecha,'start of month') and date(m.fecha,'start of month', '+1 month', '-1 day')";
		try {
			Double totalGastos = DBUtil.executeSQL(selectStmt);
			return totalGastos;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Gastos" + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	public static Double totalModulosMes() throws SQLException, ClassNotFoundException {
		String selectStmt = "select sum(p.cant_modulos) from profesionales p";
		try {
			Double totalModulosMes = DBUtil.executeSQL(selectStmt);
			return totalModulosMes;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Módulos en el Mes " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	public static Double totalGastosModulo() throws SQLException, ClassNotFoundException {
		String selectStmt = "select ((select sum(m.importe) from movimientos m "
				+ "where (select c.apertura from caja c where c.cierre is null) "
				+ "between date(m.fecha,'start of month') and date(m.fecha,'start of month', '+1 month', '-1 day')) / sum(p.cant_modulos)) as expensas "
				+ "from profesionales p ";
		try {
			Double totalGastosModulo = DBUtil.executeSQL(selectStmt);
			return totalGastosModulo;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Gastos " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	public static Double getGaleno() throws SQLException, ClassNotFoundException {
		String selectStmt = "select c.unidad_medida from configuracion c";
		try {
			Double valorGaleno = DBUtil.executeSQL(selectStmt);
			return valorGaleno;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar el valor del Galeno " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	public static Double getTotalAlquileres() throws SQLException, ClassNotFoundException {
		String selectStmt = "select SUM((((1800 * e.margen_ganancia)/100 + 1800) * p.cant_modulos)) as alquiler "
				+ "from profesionales p "
				+ "join especialidades e on e.idespecialidad = p.idespecialidad";
		try {
			Double valorGaleno = DBUtil.executeSQL(selectStmt);
			return valorGaleno;
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar el total de Alquileres" + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}

	public static ObservableList<Mensual> movimientosMensuales(Double gastosPorModulo, Double galeno) throws SQLException, ClassNotFoundException {
		String selectStmt = "select p.cant_modulos, (p.apellido || ',' || p.nombre) as profesional, printf('%.2f', (" + gastosPorModulo + " * " + "p.cant_modulos)) as totalExpensas, "
				+ "(((" + galeno + "* e.margen_ganancia)/100 +" + galeno + ") * p.cant_modulos) as alquiler, "
				+ "printf('%.2f', ("+ gastosPorModulo + " * p.cant_modulos) + (((" + galeno + " * e.margen_ganancia)/100 + " + galeno + ") * p.cant_modulos)) as totalGeneral "
				+ "from profesionales p "
				+ "join especialidades e on e.idespecialidad = p.idespecialidad";
		try {
			return getMovimientosMensuales(DBUtil.dbExecuteQuery(selectStmt));
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar los Movimientos " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	private static ObservableList<Mensual> getMovimientosMensuales(ResultSet rs)	throws SQLException, ClassNotFoundException {
		ObservableList<Mensual> listaMovimientosMensuales = FXCollections.observableArrayList();
		while (rs.next()) {
			Mensual mensual = new Mensual();
			mensual.setCant_modulos(rs.getInt("cant_modulos"));
			mensual.setProfesional(rs.getString("profesional"));
			mensual.setExpensas(rs.getDouble("totalExpensas"));
			mensual.setAlquiler(rs.getDouble("alquiler"));
			mensual.setTotal(rs.getDouble("totalGeneral"));
			listaMovimientosMensuales.add(mensual);
		}
		rs.close();
		return listaMovimientosMensuales;
	}
	
	public static ObservableList<Factura> getMovimientosMensuales(Double totalModulos, Double totalGastosModulos, Double galeno, String fechaApertura, Integer matricula) throws SQLException, ClassNotFoundException {
		String selectStmt = "select strftime('%d-%m-%Y', m.fecha) as fecha_movimiento, c.descripcion, m.importe, printf('%.2f', m.importe / " + totalModulos + ") as proporcional, "
				+ "printf('%.2f', ((m.importe / " + totalModulos + ") * p.cant_modulos)) as total, "
				+ "printf('%.2f', (" + totalGastosModulos + " * p.cant_modulos)) as total_expensas, (((" + galeno + " * e.margen_ganancia)/100 + " + galeno + ") * p.cant_modulos) as alquiler, "
				+ "printf('%.2f', (" + totalGastosModulos + " * p.cant_modulos) + (((" + galeno + " * e.margen_ganancia)/100 + " + galeno + ") * p.cant_modulos)) as total_general "
				+ "from profesionales p, movimientos m "
				+ "join especialidades e on e.idespecialidad = p.idespecialidad "
				+ "join conceptos c on c.idconcepto = m.idconcepto "
				+ "where '" + fechaApertura + "' between date(m.fecha,'start of month') and date(m.fecha,'start of month', '+1 month', '-1 day') "
				+ "and p.matricula = " + matricula;
		try {
			return getMovimientoMensual(DBUtil.dbExecuteQuery(selectStmt));
		} catch (SQLException e) {
			Alert alert2 = new Alert(AlertType.ERROR);
			alert2.setTitle("Error de SQL");
			alert2.setContentText("Imposible mostrar las Facturas " + e);
			e.printStackTrace();
			alert2.showAndWait();
			throw e;
		}
	}
	
	private static ObservableList<Factura> getMovimientoMensual(ResultSet rs)	throws SQLException, ClassNotFoundException {
		ObservableList<Factura> listaFacturasMensuales = FXCollections.observableArrayList();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		while (rs.next()) {
			Factura factura = new Factura();
			factura.setFecha_movimiento(LocalDate.parse(rs.getString("fecha_movimiento"), formatter));
			factura.setDescripcion(rs.getString("descripcion"));
			factura.setImporte(rs.getDouble("importe"));
			factura.setProporcional(rs.getDouble("proporcional"));
			factura.setTotal(rs.getDouble("total"));
			factura.setTotal_expensas(rs.getDouble("total_expensas"));
			factura.setAlquiler(rs.getDouble("alquiler"));
			factura.setTotal_general(rs.getDouble("total_general"));
			listaFacturasMensuales.add(factura);
		}
		rs.close();
		return listaFacturasMensuales;
	}
	
}