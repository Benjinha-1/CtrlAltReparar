package cl.duoc.ctrlaltreparar.dao;

import cl.duoc.ctrlaltreparar.conexion.ConexionBD;
import cl.duoc.ctrlaltreparar.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {
    @Override
    public List<Registro> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT p.*, v.empresa, v.telefono, v.correo,
                       pasta_termica.gramos, pasta_termica.conductividad, pasta_termica.tipo_pasta,
                       memoria_ram.capacidad_ram_gb, memoria_ram.tecnologia, memoria_ram.velocidad_mhz, memoria_ram.formato,
                       disco_ssd.capacidad_ssd_gb, disco_ssd.interfaz, disco_ssd.lectura_mbs,
                       fuente_poder.potencia_w, fuente_poder.certificacion, fuente_poder.modular,
                       ventilador.tamano_mm, ventilador.rpm, ventilador.rgb
                FROM producto p JOIN proveedor v ON p.rut = v.rut
                LEFT JOIN pasta_termica ON p.codigo = pasta_termica.codigo
                LEFT JOIN memoria_ram ON p.codigo = memoria_ram.codigo
                LEFT JOIN disco_ssd ON p.codigo = disco_ssd.codigo
                LEFT JOIN fuente_poder ON p.codigo = fuente_poder.codigo
                LEFT JOIN ventilador ON p.codigo = ventilador.codigo
                ORDER BY p.codigo
                """;
        List<Registro> registros = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoProducto tipo = TipoProducto.buscar(rs.getString("tipo"));
                DatosProducto datos = new DatosProducto(rs.getString("codigo"),
                        rs.getString("marca"), rs.getInt("precio"), rs.getInt("garantia_meses"),
                        leerProveedor(rs));
                List<String> especificos = leerDetalle(rs, tipo);
                registros.add(new Registro(tipo.crear(datos, especificos),
                        EstadoProducto.buscar(rs.getString("estado"))));
            }
            return registros;
        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar el inventario", e);
        }
    }

    @Override
    public List<Proveedor> obtenerProveedores() throws PersistenciaException {
        List<Proveedor> proveedores = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM proveedor ORDER BY empresa, rut");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                proveedores.add(leerProveedor(rs));
            }
            return proveedores;
        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar los proveedores", e);
        }
    }

    @Override
    public void guardarProveedor(Proveedor proveedor) throws PersistenciaException {
        String sql = "INSERT INTO proveedor (rut, empresa, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getEmpresa());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getCorreo());
            exigirRegistro(ps.executeUpdate());
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un proveedor con ese RUT.", e);
        } catch (SQLException e) {
            throw error("registrar el proveedor", e);
        }
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        guardar(producto, false);
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        guardar(producto, true);
    }

    private void guardar(Producto producto, boolean editar) throws PersistenciaException {
        String sql = editar
                ? """
                  UPDATE producto SET marca=?, precio=?, garantia_meses=?, rut=?
                  WHERE codigo=?
                  """
                : """
                  INSERT INTO producto (marca, precio, garantia_meses, rut, codigo, tipo)
                  VALUES (?, ?, ?, ?, ?, ?)
                  """;
        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try (PreparedStatement bloqueo = cn.prepareStatement(
                    "SELECT id FROM control_inventario WHERE id=1 FOR UPDATE");
                 ResultSet fila = bloqueo.executeQuery()) {
                if (!fila.next()) {
                    throw new PersistenciaException("Falta inicializar la base de datos con el script del proyecto.");
                }
                validarRegistro(cn, producto, editar);
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, producto.getMarca());
                    ps.setInt(2, producto.getPrecio());
                    ps.setInt(3, producto.getGarantiaMeses());
                    ps.setString(4, producto.getProveedor().getRut());
                    ps.setString(5, producto.getCodigo());
                    if (!editar) {
                        ps.setString(6, producto.getTipo().getCodigo());
                    }
                    exigirRegistro(ps.executeUpdate());
                }
                guardarDetalle(cn, producto, editar);
                cn.commit();
            } catch (SQLException | PersistenciaException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw error("guardar el producto", e);
        }
    }

    private List<String> leerDetalle(ResultSet rs, TipoProducto tipo) throws SQLException {
        List<String> datos = new ArrayList<>();
        if (tipo == TipoProducto.PT) {
            datos.add(rs.getString("gramos"));
            datos.add(rs.getString("conductividad"));
            datos.add(rs.getString("tipo_pasta"));
        } else if (tipo == TipoProducto.RM) {
            datos.add(rs.getString("capacidad_ram_gb"));
            datos.add(rs.getString("tecnologia"));
            datos.add(rs.getString("velocidad_mhz"));
            datos.add(rs.getString("formato"));
        } else if (tipo == TipoProducto.SD) {
            datos.add(rs.getString("capacidad_ssd_gb"));
            datos.add(rs.getString("interfaz"));
            datos.add(rs.getString("lectura_mbs"));
        } else if (tipo == TipoProducto.FP) {
            datos.add(rs.getString("potencia_w"));
            datos.add(rs.getString("certificacion"));
            datos.add(rs.getBoolean("modular") ? "Sí" : "No");
        } else if (tipo == TipoProducto.VT) {
            datos.add(rs.getString("tamano_mm"));
            datos.add(rs.getString("rpm"));
            datos.add(rs.getBoolean("rgb") ? "Sí" : "No");
        }
        if (datos.contains(null)) {
            throw new SQLException("Falta el detalle de " + rs.getString("codigo"));
        }
        return datos;
    }

    private void guardarDetalle(Connection cn, Producto producto, boolean editar)
            throws SQLException, PersistenciaException {
        if (producto instanceof PastaTermica) {
            PastaTermica detalle = (PastaTermica) producto;
            String sql;
            if (editar) {
                sql = "UPDATE pasta_termica SET gramos=?, conductividad=?, tipo_pasta=? WHERE codigo=?";
            } else {
                sql = "INSERT INTO pasta_termica (gramos, conductividad, tipo_pasta, codigo) VALUES (?, ?, ?, ?)";
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, detalle.getGramos());
                ps.setDouble(2, detalle.getConductividad());
                ps.setString(3, detalle.getTipoPasta());
                ps.setString(4, producto.getCodigo());
                exigirRegistro(ps.executeUpdate());
            }
        } else if (producto instanceof MemoriaRAM) {
            MemoriaRAM detalle = (MemoriaRAM) producto;
            String sql;
            if (editar) {
                sql = "UPDATE memoria_ram SET capacidad_ram_gb=?, tecnologia=?, velocidad_mhz=?, formato=? WHERE codigo=?";
            } else {
                sql = "INSERT INTO memoria_ram (capacidad_ram_gb, tecnologia, velocidad_mhz, formato, codigo) VALUES (?, ?, ?, ?, ?)";
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, detalle.getCapacidadGB());
                ps.setString(2, detalle.getTecnologia());
                ps.setInt(3, detalle.getVelocidadMHz());
                ps.setString(4, detalle.getFormato());
                ps.setString(5, producto.getCodigo());
                exigirRegistro(ps.executeUpdate());
            }
        } else if (producto instanceof DiscoSSD) {
            DiscoSSD detalle = (DiscoSSD) producto;
            String sql;
            if (editar) {
                sql = "UPDATE disco_ssd SET capacidad_ssd_gb=?, interfaz=?, lectura_mbs=? WHERE codigo=?";
            } else {
                sql = "INSERT INTO disco_ssd (capacidad_ssd_gb, interfaz, lectura_mbs, codigo) VALUES (?, ?, ?, ?)";
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, detalle.getCapacidadGB());
                ps.setString(2, detalle.getInterfaz());
                ps.setInt(3, detalle.getVelocidadLecturaMBs());
                ps.setString(4, producto.getCodigo());
                exigirRegistro(ps.executeUpdate());
            }
        } else if (producto instanceof FuentePoder) {
            FuentePoder detalle = (FuentePoder) producto;
            String sql;
            if (editar) {
                sql = "UPDATE fuente_poder SET potencia_w=?, certificacion=?, modular=? WHERE codigo=?";
            } else {
                sql = "INSERT INTO fuente_poder (potencia_w, certificacion, modular, codigo) VALUES (?, ?, ?, ?)";
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, detalle.getPotenciaW());
                ps.setString(2, detalle.getCertificacion());
                ps.setBoolean(3, detalle.isModular());
                ps.setString(4, producto.getCodigo());
                exigirRegistro(ps.executeUpdate());
            }
        } else if (producto instanceof Ventilador) {
            Ventilador detalle = (Ventilador) producto;
            String sql;
            if (editar) {
                sql = "UPDATE ventilador SET tamano_mm=?, rpm=?, rgb=? WHERE codigo=?";
            } else {
                sql = "INSERT INTO ventilador (tamano_mm, rpm, rgb, codigo) VALUES (?, ?, ?, ?)";
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, detalle.getTamanoMM());
                ps.setInt(2, detalle.getRpm());
                ps.setBoolean(3, detalle.isIluminacionRGB());
                ps.setString(4, producto.getCodigo());
                exigirRegistro(ps.executeUpdate());
            }
        } else {
            throw new PersistenciaException("Tipo de producto desconocido.");
        }
    }

    private void validarRegistro(Connection cn, Producto producto, boolean editar)
            throws SQLException, PersistenciaException {
        String codigo = producto.getCodigo();
        String tipo = producto.getTipo().getCodigo();
        int existentes = contar(cn, "SELECT COUNT(*) FROM producto WHERE codigo=?", codigo);
        if (editar && existentes == 0) {
            throw new PersistenciaException("El producto ya no está en el inventario.");
        }
        if (!editar && existentes > 0) {
            throw new PersistenciaException("El código " + codigo + " ya está registrado.");
        }
        int porProveedor = contar(cn, "SELECT COUNT(*) FROM producto WHERE rut=? AND codigo<>?",
                producto.getProveedor().getRut(), codigo);
        if (porProveedor >= 5) {
            throw new PersistenciaException("El proveedor ya tiene 5 productos registrados.");
        }
        if (!editar) {
            int activos = contar(cn, "SELECT COUNT(*) FROM producto WHERE tipo=? AND estado<>'ENTREGADO'", tipo);
            int capacidad = producto.getTipo().getCapacidad();
            if (activos >= capacidad) {
                throw new PersistenciaException(producto.getTipo() + " ya alcanzó su capacidad de " + capacidad + " unidades activas.");
            }
        }
    }

    private int contar(Connection cn, String sql, String... valores) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setString(i + 1, valores[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Override
    public void avanzarEstado(String codigo, EstadoProducto actual) throws PersistenciaException {
        String sql = "UPDATE producto SET estado=? WHERE codigo=? AND estado=?";
        try (Connection cn = ConexionBD.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, actual.siguiente().getCodigo());
            ps.setString(2, codigo);
            ps.setString(3, actual.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El producto cambió o fue eliminado. Recargue el inventario.");
            }
        } catch (SQLException e) {
            throw error("cambiar el estado", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM producto WHERE codigo=?")) {
            ps.setString(1, codigo);
            exigirRegistro(ps.executeUpdate());
        } catch (SQLException e) {
            throw error("eliminar el producto", e);
        }
    }

    private void exigirRegistro(int filas) throws PersistenciaException {
        if (filas == 0) {
            throw new PersistenciaException("El producto ya no está en el inventario.");
        }
    }

    private Proveedor leerProveedor(ResultSet rs) throws SQLException {
        return new Proveedor(rs.getString("rut"), rs.getString("empresa"),
                rs.getString("telefono"), rs.getString("correo"));
    }

    private PersistenciaException error(String accion, Exception causa) {
        return new PersistenciaException("No se pudo " + accion + ". " + causa.getMessage(), causa);
    }
}
