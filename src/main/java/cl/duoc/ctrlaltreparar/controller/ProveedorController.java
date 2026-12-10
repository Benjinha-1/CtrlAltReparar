package cl.duoc.ctrlaltreparar.controller;

import cl.duoc.ctrlaltreparar.model.Proveedor;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ProveedorController {
    @FXML private TextField txtRut, txtEmpresa, txtTelefono, txtCorreo;
    @FXML private Label lblError;

    public Proveedor leerProveedor() {
        return new Proveedor(txtRut.getText().strip(), txtEmpresa.getText(),
                txtTelefono.getText().strip(), txtCorreo.getText().strip());
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }
}
