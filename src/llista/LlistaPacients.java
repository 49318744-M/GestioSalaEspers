package llista;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import excepcions.FormatFitxer;
import excepcions.PacientNoTrobat;
import excepcions.SalaPlena;
import model.Especialitat;
import model.Pacient;
import model.PacientAltres;
import model.PacientCardiologia;
import model.PacientGinecologia;
import model.PacientTraumatologia;

/**
 * Llista de pacients de la sala d'espera d'urgències, implementada amb una
 * taula. El primer element és sempre a la posició 0 i no hi ha caselles buides
 * entre dues de plenes: nElem indica quin tros de la taula està ple.
 *
 * <p>Els pacients es guarden en ordre d'arribada. Quan se'n treu un, la resta es
 * desplacen una posició cap a l'esquerra.</p>
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class LlistaPacients {

    /** Nombre de pacients que hi ha a la llista. */
    private int nElem;
    /** Taula on es guarden els pacients. */
    private Pacient[] llista;
    /** Codi que s'assignarà al pròxim pacient que arribi. */
    private int seguentCodi;

    /**
     * Constructor. Crea una sala d'espera buida.
     *
     * @param mida nombre màxim de pacients que hi caben
     */
    public LlistaPacients(int mida) {
        llista = new Pacient[mida];
        nElem = 0;
        seguentCodi = 1;
    }

    /**
     * Afegeix un pacient a la primera posició lliure i li assigna un codi únic.
     * A la llista se'n guarda una còpia.
     *
     * @param p pacient que arriba al mostrador
     * @return el codi assignat al pacient
     * @throws SalaPlena si la sala ja és plena
     */
    public int afegir(Pacient p) throws SalaPlena {
        if (nElem < llista.length) {
            p.setCodi(seguentCodi);
            seguentCodi++;
            llista[nElem] = p.copia();
            nElem++;
        }
        else throw new SalaPlena(llista.length);
        return (p.getCodi());
    }

    /**
     * Consulta el pacient d'una certa posició.
     *
     * @param i posició
     * @return una còpia del pacient, o null si la posició no és vàlida
     */
    public Pacient consultar(int i) {
        if ((i >= 0) && (i < nElem)) return (llista[i].copia());
        else return (null);
    }

    /**
     * Elimina el pacient d'una certa posició desplaçant la resta cap a l'esquerra.
     *
     * @param pos posició del pacient
     * @return el pacient eliminat, o null si la posició no és vàlida
     */
    public Pacient eliminar(int pos) {
        Pacient p = null;
        if ((pos >= 0) && (pos < nElem)) {
            p = llista[pos];
            for (int i = pos; i < nElem - 1; i++) llista[i] = llista[i + 1];
            nElem--;
            llista[nElem] = null;
        }
        return (p);
    }

    /**
     * Consulta la posició del pacient amb un cert codi.
     *
     * @param codi codi del pacient
     * @return la posició, o -1 si no hi és
     */
    public int posicio(int codi) {
        int i, pos;
        boolean trobat;
        i = 0;
        pos = -1;
        trobat = false;
        while ((!trobat) && (i < nElem)) {
            if (llista[i].getCodi() == codi) {
                trobat = true;
                pos = i;
            }
            i++;
        }
        return (pos);
    }

    /**
     * @return el nombre de pacients de la sala
     */
    public int numElem() {
        return (nElem);
    }

    /**
     * @return el nombre màxim de pacients que hi caben
     */
    public int capacitat() {
        return (llista.length);
    }

    /**
     * @return true si la sala és buida
     */
    public boolean esBuida() {
        return (nElem == 0);
    }

    /**
     * @return true si la sala és plena
     */
    public boolean esPlena() {
        return (nElem == llista.length);
    }

    /**
     * Buida la llista.
     */
    public void buidar() {
        for (int i = 0; i < nElem; i++) llista[i] = null;
        nElem = 0;
    }

    /**
     * Fa el cribratge d'un pacient: li calcula i assigna el grau d'urgència.
     *
     * @param codi codi del pacient
     * @return el grau d'urgència assignat
     * @throws PacientNoTrobat si no hi ha cap pacient amb aquest codi
     */
    public double assignarGrau(int codi) throws PacientNoTrobat {
        int pos = posicio(codi);
        if (pos == -1) throw new PacientNoTrobat(codi);
        return (llista[pos].assignarGrauUrgencia());
    }

    /**
     * Fa el cribratge de tots els pacients que encara no tenen grau assignat.
     *
     * @return el nombre de pacients als quals s'ha assignat el grau
     */
    public int assignarGrauPendents() {
        int n = 0;
        for (int i = 0; i < nElem; i++) {
            if (!llista[i].teGrauAssignat()) {
                llista[i].assignarGrauUrgencia();
                n++;
            }
        }
        return (n);
    }

    /**
     * Suma punts al grau d'urgència de tots els pacients que ja tenen grau
     * assignat (simula el pas del temps).
     *
     * @param punts punts a sumar
     */
    public void incrementarGrauTots(double punts) {
        for (int i = 0; i < nElem; i++) llista[i].incrementarGrau(punts);
    }

    /**
     * Treu de la llista el pacient amb el grau d'urgència més alt, perquè passa
     * a tractament. Només es tenen en compte els pacients amb grau assignat. Si
     * n'hi ha dos amb el mateix grau, surt el que va arribar abans.
     *
     * @return el pacient tret, o null si no n'hi ha cap amb grau assignat
     */
    public Pacient treureMesUrgent() {
        int posMax = -1;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].teGrauAssignat()) {
                if ((posMax == -1) || (llista[i].getGrauUrgencia() > llista[posMax].getGrauUrgencia())) {
                    posMax = i;
                }
            }
        }
        return (eliminar(posMax));
    }

    /**
     * Compta quants pacients hi ha d'una especialitat.
     *
     * @param e especialitat
     * @return el nombre de pacients d'aquesta especialitat
     */
    public int comptarPerEspecialitat(Especialitat e) {
        int n = 0;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].getEspecialitat() == e) n++;
        }
        return (n);
    }

    /**
     * Busca el grau d'urgència més alt entre els pacients d'una especialitat
     * que ja tenen grau assignat.
     *
     * @param e especialitat
     * @return el grau més alt, o Pacient.SENSE_GRAU si no n'hi ha cap
     */
    public double grauMesAlt(Especialitat e) {
        double max = Pacient.SENSE_GRAU;
        for (int i = 0; i < nElem; i++) {
            if ((llista[i].getEspecialitat() == e) && (llista[i].getGrauUrgencia() > max)) {
                max = llista[i].getGrauUrgencia();
            }
        }
        return (max);
    }

    /**
     * @return el nombre de pacients amb al·lèrgia a algun medicament
     */
    public int comptarAmbAlergia() {
        int n = 0;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].teAlergia()) n++;
        }
        return (n);
    }

    /**
     * @return el nombre de dones de part amb diabetis gestacional
     */
    public int comptarDiabetisGestacional() {
        int n = 0;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].teDiabetisGestacional()) n++;
        }
        return (n);
    }

    /**
     * Compta quants pacients de cardiologia porten més de x minuts des de
     * l'inici dels símptomes.
     *
     * @param minuts límit de minuts (estrictament més gran)
     * @return el nombre de pacients de cardiologia que el superen
     */
    public int comptarCardiologiaMesDe(int minuts) {
        int n = 0;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].superaMinutsSimptomes(minuts)) n++;
        }
        return (n);
    }

    /**
     * Guarda tota la sala en un fitxer serialitzat: primer el pròxim codi i el
     * nombre de pacients, i després cada pacient.
     *
     * @param nomFitxer nom del fitxer
     * @throws IOException si hi ha algun problema en escriure
     */
    public void guardarSala(String nomFitxer) throws IOException {
        ObjectOutputStream outputFile = new ObjectOutputStream(new FileOutputStream(nomFitxer));
        outputFile.writeInt(seguentCodi);
        outputFile.writeInt(nElem);
        for (int i = 0; i < nElem; i++) {
            outputFile.writeObject(llista[i]);
        }
        outputFile.close();
    }

    /**
     * Recupera la sala guardada en un fitxer serialitzat. Els pacients que hi
     * havia a la llista se substitueixen pels del fitxer. Si el fitxer no
     * existeix, la llista no canvia.
     *
     * @param nomFitxer nom del fitxer
     * @throws FileNotFoundException  si el fitxer no existeix
     * @throws IOException            si hi ha algun problema en llegir
     * @throws ClassNotFoundException si el fitxer conté objectes d'una classe desconeguda
     */
    public void recuperarSala(String nomFitxer)
            throws FileNotFoundException, IOException, ClassNotFoundException {
        ObjectInputStream inputFile = new ObjectInputStream(new FileInputStream(nomFitxer));
        int codi, n;
        try {
            codi = inputFile.readInt();
            n = inputFile.readInt();
            buidar();
            for (int i = 0; i < n; i++) {
                llista[i] = (Pacient) inputFile.readObject();
                nElem++;
            }
            seguentCodi = codi;
        } finally {
            inputFile.close();
        }
    }

    /**
     * Llegeix pacients d'un fitxer de text i els afegeix a la sala. Cada línia
     * és un pacient amb els camps separats per ';' (les línies buides o que
     * comencen per '#' s'ignoren):
     * <pre>
     * GINECOLOGIA;nom;edat;alergia(S/N);primerFill(S/N);diabetisGestacional(S/N)
     * TRAUMATOLOGIA;nom;edat;alergia(S/N);zonaLesio
     * CARDIOLOGIA;nom;edat;alergia(S/N);minutsSimptomes
     * ALTRES;nom;edat;alergia(S/N);descripcio
     * </pre>
     * Si una línia és incorrecta o la sala s'omple, s'atura la lectura; els
     * pacients llegits fins aquell moment queden afegits.
     *
     * @param nomFitxer nom del fitxer
     * @return el nombre de pacients afegits
     * @throws FileNotFoundException si el fitxer no existeix
     * @throws IOException           si hi ha algun problema en llegir
     * @throws FormatFitxer          si alguna línia no té el format correcte
     * @throws SalaPlena             si la sala s'omple abans d'acabar el fitxer
     */
    public int carregarPacientsText(String nomFitxer)
            throws FileNotFoundException, IOException, FormatFitxer, SalaPlena {
        BufferedReader f = new BufferedReader(new FileReader(nomFitxer));
        int afegits = 0;
        int numLinia = 0;
        String frase;
        try {
            frase = f.readLine();
            while (frase != null) {
                numLinia++;
                frase = frase.trim();
                if ((frase.length() > 0) && (!frase.startsWith("#"))) {
                    afegir(crearPacient(frase, numLinia));
                    afegits++;
                }
                frase = f.readLine();
            }
        } finally {
            f.close();
        }
        return (afegits);
    }

    /**
     * Crea un pacient a partir d'una línia del fitxer de text.
     *
     * @param frase    línia del fitxer
     * @param numLinia número de línia, per als missatges d'error
     * @return el pacient creat
     * @throws FormatFitxer si la línia no té el format correcte
     */
    private Pacient crearPacient(String frase, int numLinia) throws FormatFitxer {
        String[] trossos = frase.split(";");
        Especialitat e;
        String nom;
        int edat;
        boolean alergia;
        Pacient p;

        if (trossos.length < 5) throw new FormatFitxer(numLinia, "falten camps");
        try {
            e = Especialitat.valueOf(trossos[0].trim().toUpperCase());
            nom = trossos[1].trim();
            edat = Integer.parseInt(trossos[2].trim());
        } catch (NumberFormatException ex) {
            throw new FormatFitxer(numLinia, "l'edat ha de ser un número");
        } catch (IllegalArgumentException ex) {
            throw new FormatFitxer(numLinia, "l'especialitat " + trossos[0] + " no existeix");
        }
        if (nom.length() == 0) throw new FormatFitxer(numLinia, "el nom no pot ser buit");
        if (edat < 0) throw new FormatFitxer(numLinia, "l'edat no pot ser negativa");
        alergia = llegirSiNo(trossos[3], numLinia);

        switch (e) {
            case GINECOLOGIA:
                if (trossos.length < 6) throw new FormatFitxer(numLinia, "falten camps de ginecologia");
                p = new PacientGinecologia(nom, edat, alergia,
                        llegirSiNo(trossos[4], numLinia), llegirSiNo(trossos[5], numLinia));
                break;
            case TRAUMATOLOGIA:
                p = new PacientTraumatologia(nom, edat, alergia, trossos[4].trim());
                break;
            case CARDIOLOGIA:
                int minuts;
                try {
                    minuts = Integer.parseInt(trossos[4].trim());
                } catch (NumberFormatException ex) {
                    throw new FormatFitxer(numLinia, "els minuts han de ser un número");
                }
                if (minuts < 0) throw new FormatFitxer(numLinia, "els minuts no poden ser negatius");
                p = new PacientCardiologia(nom, edat, alergia, minuts);
                break;
            default:
                p = new PacientAltres(nom, edat, alergia, trossos[4].trim());
        }
        return (p);
    }

    /**
     * Converteix un camp S/N del fitxer en un booleà.
     *
     * @param camp     text del camp
     * @param numLinia número de línia, per als missatges d'error
     * @return true si el camp és S, false si és N
     * @throws FormatFitxer si el camp no és S ni N
     */
    private boolean llegirSiNo(String camp, int numLinia) throws FormatFitxer {
        String valor = camp.trim().toUpperCase();
        if (valor.equals("S")) return (true);
        else if (valor.equals("N")) return (false);
        else throw new FormatFitxer(numLinia, "s'esperava S o N i hi ha \"" + camp + "\"");
    }

    /**
     * @return la llista de tots els pacients, un per línia
     */
    public String toString() {
        String s = "";
        for (int i = 0; i < nElem; i++) s = s + llista[i] + "\n";
        return (s);
    }
}
