package cl.duoc.ctrlaltreparar.model;

import java.util.List;

public class DiscoSSD extends Producto implements Instalable {
    private final int capacidadGB;
    private final String interfaz;
    private final int velocidadLecturaMBs;

    public DiscoSSD(DatosProducto comunes, List<String> datos) {
        super(comunes, TipoProducto.SD);
        validarCantidad(datos);
        capacidadGB = Integer.parseInt(opcion(datos, 0));
        interfaz = opcion(datos, 1);
        velocidadLecturaMBs = entero(datos.get(2), 400, 7000, "La velocidad de lectura");
    }

    public int getCapacidadGB() { return capacidadGB; }
    public String getInterfaz() { return interfaz; }
    public int getVelocidadLecturaMBs() { return velocidadLecturaMBs; }

    @Override
    public List<String> getDatosEspecificos() {
        return List.of(String.valueOf(capacidadGB), interfaz, String.valueOf(velocidadLecturaMBs));
    }

    @Override
    public long calcularPrecioFinal() {
        long total = (long) getPrecio() + 10000;
        if (interfaz.equals("M.2 NVMe")) {
            total += 2000;
        }
        return total;
    }

    @Override
    public int getTiempoInstalacionMin() {
        return 30;
    }
}
