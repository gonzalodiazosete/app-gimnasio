package gymApp.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import gymApp.gestores.Conexion;
import gymApp.dao.IUsuarioDAO;
import gymApp.model.Usuario;

public class UsuarioDAO implements IUsuarioDAO {

	@Override
	public Usuario obtener() {
		String sql = "SELECT altura, peso FROM usuario WHERE id = 1";
		try (Connection con = Conexion.abrir();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			if (rs.next()) {
				return new Usuario(rs.getDouble("altura"), rs.getDouble("peso"));
			}
			return null;
		} catch (SQLException e) {
			throw new IllegalStateException("Error al leer el usuario: " + e.getMessage(), e);
		}
	}

	@Override
	public boolean guardar(Usuario usuario) {
		// Solo hay un usuario: si ya existe, se actualiza
		String sql = "INSERT INTO usuario (id, altura, peso) VALUES (1, ?, ?) "
				+ "ON CONFLICT(id) DO UPDATE SET altura = excluded.altura, peso = excluded.peso";
		try (Connection con = Conexion.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setDouble(1, usuario.getAltura());
			ps.setDouble(2, usuario.getPesoUsuario());
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			System.out.println("Error al guardar el usuario: " + e.getMessage());
			return false;
		}
	}
}
