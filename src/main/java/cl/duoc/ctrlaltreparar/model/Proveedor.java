package cl.duoc.ctrlaltreparar.model;

public class Proveedor {
    private String rut;
    private String empresa;
    private String telefono;
    private String correo;

    public Proveedor(String rut, String empresa, String telefono, String correo) {
        if (rut == null || !rut.matches("[0-9]{8}-[0-9Kk]")) {
            throw new IllegalArgumentException("Ingrese un RUT ficticio en formato 12345678-9.");
        }
        rut = rut.toUpperCase(java.util.Locale.ROOT);
        if (empresa == null || empresa.isBlank() || empresa.length() > 120) {
            throw new IllegalArgumentException("Ingrese el nombre de la empresa (hasta 120 caracteres).");
        }
        empresa = empresa.strip();
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        if (correo == null || correo.length() > 254 ||
                !correo.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+")) {
            throw new IllegalArgumentException("Ingrese un correo electrónico válido.");
        }
        this.rut = rut;
        this.empresa = empresa;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String getRut() {
        return rut;
    }

    public String getEmpresa() {
        return empresa;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }


    @Override
    public boolean equals(Object otro) {
        if (!(otro instanceof Proveedor)) {
            return false;
        }
        Proveedor proveedor = (Proveedor) otro;
        return rut.equals(proveedor.getRut());
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }

    @Override
    public String toString() { return empresa + " (" + rut + ")"; }
}
