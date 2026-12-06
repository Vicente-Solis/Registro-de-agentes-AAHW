package cl.duoc.agencia_ahhw.model;

public abstract class MercenarioNevada {

    public static final int PELIGRO_MINIMO = 1;
    public static final int PELIGRO_MAXIMO = 10;

    private int id;
    private String alias;
    private String sectorDespliegue;
    private int nivelPeligro;

    protected MercenarioNevada(String alias, String sectorDespliegue,int nivelPeligro)
    {
        setAlias(alias);
        setSectorDespliegue(sectorDespliegue);
        setNivelPeligro(nivelPeligro);
    }

    public int getId() {return id;}

    public void setId(int id) {
        if(id<0){
            throw new IllegalArgumentException("El Identificador no puede ser negativo");
        }
        this.id = id;
    }
    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        if (alias == null || alias.isBlank()) {
            throw new IllegalArgumentException("El alias no puede estar vacío.");
        }
        this.alias = alias.trim();
    }

    public String getSectorDespliegue() {
        return sectorDespliegue;
    }

    public void setSectorDespliegue(String sectorDespliegue) {
        if (sectorDespliegue == null || sectorDespliegue.isBlank()) {
            throw new IllegalArgumentException("El sector del despliegue no puede estar vacío.");
        }
        this.sectorDespliegue = sectorDespliegue.trim();
    }

    public int getNivelPeligro() {return nivelPeligro;}

    public void setNivelPeligro(int nivelPeligro) {
        if (nivelPeligro < PELIGRO_MINIMO || nivelPeligro > PELIGRO_MAXIMO) {
            throw new IllegalArgumentException("El nivel de peligro debe estar entre 1 y 10.");
        }
        this.nivelPeligro = nivelPeligro;
    }

    public abstract String getTipo();

    public abstract double calcularCostoDespliegue();


}
