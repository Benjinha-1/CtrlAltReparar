package cl.duoc.ctrlaltreparar.model;

import java.util.List;

public abstract class Producto {
    private final DatosProducto datos;
    private final TipoProducto tipo;

    protected Producto(DatosProducto datos, TipoProducto tipo) {
        if (!datos.getCodigo().startsWith(tipo.getCodigo() + "-")) {
            throw new IllegalArgumentException("El código del tipo seleccionado debe empezar con " + tipo.getCodigo() + "-.");
        }
        this.datos = datos;
        this.tipo = tipo;
    }

    public String getCodigo() { return datos.getCodigo(); }
    public String getMarca() { return datos.getMarca(); }
    public int getPrecio() { return datos.getPrecio(); }
    public int getGarantiaMeses() { return datos.getGarantiaMeses(); }
    public Proveedor getProveedor() { return datos.getProveedor(); }
    public TipoProducto getTipo() { return tipo; }

    public abstract List<String> getDatosEspecificos();
    public abstract long calcularPrecioFinal();

    protected void validarCantidad(List<String> valores) {
        if (valores == null || valores.size() != tipo.getCampos().size()) {
            throw new IllegalArgumentException("Complete los datos del tipo de producto.");
        }
    }

    protected String opcion(List<String> valores, int indice) {
        TipoProducto.Campo campo = tipo.getCampos().get(indice);
        String valor = valores.get(indice);
        if (valor == null || !campo.getOpciones().contains(valor)) {
            throw new IllegalArgumentException("Seleccione una opción para " + campo.getEtiqueta() + ".");
        }
        return valor;
    }

    protected static int entero(String valor, int minimo, int maximo, String etiqueta) {
        try {
            int numero = Integer.parseInt(valor.strip());
            if (numero >= minimo && numero <= maximo) {
                return numero;
            }
        } catch (NumberFormatException ignored) {
            // Se informa el rango válido también cuando el valor no es un entero.
        }
        throw errorRango(minimo, maximo, etiqueta);
    }

    protected static double decimal(String valor, int minimo, int maximo, String etiqueta) {
        try {
            double numero = Double.parseDouble(valor.strip().replace(',', '.'));
            if (numero >= minimo && numero <= maximo) {
                return numero;
            }
        } catch (NumberFormatException ignored) {
            // Se informa el rango válido también cuando el valor no es un decimal.
        }
        throw errorRango(minimo, maximo, etiqueta);
    }

    private static IllegalArgumentException errorRango(int minimo, int maximo, String etiqueta) {
        return new IllegalArgumentException(etiqueta + " debe estar entre " + minimo + " y " + maximo + ".");
    }
}
