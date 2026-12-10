package cl.duoc.ctrlaltreparar.model;

import java.util.List;

public class PastaTermica extends Producto {
    private final int gramos;
    private final double conductividad;
    private final String tipo;

    public PastaTermica(DatosProducto comunes, List<String> datos) {
        super(comunes, TipoProducto.PT);
        validarCantidad(datos);
        gramos = entero(datos.get(0), 1, 30, "Los gramos");
        conductividad = decimal(datos.get(1), 1, 14, "La conductividad");
        tipo = opcion(datos, 2);
    }

    public int getGramos() { return gramos; }
    public double getConductividad() { return conductividad; }
    public String getTipoPasta() { return tipo; }

    @Override
    public List<String> getDatosEspecificos() {
        return List.of(String.valueOf(gramos), String.valueOf(conductividad), tipo);
    }

    @Override
    public long calcularPrecioFinal() {
        long total = (long) getPrecio() + 2000;
        if (tipo.equals("Metal líquido")) {
            total += 3000;
        }
        return total;
    }
}
