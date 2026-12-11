package excepcions;

/**
 * Excepció que es llança quan s'intenta afegir un pacient i la sala d'espera
 * ja ha arribat a la seva capacitat màxima.
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class SalaPlena extends Exception {

    static final long serialVersionUID = 1;

    /**
     * Constructor.
     *
     * @param capacitat nombre màxim de pacients que hi caben
     */
    public SalaPlena(int capacitat) {
        super("La sala d'espera és plena (capacitat màxima: " + capacitat + " pacients)");
    }
}
