package model;

/**
 * Pacient de la categoria "altres". Es guarda una breu explicació del que li
 * passa. No suma punts extra d'urgència.
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class PacientAltres extends Pacient {

    static final long serialVersionUID = 1;

    /** Breu explicació que ha donat el pacient. */
    private String descripcio;

    /**
     * Constructor.
     *
     * @param nom        nom del pacient
     * @param edat       edat en anys
     * @param alergia    true si té al·lèrgia a algun medicament
     * @param descripcio breu explicació del motiu de consulta
     */
    public PacientAltres(String nom, int edat, boolean alergia, String descripcio) {
        super(nom, edat, alergia);
        this.descripcio = descripcio;
    }

    public String getDescripcio() {
        return (descripcio);
    }

    public Especialitat getEspecialitat() {
        return (Especialitat.ALTRES);
    }

    public Pacient copia() {
        PacientAltres p = new PacientAltres(nom, edat, alergia, descripcio);
        p.codi = codi;
        p.grauUrgencia = grauUrgencia;
        return (p);
    }

    public String toString() {
        return (super.toString() + ", descripció: " + descripcio);
    }
}
