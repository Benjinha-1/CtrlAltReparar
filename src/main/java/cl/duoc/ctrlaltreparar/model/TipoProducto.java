package cl.duoc.ctrlaltreparar.model;

import java.util.List;

public class TipoProducto {
    public static final TipoProducto PT = new TipoProducto("PT", "Pasta térmica", 8,
            new Campo("Gramos (1–30)", List.of()),
            new Campo("Conductividad (W/mK)", List.of()),
            new Campo("Tipo de pasta", List.of("Silicona", "Metálica", "Cerámica", "Metal líquido")));
    public static final TipoProducto RM = new TipoProducto("RM", "Memoria RAM", 6,
            new Campo("Capacidad (GB)", List.of("4", "8", "16", "32", "64")),
            new Campo("Tecnología", List.of("DDR3", "DDR4", "DDR5")),
            new Campo("Velocidad (MHz)", List.of()),
            new Campo("Formato", List.of("DIMM", "SO-DIMM")));
    public static final TipoProducto SD = new TipoProducto("SD", "Disco SSD", 6,
            new Campo("Capacidad (GB)", List.of("120", "240", "480", "512", "1000", "2000")),
            new Campo("Interfaz", List.of("SATA", "M.2 NVMe")),
            new Campo("Lectura (MB/s)", List.of()));
    public static final TipoProducto FP = new TipoProducto("FP", "Fuente de poder", 4,
            new Campo("Potencia (W)", List.of()),
            new Campo("Certificación", List.of("Sin certificación", "80+ White", "80+ Bronze", "80+ Gold", "80+ Platinum")),
            new Campo("Modular", List.of("No", "Sí")));
    public static final TipoProducto VT = new TipoProducto("VT", "Ventilador", 10,
            new Campo("Tamaño (mm)", List.of("80", "92", "120", "140")),
            new Campo("RPM", List.of()),
            new Campo("Iluminación RGB", List.of("No", "Sí")));

    public static class Campo {
        private String etiqueta;
        private List<String> opciones;

        public Campo(String etiqueta, List<String> opciones) {
            this.etiqueta = etiqueta;
            this.opciones = opciones;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public List<String> getOpciones() {
            return opciones;
        }
    }

    private String codigo;
    private String etiqueta;
    private final int capacidad;
    private final List<Campo> campos;

    private TipoProducto(String codigo, String etiqueta, int capacidad, Campo... campos) {
        this.codigo = codigo;
        this.etiqueta = etiqueta;
        this.capacidad = capacidad;
        this.campos = List.of(campos);
    }

    public int getCapacidad() { return capacidad; }
    public List<Campo> getCampos() { return campos; }

    public Producto crear(DatosProducto comunes, List<String> datos) {
        if (this == PT) {
            return new PastaTermica(comunes, datos);
        }
        if (this == RM) {
            return new MemoriaRAM(comunes, datos);
        }
        if (this == SD) {
            return new DiscoSSD(comunes, datos);
        }
        if (this == FP) {
            return new FuentePoder(comunes, datos);
        }
        if (this == VT) {
            return new Ventilador(comunes, datos);
        }
        throw new IllegalArgumentException("Tipo de producto desconocido.");
    }

    public String getCodigo() {
        return codigo;
    }

    public static TipoProducto[] listar() {
        return new TipoProducto[] {PT, RM, SD, FP, VT};
    }

    public static TipoProducto buscar(String codigo) {
        for (TipoProducto elemento : listar()) {
            if (elemento.getCodigo().equals(codigo)) {
                return elemento;
            }
        }
        throw new IllegalArgumentException("Código desconocido: " + codigo);
    }

    @Override
    public String toString() { return etiqueta; }
}
