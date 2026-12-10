package cl.duoc.ctrlaltreparar.dao;

import cl.duoc.ctrlaltreparar.model.EstadoProducto;
import cl.duoc.ctrlaltreparar.model.Producto;
import cl.duoc.ctrlaltreparar.model.Proveedor;
import java.util.List;

public interface ProductoDAO {
    public static class Registro {
        private Producto producto;
        private EstadoProducto estado;

        public Registro(Producto producto, EstadoProducto estado) {
            this.producto = producto;
            this.estado = estado;
        }

        public Producto getProducto() {
            return producto;
        }

        public EstadoProducto getEstado() {
            return estado;
        }
    }

    List<Registro> obtenerTodos() throws PersistenciaException;
    List<Proveedor> obtenerProveedores() throws PersistenciaException;
    void guardarProveedor(Proveedor proveedor) throws PersistenciaException;
    void insertar(Producto producto) throws PersistenciaException;
    void actualizar(Producto producto) throws PersistenciaException;
    void avanzarEstado(String codigo, EstadoProducto actual) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
