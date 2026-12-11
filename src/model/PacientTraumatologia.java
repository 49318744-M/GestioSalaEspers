package model;

/**
 * Pacient de traumatologia. Es guarda la zona del cos on té la lesió.
 * No suma punts extra d'urgència.
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class PacientTraumatologia extends Pacient {

    static final long serialVersionUID = 1;

    /** Zona del cos on té la lesió (per exemple "braç esquerre"). */
    private String zonaLesio;

    /**
     * Constructor.
     *
     * @param nom       nom del pacient
     * @param edat      edat en anys
     * @param alergia   true si té al·lèrgia a algun medicament
     * @param zonaLesio zona del cos on té la lesió
     */
    public PacientTraumatologia(String nom, int edat, boolean alergia, String zonaLesio) {
        super(nom, edat, alergia);
        this.zonaLesio = zonaLesio;
    }

    public String getZonaLesio() {
        return (zonaLesio);
    }

    public Especialitat getEspecialitat() {
        return (Especialitat.TRAUMATOLOGIA);
    }

    public Pacient copia() {
        PacientTraumatologia p = new PacientTraumatologia(nom, edat, alergia, zonaLesio);
        p.codi = codi;
        p.grauUrgencia = grauUrgencia;
        return (p);
    }

    public String toString() {
        return (super.toString() + ", zona de la lesió: " + zonaLesio);
    }
}
