package ec.edu.epn.primerainterfazjfx.dao;

import ec.edu.epn.primerainterfazjfx.excepciones.CredencialesInvalidasException;
import ec.edu.epn.primerainterfazjfx.modelo.Usuario;
import ec.edu.epn.primerainterfazjfx.utils.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {


    public Usuario login(String usuario, String clave) throws SQLException, CredencialesInvalidasException {
        String query = "SELECT * FROM usuarios WHERE usuario = ? AND clave = ?";

        Connection con = Conexion.conectar();

        try {
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, usuario);
            ps.setString(2, clave);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Usuario(rs.getInt("id"), rs.getString("usuario"), rs.getString("clave"), rs.getString("nombre"));
            }

            throw new CredencialesInvalidasException("usuario o contraseña incorrectas");


        }finally {
            con.close();
        }
    }


}
