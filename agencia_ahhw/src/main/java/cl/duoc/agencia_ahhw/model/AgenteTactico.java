package cl.duoc.agencia_ahhw.model;

import java.util.List;

/**
 * Agente táctico de la Agencia A.A.H.W. (infiltración, asalto o francotirador).
 * Costo de despliegue: base de $15.000, más $2.000 por cada nivel de peligro,
 * más $5.000 si su especialidad es Francotirador.
 */
public class AgenteTactico extends MercenarioNevada {

    public static final String TIPO = "Agente Táctico";
    public static final List<String> ESPECIALIDADES = List.of("Infiltracion", "Asalto", "Francotirador");
    public static final int MISIONES_MINIMO = 0;
    public static final int MISIONES_MAXIMO = 150;

    private static final double COSTO_BASE = 15000;
    private static final double COSTO_POR_PELIGRO = 2000;
    private static final double RECARGO_FRANCOTIRADOR = 5000;

    private String especialidad;
    private int misionesCompletadas;

    public AgenteTactico(String alias, String sectorDespliegue, int nivelPeligro,
                         String especialidad, int misionesCompletadas) {
        super(alias, sectorDespliegue, nivelPeligro);
        setEspecialidad(especialidad);
        setMisionesCompletadas(misionesCompletadas);
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        if (especialidad == null || !ESPECIALIDADES.contains(especialidad.trim())) {
            throw new IllegalArgumentException("La especialidad debe ser: " + String.join(", ", ESPECIALIDADES) + ".");
        }
        this.especialidad = especialidad.trim();
    }

    public int getMisionesCompletadas() {
        return misionesCompletadas;
    }

    public void setMisionesCompletadas(int misionesCompletadas) {
        if (misionesCompletadas < MISIONES_MINIMO || misionesCompletadas > MISIONES_MAXIMO) {
            throw new IllegalArgumentException("Las misiones completadas deben estar entre "
                    + MISIONES_MINIMO + " y " + MISIONES_MAXIMO + ".");
        }
        this.misionesCompletadas = misionesCompletadas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoDespliegue() {
        double costo = COSTO_BASE + COSTO_POR_PELIGRO * getNivelPeligro();
        if ("Francotirador".equals(especialidad)) {
            costo += RECARGO_FRANCOTIRADOR;
        }
        return costo;
    }
}