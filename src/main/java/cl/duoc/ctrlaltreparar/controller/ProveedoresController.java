package cl.duoc.ctrlaltreparar.controller;

import cl.duoc.ctrlaltreparar.dao.PersistenciaException;
import cl.duoc.ctrlaltreparar.dao.ProductoDAO.Registro;
import cl.duoc.ctrlaltreparar.model.Proveedor;
import cl.duoc.ctrlaltreparar.repository.InventarioRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controlador de la segunda ventana: directorio de proveedores.
 * Muestra cada proveedor y cuántas unidades tiene registradas en el inventario.
 */
public class ProveedoresController {

    /** Fila de la tabla: un proveedor y su cantidad de unidades registradas. */
    public static class Fila {
        private final Proveedor proveedor;
        private final int unidades;

        public Fila(Proveedor proveedor, int unidades) {
            this.proveedor = proveedor;
            this.unidades = unidades;
        }

        public Proveedor getProveedor() {
            return proveedor;
        }

        public int getUnidades() {
            return unidades;
        }

        public boolean coincide(String texto) {
            String criterio = texto.strip().toLowerCase(Locale.ROOT);
            return proveedor.getRut().toLowerCase(Locale.ROOT).contains(criterio)
                    || proveedor.getEmpresa().toLowerCase(Locale.ROOT).contains(criterio)
                    || proveedor.getTelefono().contains(criterio)
                    || proveedor.getCorreo().toLowerCase(Locale.ROOT).contains(criterio);
        }
    }

    private final InventarioRepository inventario;
    private final ObservableList<Fila> filas = FXCollections.observableArrayList();

    @FXML private TextField txtBuscar;
    @FXML private TableView<Fila> tabla;
    @FXML private TableColumn<Fila, String> colRut, colEmpresa, colTelefono, colCorreo;
    @FXML private TableColumn<Fila, Integer> colUnidades;
    @FXML private Label lblMensaje;

    public ProveedoresController(InventarioRepository inventario) {
        this.inventario = inventario;
    }

    @FXML
    private void initialize() {
        FilteredList<Fila> filtradas = new FilteredList<>(filas);
        SortedList<Fila> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);
        txtBuscar.textProperty().addListener((obs, anterior, texto) ->
                filtradas.setPredicate(fila -> fila.coincide(texto)));

        colRut.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProveedor().getRut()));
        colEmpresa.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProveedor().getEmpresa()));
        colTelefono.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProveedor().getTelefono()));
        colCorreo.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProveedor().getCorreo()));
        colUnidades.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().getUnidades()));
        onRecargar();
    }

    @FXML
    private void onRecargar() {
        try {
            Map<String, Integer> unidadesPorRut = new HashMap<>();
            for (Registro registro : inventario.obtenerTodos()) {
                unidadesPorRut.merge(registro.getProducto().getProveedor().getRut(), 1, Integer::sum);
            }
            List<Fila> nuevas = new ArrayList<>();
            for (Proveedor proveedor : inventario.obtenerProveedores()) {
                nuevas.add(new Fila(proveedor, unidadesPorRut.getOrDefault(proveedor.getRut(), 0)));
            }
            filas.setAll(nuevas);
            lblMensaje.setText(nuevas.size() + " proveedores registrados.");
        } catch (PersistenciaException e) {
            lblMensaje.setText("No se pudieron cargar los proveedores. " + e.getMessage());
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) tabla.getScene().getWindow()).close();
    }
}
