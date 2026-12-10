package cl.duoc.ctrlaltreparar.model;

public class EstadoProducto {
    public static final EstadoProducto EN_BODEGA = new EstadoProducto("EN_BODEGA", "En bodega");
    public static final EstadoProducto RESERVADO = new EstadoProducto("RESERVADO", "Reservado");
    public static final EstadoProducto EN_INSTALACION = new EstadoProducto("EN_INSTALACION", "En instalación");
    public static final EstadoProducto ENTREGADO = new EstadoProducto("ENTREGADO", "Entregado");

    private String codigo;
    private String etiqueta;

    private EstadoProducto(String codigo, String etiqueta) {
        this.codigo = codigo;
        this.etiqueta = etiqueta;
    }

    public EstadoProducto siguiente() {
        if (this == EN_BODEGA) {
            return RESERVADO;
        }
        if (this == RESERVADO) {
            return EN_INSTALACION;
        }
        if (this == EN_INSTALACION) {
            return ENTREGADO;
        }
        throw new IllegalArgumentException("El producto ya fue entregado.");
    }

    public String getCodigo() {
        return codigo;
    }

    public static EstadoProducto[] listar() {
        return new EstadoProducto[] {EN_BODEGA, RESERVADO, EN_INSTALACION, ENTREGADO};
    }

    public static EstadoProducto buscar(String codigo) {
        for (EstadoProducto elemento : listar()) {
            if (elemento.getCodigo().equals(codigo)) {
                return elemento;
            }
        }
        throw new IllegalArgumentException("Código desconocido: " + codigo);
    }

    @Override
    public String toString() { return etiqueta; }
}
