package cl.duoc.ctrlaltreparar.repository;

import cl.duoc.ctrlaltreparar.dao.PersistenciaException;
import cl.duoc.ctrlaltreparar.dao.ProductoDAO;
import cl.duoc.ctrlaltreparar.dao.ProductoDAO.Registro;
import cl.duoc.ctrlaltreparar.model.Producto;
import cl.duoc.ctrlaltreparar.model.Proveedor;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class InventarioRepository {
    private final ProductoDAO dao;

    public InventarioRepository(ProductoDAO dao) {
        this.dao = Objects.requireNonNull(dao);
    }

    public List<Registro> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public List<Proveedor> obtenerProveedores() throws PersistenciaException {
        return dao.obtenerProveedores();
    }

    public void registrarProveedor(Proveedor proveedor) throws PersistenciaException {
        dao.guardarProveedor(proveedor);
    }

    public void guardar(Producto producto) throws PersistenciaException {
        dao.insertar(producto);
    }

    public void guardar(Registro original, Producto producto) throws PersistenciaException {
        if (!original.getProducto().getCodigo().equals(producto.getCodigo())) {
            throw new IllegalArgumentException("El código de un producto registrado no se puede cambiar.");
        }
        dao.actualizar(producto);
    }

    public void avanzarEstado(Registro registro) throws PersistenciaException {
        dao.avanzarEstado(registro.getProducto().getCodigo(), registro.getEstado());
    }

    public void eliminar(Registro registro) throws PersistenciaException {
        dao.eliminar(registro.getProducto().getCodigo());
    }

    public boolean coincide(Registro registro, String texto) {
        String criterio = texto.strip().toLowerCase(Locale.ROOT);
        Producto producto = registro.getProducto();
        return producto.getCodigo().toLowerCase(Locale.ROOT).contains(criterio)
                || producto.getMarca().toLowerCase(Locale.ROOT).contains(criterio)
                || producto.getTipo().toString().toLowerCase(Locale.ROOT).contains(criterio)
                || producto.getProveedor().getEmpresa().toLowerCase(Locale.ROOT).contains(criterio)
                || registro.getEstado().toString().toLowerCase(Locale.ROOT).contains(criterio);
    }
}
