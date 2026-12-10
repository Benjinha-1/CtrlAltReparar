package cl.duoc.ctrlaltreparar.controller;

import cl.duoc.ctrlaltreparar.dao.PersistenciaException;
import cl.duoc.ctrlaltreparar.App;
import cl.duoc.ctrlaltreparar.dao.ProductoDAO.Registro;
import cl.duoc.ctrlaltreparar.repository.InventarioRepository;
import cl.duoc.ctrlaltreparar.model.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import java.io.IOException;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {
    private final InventarioRepository inventario;
    private final ObservableList<Registro> registros = FXCollections.observableArrayList();

    public MainController(InventarioRepository inventario) {
        this.inventario = inventario;
    }
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private final List<Control> camposEspecificos = new ArrayList<>();

    @FXML private ComboBox<TipoProducto> cbTipo;
    @FXML private ComboBox<String> cbMarca;
    @FXML private ComboBox<Integer> cbGarantia;
    @FXML private ComboBox<Proveedor> cbProveedor;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtPrecio;
    @FXML private GridPane datosEspecificos;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Button btnAvanzar;
    @FXML private TableView<Registro> tabla;
    @FXML private TableColumn<Registro, String> colCodigo, colTipo, colMarca, colProveedor,
            colEstado, colPrecio, colFinal, colTiempo;
    @FXML private Label lblMensaje;
    @FXML private Label lblDatosProveedor;

    private Registro enEdicion;

    @FXML
    private void initialize() {
        cbTipo.getItems().setAll(TipoProducto.listar());
        cbMarca.getItems().setAll(DatosProducto.MARCAS);
        cbGarantia.getItems().setAll(DatosProducto.GARANTIAS);
        cbTipo.valueProperty().addListener((obs, anterior, tipo) -> actualizarCamposPorTipo(tipo));
        cbProveedor.valueProperty().addListener((obs, anterior, proveedor) -> mostrarDatosProveedor(proveedor));

        FilteredList<Registro> filtrados = new FilteredList<>(registros);
        SortedList<Registro> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        txtBuscar.textProperty().addListener((obs, anterior, texto) ->
                filtrados.setPredicate(registro -> inventario.coincide(registro, texto)));

        colCodigo.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProducto().getCodigo()));
        colTipo.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProducto().getTipo().toString()));
        colMarca.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProducto().getMarca()));
        colProveedor.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProducto().getProveedor().getEmpresa()));
        colEstado.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getEstado().toString()));
        colPrecio.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(moneda.format(fila.getValue().getProducto().getPrecio())));
        colFinal.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(moneda.format(fila.getValue().getProducto().calcularPrecioFinal())));
        colTiempo.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(tiempoInstalacion(fila.getValue().getProducto())));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, registro) ->
                actualizarBotonEstado(registro));
        limpiarFormulario();
        onRecargar();
    }

    private void mostrarDatosProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            lblDatosProveedor.setText("—");
        } else {
            lblDatosProveedor.setText(proveedor.getTelefono() + "\n" + proveedor.getCorreo());
        }
    }

    private String tiempoInstalacion(Producto producto) {
        if (producto instanceof Instalable) {
            Instalable instalable = (Instalable) producto;
            return instalable.getTiempoInstalacionMin() + " min";
        }
        return "—";
    }

    @FXML
    private void onRegistrar() {
        try {
            Producto producto = crearDesdeFormulario();
            if (enEdicion == null) {
                inventario.guardar(producto);
            } else {
                inventario.guardar(enEdicion, producto);
            }
            limpiarFormulario();
            cargarTabla();
            mostrarMensaje("Producto " + producto.getCodigo() + " guardado.", false);
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onEditar() {
        Registro seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        enEdicion = seleccionado;
        Producto producto = seleccionado.getProducto();
        cbTipo.setValue(producto.getTipo());
        txtCodigo.setText(producto.getCodigo());
        cbMarca.setValue(producto.getMarca());
        txtPrecio.setText(String.valueOf(producto.getPrecio()));
        cbGarantia.setValue(producto.getGarantiaMeses());
        cbProveedor.setValue(producto.getProveedor());
        List<String> valores = producto.getDatosEspecificos();
        for (int i = 0; i < valores.size(); i++) {
            cargarValor(camposEspecificos.get(i), valores.get(i));
        }
        txtCodigo.setDisable(true);
        cbTipo.setDisable(true);
        btnCancelar.setDisable(false);
        btnRegistrar.setText("Guardar cambios");
        mostrarMensaje("Editando " + producto.getCodigo() + ".", false);
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("", false);
    }

    @FXML
    private void onEliminar() {
        Registro seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        String codigo = seleccionado.getProducto().getCodigo();
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el producto " + codigo + " del inventario?", ButtonType.CANCEL, ButtonType.OK);
        confirmacion.initOwner(tabla.getScene().getWindow());
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            inventario.eliminar(seleccionado);
            if (enEdicion != null && enEdicion.getProducto().getCodigo().equals(codigo)) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarMensaje("Producto " + codigo + " eliminado.", false);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onAvanzar() {
        Registro seleccionado = seleccionado();
        if (seleccionado == null || seleccionado.getEstado() == EstadoProducto.ENTREGADO) {
            return;
        }
        try {
            inventario.avanzarEstado(seleccionado);
            cargarTabla();
            mostrarMensaje("Nuevo estado de " + seleccionado.getProducto().getCodigo() + ": "
                    + seleccionado.getEstado().siguiente() + ".", false);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onRecargar() {
        try {
            Proveedor proveedor = cbProveedor.getValue();
            cbProveedor.getItems().setAll(inventario.obtenerProveedores());
            cbProveedor.setValue(proveedor);
            cargarTabla();
            mostrarMensaje("", false);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onNuevoProveedor() {
        Dialog<Proveedor> dialogo = new Dialog<>();
        dialogo.initOwner(tabla.getScene().getWindow());
        dialogo.setTitle("Registrar proveedor");
        dialogo.setResultConverter(boton -> null);
        ButtonType guardar = new ButtonType("Registrar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, ButtonType.CANCEL);
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/proveedor-view.fxml"));
        try {
            dialogo.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario de proveedor. " + e.getMessage(), true);
            return;
        }
        ProveedorController formulario = loader.getController();
        dialogo.getDialogPane().lookupButton(guardar).addEventFilter(javafx.event.ActionEvent.ACTION, evento -> {
            evento.consume();
            try {
                Proveedor proveedor = formulario.leerProveedor();
                inventario.registrarProveedor(proveedor);
                dialogo.setResult(proveedor);
                dialogo.close();
            } catch (IllegalArgumentException | PersistenciaException e) {
                formulario.mostrarError(e.getMessage());
            }
        });
        dialogo.showAndWait().ifPresent(proveedor -> {
            cbProveedor.getItems().add(proveedor);
            cbProveedor.setValue(proveedor);
            mostrarMensaje("Proveedor " + proveedor.getEmpresa() + " registrado.", false);
        });
    }

    @FXML
    private void onVerProveedores() {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/proveedores-view.fxml"));
        loader.setControllerFactory(tipo -> new ProveedoresController(inventario));
        try {
            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setTitle("CtrlAlt Reparar — Proveedores");
            ventana.setScene(new Scene(loader.load()));
            ventana.show();
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir la ventana de proveedores. " + e.getMessage(), true);
        }
    }

    private void cargarTabla() throws PersistenciaException {
        registros.setAll(inventario.obtenerTodos());
    }

    private Registro seleccionado() {
        Registro registro = tabla.getSelectionModel().getSelectedItem();
        if (registro == null) {
            mostrarMensaje("Seleccione un producto en la tabla.", true);
        }
        return registro;
    }

    private void actualizarBotonEstado(Registro registro) {
        boolean puedeAvanzar = registro != null && registro.getEstado() != EstadoProducto.ENTREGADO;
        btnAvanzar.setDisable(!puedeAvanzar);
        btnAvanzar.setText(puedeAvanzar ? "Pasar a " + registro.getEstado().siguiente() : "Avanzar estado");
    }

    private Producto crearDesdeFormulario() {
        TipoProducto tipo = cbTipo.getValue();
        if (tipo == null || cbGarantia.getValue() == null) {
            throw new IllegalArgumentException("Seleccione el tipo de producto y la garantía.");
        }
        DatosProducto datos = new DatosProducto(txtCodigo.getText().strip(),
                cbMarca.getValue(), leerPrecio(), cbGarantia.getValue(),
                cbProveedor.getValue());
        List<String> valores = new ArrayList<>();
        for (Control campo : camposEspecificos) {
            valores.add(leerValor(campo));
        }
        return tipo.crear(datos, valores);
    }

    private int leerPrecio() {
        try {
            return Integer.parseInt(txtPrecio.getText().strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese el precio como un número entero en CLP.");
        }
    }

    private void actualizarCamposPorTipo(TipoProducto tipo) {
        camposEspecificos.clear();
        datosEspecificos.getChildren().clear();
        if (tipo == null) {
            txtCodigo.setPromptText("AA-0000");
            return;
        }
        txtCodigo.setPromptText(tipo.getCodigo() + "-0000");
        for (TipoProducto.Campo campo : tipo.getCampos()) {
            Control entrada;
            if (campo.getOpciones().isEmpty()) {
                entrada = new TextField();
            } else {
                ComboBox<String> opciones = new ComboBox<>();
                opciones.getItems().setAll(campo.getOpciones());
                entrada = opciones;
            }
            entrada.setMaxWidth(Double.MAX_VALUE);
            datosEspecificos.addRow(camposEspecificos.size(), new Label(campo.getEtiqueta()), entrada);
            camposEspecificos.add(entrada);
        }
    }

    private String leerValor(Control entrada) {
        if (entrada instanceof TextField) {
            TextField texto = (TextField) entrada;
            return texto.getText();
        }
        return (String) ((ComboBox<?>) entrada).getValue();
    }

    private void cargarValor(Control entrada, String valor) {
        if (entrada instanceof TextField) {
            TextField texto = (TextField) entrada;
            texto.setText(valor);
        } else {
            ((ComboBox<?>) entrada).getSelectionModel().select(((ComboBox<?>) entrada).getItems().indexOf(valor));
        }
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setValue(null);
        cbTipo.setDisable(false);
        cbMarca.setValue(null);
        cbGarantia.setValue(0);
        cbProveedor.setValue(null);
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtPrecio.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarBotonEstado(tabla.getSelectionModel().getSelectedItem());
    }

    private void mostrarMensaje(String mensaje, boolean error) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle(error ? "-fx-text-fill: #a32424;" : "-fx-text-fill: #20563f;");
    }
}
