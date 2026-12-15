package ec.edu.epn.primerainterfazjfx.controlador;

import ec.edu.epn.primerainterfazjfx.dao.ClienteDAO;
import ec.edu.epn.primerainterfazjfx.excepciones.DatosInvalidosException;
import ec.edu.epn.primerainterfazjfx.modelo.Cliente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class ClienteFormController {

    @FXML
    private CheckBox chkActivo;

    @FXML
    private DatePicker dpFechaNac;

    @FXML
    private ToggleGroup grupoSexo;

    @FXML
    private RadioButton rbFemenino;

    @FXML
    private RadioButton rbMasculino;

    @FXML
    private TextField txtApellidos;

    @FXML
    private TextField txtCedula;

    @FXML
    private TextField txtDireccion;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtNombres;

    @FXML
    private TextField txtSueldo;
    private final ClienteDAO clienteDAO = new ClienteDAO();

    private void cerrar() {
        // Obtiene la ventana actual a partir de uno de sus controles.
        Stage ventana = (Stage) txtCedula.getScene().getWindow();
        ventana.close();
    }


    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }


    private Cliente leerFormulario(int id) {

        char sexo = 'M';
        if (rbFemenino.isSelected()) {
            sexo = 'F';
        }


        double sueldo = Double.parseDouble(txtSueldo.getText());


        return new Cliente(id, txtCedula.getText(), txtNombres.getText(),
                txtApellidos.getText(), dpFechaNac.getValue(), sexo,
                txtDireccion.getText(), txtEmail.getText(), sueldo,
                chkActivo.isSelected());
    }
    @FXML
    void onCancelarClick(ActionEvent event) {
        cerrar();
    }

    @FXML
    void onGuardarClick(ActionEvent event) {

        try {
            if (cliente == null) {

                clienteDAO.insertar(leerFormulario(0));
            } else {

                clienteDAO.actualizar(leerFormulario(cliente.getId()));
            }

            cerrar();
        } catch (DatosInvalidosException e) {

            mostrarError(e.getMessage());
        } catch (NumberFormatException e) {

            mostrarError("El sueldo debe ser un número");
        } catch (SQLIntegrityConstraintViolationException e) {

            mostrarError("Ya existe un cliente con esa cédula");
        } catch (SQLException e) {

            mostrarError("Error de base de datos: " + e.getMessage());
        }

    }



    private Cliente cliente;

    public void setCliente(Cliente c) {
        cliente = c;

        if (c != null){
            txtCedula.setText(c.getCedula());
            txtNombres.setText(c.getNombres());
            txtApellidos.setText(c.getApellidos());
            dpFechaNac.setValue(c.getFechaNacimiento());

            if (c.getSexo() == 'F'){
                rbFemenino.setSelected(true);

            }else {
                rbMasculino.setSelected(true);
            }
            txtDireccion.setText(c.getDireccion());
            txtEmail.setText(c.getEmail());
            txtSueldo.setText(String.valueOf( c.getSueldo()));
            chkActivo.setSelected(c.isActivo());

        }



    }











}
