package model;

/**
 * Pacient de ginecologia: una dona que està de part.
 * Suma 0.3 punts si és el primer fill i 0.5 si té diabetis gestacional.
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class PacientGinecologia extends Pacient {

    static final long serialVersionUID = 1;

    /** true si és el primer fill. */
    private boolean primerFill;
    /** true si té diabetis gestacional. */
    private boolean diabetisGestacional;

    /**
     * Constructor.
     *
     * @param nom                 nom de la pacient
     * @param edat                edat en anys
     * @param alergia             true si té al·lèrgia a algun medicament
     * @param primerFill          true si és el primer fill
     * @param diabetisGestacional true si té diabetis gestacional
     */
    public PacientGinecologia(String nom, int edat, boolean alergia,
                              boolean primerFill, boolean diabetisGestacional) {
        super(nom, edat, alergia);
        this.primerFill = primerFill;
        this.diabetisGestacional = diabetisGestacional;
    }

    public boolean esPrimerFill() {
        return (primerFill);
    }

    /**
     * Grau base de l'edat + 0.3 si és el primer fill + 0.5 si té diabetis gestacional.
     *
     * @return el grau d'urgència calculat
     */
    public double calcularGrauUrgencia() {
        double grau = super.calcularGrauUrgencia();
        if (primerFill) grau = grau + 0.3;
        if (diabetisGestacional) grau = grau + 0.5;
        return (grau);
    }

    /**
     * @return true si té diabetis gestacional
     */
    public boolean teDiabetisGestacional() {
        return (diabetisGestacional);
    }

    public Especialitat getEspecialitat() {
        return (Especialitat.GINECOLOGIA);
    }

    public Pacient copia() {
        PacientGinecologia p = new PacientGinecologia(nom, edat, alergia, primerFill, diabetisGestacional);
        p.codi = codi;
        p.grauUrgencia = grauUrgencia;
        return (p);
    }

    public String toString() {
        return (super.toString() + ", primer fill: " + (primerFill ? "sí" : "no")
                + ", diabetis gestacional: " + (diabetisGestacional ? "sí" : "no"));
    }
}
