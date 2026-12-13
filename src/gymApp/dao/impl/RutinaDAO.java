package gymApp.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import gymApp.gestores.Conexion;
import gymApp.dao.IRutinaDAO;
import gymApp.model.Ejercicio;
import gymApp.model.Rutina;

public class RutinaDAO implements IRutinaDAO {

	@Override
	public boolean guardar(Rutina rutina) {
		try (Connection con = Conexion.abrir()) {
			// Transaccion: o se guarda la rutina entera o no se guarda nada
			con.setAutoCommit(false);
			try {
				borrar(con, rutina.getDia()); // sustituye si ya existia
				int id = insertarRutina(con, rutina.getDia());
				insertarEjercicios(con, id, rutina);
				con.commit();
				return true;
			} catch (SQLException e) {
				con.rollback();
				throw e;
			}
		} catch (SQLException e) {
			System.out.println("Error al guardar la rutina: " + e.getMessage());
			return false;
		}
	}

	@Override
	public Rutina obtenerPorDia(String dia) {
		try (Connection con = Conexion.abrir()) {
			return leer(con, dia);
		} catch (SQLException e) {
			throw new IllegalStateException("Error al leer la rutina: " + e.getMessage(), e);
		}
	}

	@Override
	public List<Rutina> obtenerTodas() {
		List<Rutina> rutinas = new ArrayList<>();
		try (Connection con = Conexion.abrir();
				PreparedStatement ps = con.prepareStatement("SELECT dia FROM rutina ORDER BY id");
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				rutinas.add(leer(con, rs.getString("dia")));
			}
			return rutinas;
		} catch (SQLException e) {
			throw new IllegalStateException("Error al leer las rutinas: " + e.getMessage(), e);
		}
	}

	@Override
	public boolean eliminar(String dia) {
		try (Connection con = Conexion.abrir()) {
			return borrar(con, dia) > 0;
		} catch (SQLException e) {
			System.out.println("Error al eliminar la rutina: " + e.getMessage());
			return false;
		}
	}

	// Los ejercicios se borran solos por el ON DELETE CASCADE
	private int borrar(Connection con, String dia) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement("DELETE FROM rutina WHERE dia = ?")) {
			ps.setString(1, dia);
			return ps.executeUpdate();
		}
	}

	private int insertarRutina(Connection con, String dia) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement("INSERT INTO rutina (dia) VALUES (?)")) {
			ps.setString(1, dia);
			ps.executeUpdate();
		}
		try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
			rs.next();
			return rs.getInt(1);
		}
	}

	private void insertarEjercicios(Connection con, int rutinaId, Rutina rutina) throws SQLException {
		String sql = "INSERT INTO ejercicio (rutina_id, nombre, series, repeticiones, peso, descanso) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			for (Ejercicio ej : rutina.getListaEjercicios()) {
				ps.setInt(1, rutinaId);
				ps.setString(2, ej.getNombre());
				ps.setInt(3, ej.getSeries());
				ps.setInt(4, ej.getRepeticiones());
				ps.setDouble(5, ej.getPeso());
				ps.setDouble(6, ej.getDescansoMinutos());
				ps.executeUpdate();
			}
		}
	}

	private Rutina leer(Connection con, String dia) throws SQLException {
		String sqlRutina = "SELECT id, dia FROM rutina WHERE dia = ?";
		String sqlEjercicios = "SELECT * FROM ejercicio WHERE rutina_id = ? ORDER BY id";
		try (PreparedStatement psRutina = con.prepareStatement(sqlRutina)) {
			psRutina.setString(1, dia);
			try (ResultSet rsRutina = psRutina.executeQuery()) {
				if (!rsRutina.next()) {
					return null;
				}
				Rutina rutina = new Rutina(rsRutina.getString("dia"));
				try (PreparedStatement ps = con.prepareStatement(sqlEjercicios)) {
					ps.setInt(1, rsRutina.getInt("id"));
					try (ResultSet rs = ps.executeQuery()) {
						while (rs.next()) {
							rutina.agregarEjercicio(new Ejercicio(rs.getString("nombre"), rs.getInt("series"),
									rs.getInt("repeticiones"), rs.getDouble("peso"), rs.getDouble("descanso")));
						}
					}
				}
				return rutina;
			}
		}
	}
}