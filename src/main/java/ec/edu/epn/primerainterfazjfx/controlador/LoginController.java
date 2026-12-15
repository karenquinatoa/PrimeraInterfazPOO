package ec.edu.epn.primerainterfazjfx.controlador;

import ec.edu.epn.primerainterfazjfx.HelloApplication;
import ec.edu.epn.primerainterfazjfx.dao.UsuarioDAO;
import ec.edu.epn.primerainterfazjfx.excepciones.CredencialesInvalidasException;
import ec.edu.epn.primerainterfazjfx.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class    LoginController {

    @FXML
    private Button btnIngresar;

    @FXML
    private Label lblMensaje;

    @FXML
    private PasswordField txtClave;

    @FXML
    private TextField txtUsuario;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML

    void onIngresarClick(ActionEvent event) {
        try {

            Usuario u = usuarioDAO.login(txtUsuario.getText(), txtClave.getText());
            abrirVentanaCliente(u);

            lblMensaje.setText("Bienvenido, " + u.getNombre());

        } catch (CredencialesInvalidasException e) {
            lblMensaje.setText(e.getMessage());
        } catch (SQLException e) {

            lblMensaje.setText("Error de conexión: " + e.getMessage());
        }catch (IOException e){
            lblMensaje.setText("No se puede abrir la ventana de clientes "+ e.getMessage());
        }
    }

    private void abrirVentanaCliente(Usuario u) throws IOException{
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("/clientes-view.fxml"));
        Stage stage = (Stage) txtUsuario.getScene().getWindow();
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("administrador de clientes bienvenido, "+ u.getNombre());

    }

}