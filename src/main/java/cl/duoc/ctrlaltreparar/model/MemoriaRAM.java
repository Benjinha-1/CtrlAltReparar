package cl.duoc.ctrlaltreparar.model;

import java.util.List;

public class MemoriaRAM extends Producto implements Instalable {
    private final int capacidadGB;
    private final String tecnologia;
    private final int velocidadMHz;
    private final String formato;

    public MemoriaRAM(DatosProducto comunes, List<String> datos) {
        super(comunes, TipoProducto.RM);
        validarCantidad(datos);
        capacidadGB = Integer.parseInt(opcion(datos, 0));
        tecnologia = opcion(datos, 1);
        velocidadMHz = entero(datos.get(2), 1333, 6400, "La velocidad");
        formato = opcion(datos, 3);
    }

    public int getCapacidadGB() { return capacidadGB; }
    public String getTecnologia() { return tecnologia; }
    public int getVelocidadMHz() { return velocidadMHz; }
    public String getFormato() { return formato; }

    @Override
    public List<String> getDatosEspecificos() {
        return List.of(String.valueOf(capacidadGB), tecnologia, String.valueOf(velocidadMHz), formato);
    }

    @Override
    public long calcularPrecioFinal() {
        long total = (long) getPrecio() + 5000;
        if (formato.equals("SO-DIMM")) {
            total += 2000;
        }
        return total;
    }

    @Override
    public int getTiempoInstalacionMin() {
        return 10;
    }
}
