// Paquete donde vive esta clase: la capa DAO (acceso a datos) del proyecto
package ec.edu.epn.primerainterfazjfx.dao;

// Excepción personalizada que se lanza cuando faltan datos en el formulario
import ec.edu.epn.primerainterfazjfx.excepciones.DatosInvalidosException;
// Clase modelo que representa a un cliente (una fila de la tabla)
import ec.edu.epn.primerainterfazjfx.modelo.Cliente;
// Clase de utilidad que entrega la conexión a la base de datos
import ec.edu.epn.primerainterfazjfx.utils.Conexion;

import java.sql.Connection;        // Representa la conexión abierta con la BD
import java.sql.PreparedStatement; // Sentencia SQL precompilada con parámetros (?)
import java.sql.ResultSet;         // Resultado de un SELECT (filas devueltas)
import java.sql.SQLException;      // Error que puede ocurrir al usar la BD
import java.time.LocalDate;        // Tipo de dato para fechas (sin hora)
import java.util.ArrayList;        // Implementación de lista dinámica
import java.util.List;             // Interfaz de lista

// DAO = Data Access Object: concentra todas las operaciones SQL de la tabla clientes
// DAO = Data Access Object: concentra todas las operaciones SQL de la tabla clientes
public class ClienteDAO {

    // Revisa que no falte ningún dato obligatorio antes de guardar en la BD
    private void validar(Cliente c) {
        // isBlank() es true si el texto está vacío o solo tiene espacios
        // Para la fecha se compara con null porque es un objeto, no un texto
        if (c.getCedula().isBlank() || c.getNombres().isBlank() || c.getApellidos().isBlank()
                || c.getDireccion().isBlank() || c.getEmail().isBlank() || c.getFechaNacimiento() == null) {
            // Si falta algo, se lanza la excepción personalizada y se corta la ejecución
            throw new DatosInvalidosException("Complete todos los campos");
        }
    }

