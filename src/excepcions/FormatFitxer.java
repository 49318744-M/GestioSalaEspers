package excepcions;

/**
 * Excepció que es llança quan una línia del fitxer de text de pacients no té
 * el format esperat.
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class FormatFitxer extends Exception {

    static final long serialVersionUID = 1;

    /**
     * Constructor.
     *
     * @param numLinia número de línia del fitxer (començant per 1)
     * @param motiu    explicació de l'error
     */
    public FormatFitxer(int numLinia, String motiu) {
        super("Error de format a la línia " + numLinia + ": " + motiu);
    }
}
