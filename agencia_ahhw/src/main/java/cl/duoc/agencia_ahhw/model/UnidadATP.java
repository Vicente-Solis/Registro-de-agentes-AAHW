package cl.duoc.agencia_ahhw.model;

/**
 * Unidad ATP (soldado mejorado) con implantes biomecánicos.
 * Costo de despliegue: base de $35.000, más $6.000 por cada nivel de implante;
 * si el implante está activo, se suma un recargo del 20%.
 */
public class UnidadATP extends MercenarioNevada implements ActivacionImplante {

    public static final String TIPO = "Unidad ATP";
    public static final int IMPLANTE_MINIMO = 1;
    public static final int IMPLANTE_MAXIMO = 5;

    private static final double COSTO_BASE = 35000;
    private static final double COSTO_POR_IMPLANTE = 6000;
    private static final double RECARGO_IMPLANTE_ACTIVO = 0.20;

    private int nivelImplante;
    private boolean implanteActivo;

    public UnidadATP(String alias, String sectorDespliegue, int nivelPeligro,
                     int nivelImplante, boolean implanteActivo) {
        super(alias, sectorDespliegue, nivelPeligro);
        setNivelImplante(nivelImplante);
        this.implanteActivo = implanteActivo;
    }

    public int getNivelImplante() {
        return nivelImplante;
    }

    public void setNivelImplante(int nivelImplante) {
        if (nivelImplante < IMPLANTE_MINIMO || nivelImplante > IMPLANTE_MAXIMO) {
            throw new IllegalArgumentException("El nivel de implante debe estar entre "
                    + IMPLANTE_MINIMO + " y " + IMPLANTE_MAXIMO + ".");
        }
        this.nivelImplante = nivelImplante;
    }

    @Override
    public boolean isImplanteActivo() {
        return implanteActivo;
    }

    @Override
    public void setImplanteActivo(boolean implanteActivo) {
        this.implanteActivo = implanteActivo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoDespliegue() {
        double costo = COSTO_BASE + COSTO_POR_IMPLANTE * nivelImplante;
        if (implanteActivo) {
            costo += costo * RECARGO_IMPLANTE_ACTIVO;
        }
        return costo;
    }
}
