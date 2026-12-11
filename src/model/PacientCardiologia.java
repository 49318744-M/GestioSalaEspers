package model;

/**
 * Pacient de cardiologia. Es guarden els minuts que han passat des de l'inici
 * dels símptomes. Suma 0.1 punts per cada 5 minuts complets.
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class PacientCardiologia extends Pacient {

    static final long serialVersionUID = 1;

    /** Minuts des de l'inici dels símptomes. */
    private int minutsSimptomes;

    /**
     * Constructor.
     *
     * @param nom             nom del pacient
     * @param edat            edat en anys
     * @param alergia         true si té al·lèrgia a algun medicament
     * @param minutsSimptomes minuts des de l'inici dels símptomes
     */
    public PacientCardiologia(String nom, int edat, boolean alergia, int minutsSimptomes) {
        super(nom, edat, alergia);
        this.minutsSimptomes = minutsSimptomes;
    }

    public int getMinutsSimptomes() {
        return (minutsSimptomes);
    }

    /**
     * Grau base de l'edat + 0.1 per cada 5 minuts complets (22 minuts donen 0.4).
     *
     * @return el grau d'urgència calculat
     */
    public double calcularGrauUrgencia() {
        return (super.calcularGrauUrgencia() + (minutsSimptomes / 5) * 0.1);
    }

    /**
     * @param minuts límit de minuts
     * @return true si fa més de x minuts (estrictament) que té símptomes
     */
    public boolean superaMinutsSimptomes(int minuts) {
        return (minutsSimptomes > minuts);
    }

    public Especialitat getEspecialitat() {
        return (Especialitat.CARDIOLOGIA);
    }

    public Pacient copia() {
        PacientCardiologia p = new PacientCardiologia(nom, edat, alergia, minutsSimptomes);
        p.codi = codi;
        p.grauUrgencia = grauUrgencia;
        return (p);
    }

    public String toString() {
        return (super.toString() + ", minuts des de l'inici dels símptomes: " + minutsSimptomes);
    }
}
