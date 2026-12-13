package gymApp.gestores;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexion {

	private static final String URL = Configuracion.get("db.url");

	// Las tablas se crean solas la primera vez que se usa la base de datos
	static {
		crearTablas();
	}

	public static Connection abrir() throws SQLException {
		Connection con = DriverManager.getConnection(URL);
		try (Statement st = con.createStatement()) {
			st.execute("PRAGMA foreign_keys = ON");
		}
		return con;
	}

	private static void crearTablas() {
		try (Connection con = abrir(); Statement st = con.createStatement()) {
			st.execute("CREATE TABLE IF NOT EXISTS usuario ("
					+ "id INTEGER PRIMARY KEY, "
					+ "altura REAL NOT NULL, "
					+ "peso REAL NOT NULL)");
			st.execute("CREATE TABLE IF NOT EXISTS rutina ("
					+ "id INTEGER PRIMARY KEY, "
					+ "dia TEXT NOT NULL UNIQUE COLLATE NOCASE)");
			st.execute("CREATE TABLE IF NOT EXISTS ejercicio ("
					+ "id INTEGER PRIMARY KEY, "
					+ "rutina_id INTEGER NOT NULL REFERENCES rutina(id) ON DELETE CASCADE, "
					+ "nombre TEXT NOT NULL, "
					+ "series INTEGER NOT NULL, "
					+ "repeticiones INTEGER NOT NULL, "
					+ "peso REAL NOT NULL, "
					+ "descanso REAL NOT NULL)");
		} catch (SQLException e) {
			throw new IllegalStateException("Error al crear las tablas: " + e.getMessage(), e);
		}
	}
}
