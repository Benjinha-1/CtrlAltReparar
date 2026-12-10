package cl.duoc.ctrlaltreparar.model;

import java.util.List;

public class FuentePoder extends Producto implements Instalable {
    private final int potenciaW;
    private final String certificacion;
    private final boolean modular;

    public FuentePoder(DatosProducto comunes, List<String> datos) {
        super(comunes, TipoProducto.FP);
        validarCantidad(datos);
        potenciaW = entero(datos.get(0), 350, 1200, "La potencia");
        certificacion = opcion(datos, 1);
        modular = opcion(datos, 2).equals("Sí");
    }

    public int getPotenciaW() { return potenciaW; }
    public String getCertificacion() { return certificacion; }
    public boolean isModular() { return modular; }

    @Override
    public List<String> getDatosEspecificos() {
        return List.of(String.valueOf(potenciaW), certificacion, modular ? "Sí" : "No");
    }

    @Override
    public long calcularPrecioFinal() {
        long total = (long) getPrecio() + 12000;
        if (modular) {
            total += 4000;
        }
        return total;
    }

    @Override
    public int getTiempoInstalacionMin() {
        return 45;
    }
}
