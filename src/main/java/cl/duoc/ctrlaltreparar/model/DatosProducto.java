package cl.duoc.ctrlaltreparar.model;

import java.util.List;

public class DatosProducto {
    private String codigo;
    private String marca;
    private int precio;
    private int garantiaMeses;
    private Proveedor proveedor;

    public static final List<String> MARCAS = List.of("Kingston", "Corsair", "Samsung", "WD",
            "Arctic", "Cooler Master", "Thermaltake", "Genérica");
    public static final List<Integer> GARANTIAS = List.of(0, 3, 6, 12, 24);

    public DatosProducto(String codigo, String marca, int precio, int garantiaMeses, Proveedor proveedor) {
        if (codigo == null || !codigo.matches("[A-Z]{2}-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato AA-0000.");
        }
        if (marca == null || !MARCAS.contains(marca)) {
            throw new IllegalArgumentException("Seleccione una marca.");
        }
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser un entero mayor a cero.");
        }
        if (!GARANTIAS.contains(garantiaMeses)) {
            throw new IllegalArgumentException("Seleccione una garantía válida.");
        }
        if (proveedor == null) {
            throw new IllegalArgumentException("Seleccione un proveedor.");
        }
        this.codigo = codigo;
        this.marca = marca;
        this.precio = precio;
        this.garantiaMeses = garantiaMeses;
        this.proveedor = proveedor;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public int getPrecio() {
        return precio;
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

}
