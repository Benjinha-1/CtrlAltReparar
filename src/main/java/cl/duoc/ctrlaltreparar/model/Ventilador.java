package cl.duoc.ctrlaltreparar.model;

import java.util.List;

public class Ventilador extends Producto implements Instalable {
    private final int tamanoMM;
    private final int rpm;
    private final boolean iluminacionRGB;

    public Ventilador(DatosProducto comunes, List<String> datos) {
        super(comunes, TipoProducto.VT);
        validarCantidad(datos);
        tamanoMM = Integer.parseInt(opcion(datos, 0));
        rpm = entero(datos.get(1), 500, 2500, "Las RPM");
        iluminacionRGB = opcion(datos, 2).equals("Sí");
    }

    public int getTamanoMM() { return tamanoMM; }
    public int getRpm() { return rpm; }
    public boolean isIluminacionRGB() { return iluminacionRGB; }

    @Override
    public List<String> getDatosEspecificos() {
        return List.of(String.valueOf(tamanoMM), String.valueOf(rpm), iluminacionRGB ? "Sí" : "No");
    }

    @Override
    public long calcularPrecioFinal() {
        long total = (long) getPrecio() + 3000;
        if (iluminacionRGB) {
            total += 1500;
        }
        return total;
    }

    @Override
    public int getTiempoInstalacionMin() {
        return 15;
    }
}
