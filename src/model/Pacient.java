package model;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;

/**
 * Classe abstracta que representa un pacient de la sala d'espera d'urgències.
 * Conté les dades comunes a tots els pacients (codi, nom, edat, al·lèrgia i
 * grau d'urgència). Cada especialitat és una subclasse que afegeix les seves
 * dades pròpies i complementa el càlcul del grau d'urgència.
 *
 * <p>El grau d'urgència no es calcula en crear el pacient, sinó més tard, en
 * el moment del cribratge. Mentre no s'ha assignat, val SENSE_GRAU.</p>
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public abstract class Pacient implements Serializable {

    static final long serialVersionUID = 1;

    /** Valor del grau d'urgència quan encara no s'ha fet el cribratge. */
    public static final double SENSE_GRAU = -1;
    /** Grau d'urgència màxim que pot tenir un pacient. */
    public static final double GRAU_MAXIM = 5;

    /** Codi identificador (el posa la llista quan s'afegeix el pacient). */
    protected int codi;
    /** Nom del pacient. */
    protected String nom;
    /** Edat en anys. */
    protected int edat;
    /** true si té al·lèrgia a algun medicament. */
    protected boolean alergia;
    /** Grau d'urgència entre 0 i 5, o SENSE_GRAU si encara no s'ha assignat. */
    protected double grauUrgencia;

    /**
     * Constructor. El pacient es crea sense codi i sense grau d'urgència.
     *
     * @param nom     nom del pacient
     * @param edat    edat en anys
     * @param alergia true si té al·lèrgia a algun medicament
     */
    public Pacient(String nom, int edat, boolean alergia) {
        this.nom = nom;
        this.edat = edat;
        this.alergia = alergia;
        codi = 0;
        grauUrgencia = SENSE_GRAU;
    }

    public int getCodi() {
        return (codi);
    }

    public void setCodi(int codi) {
        this.codi = codi;
    }

    public String getNom() {
        return (nom);
    }

    public int getEdat() {
        return (edat);
    }

    public boolean teAlergia() {
        return (alergia);
    }

    public double getGrauUrgencia() {
        return (grauUrgencia);
    }

    /**
     * Indica si al pacient ja se li ha fet el cribratge.
     *
     * @return true si té grau d'urgència assignat
     */
    public boolean teGrauAssignat() {
        return (grauUrgencia != SENSE_GRAU);
    }

    /**
     * Calcula el grau d'urgència base, que només depèn de l'edat (edat/20).
     * Les subclasses que tenen punts extra el sobreescriuen.
     *
     * @return el grau d'urgència calculat (no el desa)
     */
    public double calcularGrauUrgencia() {
        return (edat / 20.0);
    }

    /**
     * Fa el cribratge: calcula el grau d'urgència i el desa. Pel polimorfisme
     * s'executa el càlcul de la subclasse del pacient. El grau es limita a GRAU_MAXIM.
     *
     * @return el grau assignat
     */
    public double assignarGrauUrgencia() {
        grauUrgencia = Math.min(calcularGrauUrgencia(), GRAU_MAXIM);
        return (grauUrgencia);
    }

    /**
     * Suma punts al grau d'urgència (simula el pas del temps). Només afecta
     * pacients que ja tenen el grau assignat. El resultat no passa de GRAU_MAXIM.
     *
     * @param punts punts a sumar
     */
    public void incrementarGrau(double punts) {
        if (teGrauAssignat()) grauUrgencia = Math.min(grauUrgencia + punts, GRAU_MAXIM);
    }

    /**
     * Indica si el pacient té diabetis gestacional. Per defecte no; ho
     * sobreescriu PacientGinecologia.
     *
     * @return false
     */
    public boolean teDiabetisGestacional() {
        return (false);
    }

    /**
     * Indica si fa més de x minuts que el pacient té símptomes cardíacs. Per
     * defecte no; ho sobreescriu PacientCardiologia.
     *
     * @param minuts límit de minuts
     * @return false
     */
    public boolean superaMinutsSimptomes(int minuts) {
        return (false);
    }

    /**
     * Afegeix les dades del pacient al final d'un fitxer de text (si no existeix, es crea).
     *
     * @param nomFitxer nom del fitxer
     * @throws IOException si hi ha algun problema en escriure
     */
    public void guardarEnFitxer(String nomFitxer) throws IOException {
        BufferedWriter g = new BufferedWriter(new FileWriter(nomFitxer, true));
        g.write(toString());
        g.newLine();
        g.close();
    }

    /**
     * Indica a quina especialitat pertany el pacient.
     *
     * @return l'especialitat del pacient
     */
    public abstract Especialitat getEspecialitat();

    /**
     * Crea una còpia del pacient amb les mateixes dades (codi i grau inclosos).
     *
     * @return la còpia
     */
    public abstract Pacient copia();

    /**
     * Retorna les dades comunes del pacient.
     *
     * @return text amb codi, especialitat, nom, edat, al·lèrgia i grau
     */
    public String toString() {
        String grau;
        if (teGrauAssignat()) grau = String.format("%.2f", grauUrgencia);
        else grau = "pendent de cribratge";
        return ("[" + codi + "] " + getEspecialitat() + " - " + nom + ", " + edat + " anys"
                + ", al·lèrgia: " + (alergia ? "sí" : "no") + ", grau d'urgència: " + grau);
    }
}
