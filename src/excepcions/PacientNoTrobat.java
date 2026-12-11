package excepcions;

/**
 * Excepció que es llança quan es busca un pacient per codi i no és a la sala
 * d'espera.
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class PacientNoTrobat extends Exception {

    static final long serialVersionUID = 1;

    /**
     * Constructor.
     *
     * @param codi codi del pacient buscat
     */
    public PacientNoTrobat(int codi) {
        super("No hi ha cap pacient amb el codi " + codi + " a la sala d'espera");
    }
}