    // Llena los ? de la sentencia SQL con los datos del cliente (lo usan insertar y actualizar)
    private void asignarDatos(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getCedula());                      // ? #1 -> cédula
        ps.setString(2, c.getNombres());                     // ? #2 -> nombres
        ps.setString(3, c.getApellidos());                   // ? #3 -> apellidos
        ps.setObject(4, c.getFechaNacimiento());             // ? #4 -> fecha (LocalDate)
        ps.setString(5, String.valueOf(c.getSexo()));        // ? #5 -> sexo; se pasa de char a String
        ps.setString(6, c.getDireccion());                   // ? #6 -> dirección
        ps.setString(7, c.getEmail());                       // ? #7 -> correo
        ps.setDouble(8, c.getSueldo());                      // ? #8 -> sueldo
        ps.setBoolean(9, c.isActivo());                      // ? #9 -> activo (true/false)
    }

    //De la tabla del SQL al objeto en Java, MYSQL devuelve filas y el DAO convierte cada una en un objeto cliente
    private Cliente crearCliente(ResultSet rs) throws SQLException {
        // Lee cada columna de la fila actual por su nombre y arma un nuevo Cliente
        return new Cliente(rs.getInt("id"), rs.getString("cedula"),             // id y cédula
                rs.getString("nombres"),rs.getString("apellidos"),              // nombres y apellidos
                rs.getObject("fecha_nacimiento", LocalDate.class),              // fecha convertida a LocalDate
                rs.getString("sexo").charAt(0),                                 // sexo: toma el primer carácter del texto
                rs.getString("direccion"),rs.getString("email"),                // dirección y correo
                rs.getDouble("sueldo"),rs.getBoolean("activo")                  // sueldo y estado activo
        );
    }

    // Busca clientes cuya cédula empiece con el texto recibido
    public List<Cliente> buscar(String cedula) throws SQLException {
        // Lista vacía donde se guardarán los clientes encontrados
        List<Cliente> lista = new ArrayList<>();
        // Consulta con un ? que se llenará después; LIKE permite buscar coincidencias parciales
        String sql = "SELECT * FROM clientes where cedula LIKE ?";
        // Abre la conexión a la base de datos
        Connection con = Conexion.conectar();
        try{
            // Prepara la sentencia SQL con la conexión abierta
            PreparedStatement ps = con.prepareStatement(sql);
            //Mando a modificar la plantilla sql
            // Reemplaza el ? por la cédula + "%" (el % significa "cualquier cosa después")
            ps.setString(1, cedula+"%");
            // Ejecuta el SELECT y guarda las filas devueltas en rs
            ResultSet rs = ps.executeQuery();
            // rs.next() avanza fila por fila; devuelve false cuando ya no hay más
            while (rs.next()) {
                // Convierte la fila actual en un Cliente y lo agrega a la lista
                lista.add(crearCliente(rs));
            }
        }finally{
            // finally se ejecuta siempre (haya error o no): así la conexión no queda abierta
            con.close();
        }
        // Devuelve la lista (vacía si no hubo coincidencias)
        return lista;
    }

    //Del objeto a la tabla del SQL, el formulario arma un cliente y el DAO copia cada atributo en un ?:
    public void insertar(Cliente c) throws SQLException {
        // Primero valida los datos; si faltan, lanza la excepción y no llega a la BD
        validar(c);
        // INSERT con 9 ? (uno por columna); el id no se incluye porque la BD lo genera sola
        String sql = "INSERT INTO clientes(cedula, nombres, apellidos, fecha_nacimiento, sexo, direccion, email, " +
                "sueldo, activo) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        // Abre la conexión
        Connection con = Conexion.conectar();
        try{
            // Prepara la sentencia
            PreparedStatement ps = con.prepareStatement(sql);
            // Llena los 9 ? con los datos del cliente
            asignarDatos(ps,c);
            // Ejecuta el INSERT (executeUpdate se usa para INSERT, UPDATE y DELETE)
            ps.executeUpdate();
        }finally{
            // Cierra la conexión siempre
            con.close();
        }
    }

    // Modifica un cliente que ya existe en la tabla
    public void actualizar(Cliente c) throws SQLException {
        // Valida los datos antes de tocar la BD
        validar(c);
        // UPDATE con 10 ?: 9 columnas a cambiar + el id en el WHERE
        // El WHERE es clave: sin él se actualizarían TODOS los clientes
        String sql = "UPDATE clientes SET cedula = ?, nombres = ?, apellidos = ?, fecha_nacimiento = ?, sexo = ?," +
                "direccion= ?, email = ?, sueldo = ?, activo = ? WHERE id = ?";
        // Abre la conexión
        Connection con = Conexion.conectar();
        try{
            // Prepara la sentencia
            PreparedStatement ps = con.prepareStatement(sql);
            // Llena los ? del 1 al 9 con los datos del cliente
            asignarDatos(ps,c);
            // El ? #10 es el id del WHERE: indica cuál cliente se actualiza
            ps.setInt(10, c.getId());
            // Ejecuta el UPDATE
            ps.executeUpdate();
        }finally{
            // Cierra la conexión siempre
            con.close();
        }

    }

    // Borra de la tabla el cliente que tenga el id recibido
    public void eliminar(int id) throws SQLException {
        // DELETE con WHERE para borrar solo ese cliente (sin WHERE se borraría toda la tabla)
        String sql = "DELETE FROM clientes WHERE id = ?";
        // Abre la conexión
        Connection con = Conexion.conectar();
        try{
            // Prepara la sentencia
            PreparedStatement ps = con.prepareStatement(sql);
            // Reemplaza el ? por el id del cliente a eliminar
            ps.setInt(1, id);
            // Ejecuta el DELETE
            ps.executeUpdate();
        }finally{
            // Cierra la conexión siempre
            con.close();
        }

    }

}