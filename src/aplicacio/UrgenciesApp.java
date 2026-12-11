package aplicacio;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

import excepcions.FormatFitxer;
import excepcions.PacientNoTrobat;
import excepcions.SalaPlena;
import llista.LlistaPacients;
import model.Especialitat;
import model.Pacient;
import model.PacientAltres;
import model.PacientCardiologia;
import model.PacientGinecologia;
import model.PacientTraumatologia;

/**
 * Programa principal de gestió de la sala d'espera d'urgències.
 * Només s'ocupa de l'entrada i sortida d'informació amb l'usuari (menú,
 * lectura de teclat i missatges); tota la lògica és a les altres classes.
 *
 * @author Rubén Rabasa
 * @author Adrià Figueras
 * @version 2.0
 */
public class UrgenciesApp {

    /** Capacitat de la sala d'espera. */
    public static final int CAPACITAT = 30;
    /** Fitxer de text amb pacients per fer proves. */
    public static final String FITXER_PACIENTS = "pacients.txt";
    /** Fitxer serialitzat on es guarda la sala. */
    public static final String FITXER_SALA = "sala.ser";
    /** Fitxer de text on s'anoten els pacients que passen a tractament. */
    public static final String FITXER_ATESOS = "pacients_atesos.txt";

    static Scanner teclat = new Scanner(System.in);

    /**
     * Mètode principal: mostra el menú fins que l'usuari tria sortir.
     *
     * @param args no s'utilitzen
     */
    public static void main(String[] args) {
        LlistaPacients sala = new LlistaPacients(CAPACITAT);
        int opcio;

        try {
            mostrarMenu();
            opcio = llegirEnter("Opció: ", 0, 9);
            while (opcio != 0) {
                switch (opcio) {
                    case 1: afegirPacient(sala); break;
                    case 2: assignarGrau(sala); break;
                    case 3: incrementarGrau(sala); break;
                    case 4: atendreMesUrgent(sala); break;
                    case 5: mostrarTots(sala); break;
                    case 6: carregarDeText(sala); break;
                    case 7: guardarSala(sala); break;
                    case 8: recuperarSala(sala); break;
                    case 9: consultes(sala); break;
                }
                mostrarMenu();
                opcio = llegirEnter("Opció: ", 0, 9);
            }
            System.out.println("Fins aviat!");
        } catch (NoSuchElementException ex) {
            // L'entrada estàndard s'ha tancat (per exemple, Ctrl+D)
            System.out.println("\nS'ha tancat l'entrada. Sortint del programa.");
        }
        teclat.close();
    }

    /**
     * Mostra les opcions del menú principal.
     */
    private static void mostrarMenu() {
        System.out.println("\n===== SALA D'ESPERA D'URGÈNCIES =====");
        System.out.println(" 1. Registrar un pacient nou");
        System.out.println(" 2. Assignar el grau d'urgència (cribratge)");
        System.out.println(" 3. Incrementar el grau d'urgència a tothom");
        System.out.println(" 4. Atendre el pacient més urgent");
        System.out.println(" 5. Mostrar tots els pacients");
        System.out.println(" 6. Carregar pacients des del fitxer de text");
        System.out.println(" 7. Guardar la sala (fitxer serialitzat)");
        System.out.println(" 8. Recuperar la sala (fitxer serialitzat)");
        System.out.println(" 9. Consultes");
        System.out.println(" 0. Sortir");
    }

    /**
     * F1: demana totes les dades d'un pacient nou per teclat i l'afegeix a la sala.
     *
     * @param sala sala d'espera
     */
    private static void afegirPacient(LlistaPacients sala) {
        Especialitat e;
        String nom;
        int edat;
        boolean alergia;
        Pacient p;

        if (sala.esPlena()) {
            // Avisem abans de demanar totes les dades
            System.out.println("La sala és plena: no es pot registrar cap pacient més.");
        }
        else {
            e = llegirEspecialitat();
            nom = llegirText("Nom: ");
            edat = llegirEnter("Edat: ", 0, 130);
            alergia = llegirSiNo("Té al·lèrgia a algun medicament? (S/N): ");
            switch (e) {
                case GINECOLOGIA:
                    boolean primerFill = llegirSiNo("És el primer fill? (S/N): ");
                    boolean diabetis = llegirSiNo("Té diabetis gestacional? (S/N): ");
                    p = new PacientGinecologia(nom, edat, alergia, primerFill, diabetis);
                    break;
                case TRAUMATOLOGIA:
                    p = new PacientTraumatologia(nom, edat, alergia, llegirText("Zona de la lesió: "));
                    break;
                case CARDIOLOGIA:
                    int minuts = llegirEnter("Minuts des de l'inici dels símptomes: ", 0, Integer.MAX_VALUE);
                    p = new PacientCardiologia(nom, edat, alergia, minuts);
                    break;
                default:
                    p = new PacientAltres(nom, edat, alergia, llegirText("Breu explicació: "));
            }
            try {
                int codi = sala.afegir(p);
                System.out.println("Pacient registrat amb el codi " + codi + ".");
            } catch (SalaPlena ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    /**
     * F2: assigna el grau d'urgència a un pacient (per codi) o a tots els pendents.
     *
     * @param sala sala d'espera
     */
    private static void assignarGrau(LlistaPacients sala) {
        int codi;
        if (sala.esBuida()) System.out.println("La sala és buida.");
        else {
            codi = llegirEnter("Codi del pacient (0 = tots els pendents): ", 0, Integer.MAX_VALUE);
            if (codi == 0) {
                System.out.println("S'ha assignat el grau a " + sala.assignarGrauPendents() + " pacient(s).");
            }
            else {
                try {
                    System.out.printf("Grau d'urgència assignat: %.2f%n", sala.assignarGrau(codi));
                } catch (PacientNoTrobat ex) {
                    System.out.println(ex.getMessage());
                }
            }
        }
    }

    /**
     * F3: suma uns punts al grau d'urgència de tots els pacients.
     *
     * @param sala sala d'espera
     */
    private static void incrementarGrau(LlistaPacients sala) {
        double punts = llegirDouble("Punts a sumar a tothom: ", 0, Pacient.GRAU_MAXIM);
        sala.incrementarGrauTots(punts);
        System.out.println("Grau incrementat als pacients amb cribratge fet.");
    }

    /**
     * F4: treu el pacient més urgent, el mostra i el guarda al fitxer d'atesos.
     *
     * @param sala sala d'espera
     */
    private static void atendreMesUrgent(LlistaPacients sala) {
        Pacient p = sala.treureMesUrgent();
        if (p == null) System.out.println("No hi ha cap pacient amb grau d'urgència assignat.");
        else {
            System.out.println("Passa a tractament: " + p);
            try {
                p.guardarEnFitxer(FITXER_ATESOS);
                System.out.println("Dades guardades a " + FITXER_ATESOS + ".");
            } catch (IOException ex) {
                System.out.println("No s'han pogut guardar les dades: " + ex.toString());
            }
        }
    }

    /**
     * F5: mostra totes les dades de tots els pacients.
     *
     * @param sala sala d'espera
     */
    private static void mostrarTots(LlistaPacients sala) {
        if (sala.esBuida()) System.out.println("La sala és buida.");
        else {
            System.out.println("Pacients a la sala (" + sala.numElem() + "/" + sala.capacitat() + "):");
            for (int i = 0; i < sala.numElem(); i++) {
                System.out.println("  " + sala.consultar(i));
            }
        }
    }

    /**
     * F6: carrega pacients des d'un fitxer de text.
     *
     * @param sala sala d'espera
     */
    private static void carregarDeText(LlistaPacients sala) {
        String nom;
        int abans = sala.numElem();
        System.out.print("Nom del fitxer [" + FITXER_PACIENTS + "]: ");
        nom = teclat.nextLine().trim();
        if (nom.length() == 0) nom = FITXER_PACIENTS;
        try {
            int n = sala.carregarPacientsText(nom);
            System.out.println("S'han carregat " + n + " pacient(s).");
        } catch (FileNotFoundException ex) {
            System.out.println("No s'ha trobat el fitxer " + nom + ".");
        } catch (IOException ex) {
            System.out.println("Error en llegir el fitxer: " + ex.toString());
        } catch (FormatFitxer ex) {
            System.out.println(ex.getMessage());
            System.out.println("S'han carregat " + (sala.numElem() - abans) + " pacient(s) abans de l'error.");
        } catch (SalaPlena ex) {
            System.out.println(ex.getMessage());
            System.out.println("S'han carregat " + (sala.numElem() - abans) + " pacient(s) abans de l'error.");
        }
    }

    /**
     * F7: guarda la sala sencera al fitxer serialitzat.
     *
     * @param sala sala d'espera
     */
    private static void guardarSala(LlistaPacients sala) {
        try {
            sala.guardarSala(FITXER_SALA);
            System.out.println("Sala guardada a " + FITXER_SALA + ".");
        } catch (IOException ex) {
            System.out.println("Error en l'arxiu de sortida: " + ex.toString());
        }
    }

    /**
     * F8: recupera la sala del fitxer serialitzat. Substitueix la sala actual.
     *
     * @param sala sala d'espera
     */
    private static void recuperarSala(LlistaPacients sala) {
        try {
            sala.recuperarSala(FITXER_SALA);
            System.out.println("Sala recuperada: " + sala.numElem() + " pacient(s).");
        } catch (FileNotFoundException ex) {
            System.out.println("No hi ha cap sala guardada (" + FITXER_SALA + ").");
        } catch (IOException ex) {
            System.out.println("Error en l'arxiu d'entrada: " + ex.toString());
        } catch (ClassNotFoundException ex) {
            System.out.println("Error, no es troba la classe Pacient: " + ex.toString());
        }
    }

    /**
     * F9: submenú de consultes sobre la sala.
     *
     * @param sala sala d'espera
     */
    private static void consultes(LlistaPacients sala) {
        Especialitat e;
        int opcio;

        System.out.println("\n--- CONSULTES ---");
        System.out.println(" 1. Pacients d'una especialitat");
        System.out.println(" 2. Grau d'urgència més alt d'una especialitat");
        System.out.println(" 3. Pacients amb al·lèrgies");
        System.out.println(" 4. Dones amb diabetis gestacional");
        System.out.println(" 5. Pacients de cardiologia amb més de x minuts de símptomes");
        System.out.println(" 0. Tornar");
        opcio = llegirEnter("Consulta: ", 0, 5);
        switch (opcio) {
            case 1:
                e = llegirEspecialitat();
                System.out.println("Pacients de " + e + ": " + sala.comptarPerEspecialitat(e));
                break;
            case 2:
                e = llegirEspecialitat();
                double max = sala.grauMesAlt(e);
                if (max == Pacient.SENSE_GRAU) System.out.println("No hi ha pacients de " + e + " amb grau assignat.");
                else System.out.printf("Grau més alt de %s: %.2f%n", e, max);
                break;
            case 3:
                System.out.println("Pacients amb al·lèrgies: " + sala.comptarAmbAlergia());
                break;
            case 4:
                System.out.println("Dones amb diabetis gestacional: " + sala.comptarDiabetisGestacional());
                break;
            case 5:
                int minuts = llegirEnter("Minuts (x): ", 0, Integer.MAX_VALUE);
                System.out.println("Pacients de cardiologia amb més de " + minuts + " minuts: "
                        + sala.comptarCardiologiaMesDe(minuts));
                break;
        }
    }

    /**
     * Llegeix un enter dins d'un rang; torna a preguntar si no és vàlid.
     *
     * @param missatge text que es mostra a l'usuari
     * @param min      valor mínim permès
     * @param max      valor màxim permès
     * @return l'enter llegit
     */
    private static int llegirEnter(String missatge, int min, int max) {
        int valor = 0;
        boolean correcte = false;
        while (!correcte) {
            System.out.print(missatge);
            try {
                valor = Integer.parseInt(teclat.nextLine().trim());
                if ((valor >= min) && (valor <= max)) correcte = true;
                else System.out.println("El valor ha d'estar entre " + min + " i " + max + ".");
            } catch (NumberFormatException ex) {
                System.out.println("Cal escriure un número enter.");
            }
        }
        return (valor);
    }

    /**
     * Llegeix un número real dins d'un rang (accepta coma o punt decimal).
     *
     * @param missatge text que es mostra a l'usuari
     * @param min      valor mínim permès
     * @param max      valor màxim permès
     * @return el número llegit
     */
    private static double llegirDouble(String missatge, double min, double max) {
        double valor = 0;
        boolean correcte = false;
        while (!correcte) {
            System.out.print(missatge);
            try {
                valor = Double.parseDouble(teclat.nextLine().trim().replace(',', '.'));
                if ((valor >= min) && (valor <= max)) correcte = true;
                else System.out.println("El valor ha d'estar entre " + min + " i " + max + ".");
            } catch (NumberFormatException ex) {
                System.out.println("Cal escriure un número (per exemple 0.5).");
            }
        }
        return (valor);
    }

    /**
     * Llegeix una resposta S/N.
     *
     * @param missatge text que es mostra a l'usuari
     * @return true si la resposta és S, false si és N
     */
    private static boolean llegirSiNo(String missatge) {
        String resposta;
        System.out.print(missatge);
        resposta = teclat.nextLine().trim().toUpperCase();
        while (!resposta.equals("S") && !resposta.equals("N")) {
            System.out.println("Respon S o N.");
            System.out.print(missatge);
            resposta = teclat.nextLine().trim().toUpperCase();
        }
        return (resposta.equals("S"));
    }

    /**
     * Llegeix un text no buit. No permet el caràcter ';' perquè és el
     * separador del fitxer de text.
     *
     * @param missatge text que es mostra a l'usuari
     * @return el text llegit
     */
    private static String llegirText(String missatge) {
        String text = "";
        boolean correcte = false;
        while (!correcte) {
            System.out.print(missatge);
            text = teclat.nextLine().trim();
            if (text.length() == 0) System.out.println("No pot quedar buit.");
            else if (text.contains(";")) System.out.println("No es pot fer servir el caràcter ';'.");
            else correcte = true;
        }
        return (text);
    }

    /**
     * Demana una especialitat a escollir d'una llista numerada.
     *
     * @return l'especialitat escollida
     */
    private static Especialitat llegirEspecialitat() {
        Especialitat[] opcions = Especialitat.values();
        for (int i = 0; i < opcions.length; i++) {
            System.out.println("  " + (i + 1) + ". " + opcions[i]);
        }
        return (opcions[llegirEnter("Especialitat: ", 1, opcions.length) - 1]);
    }
}
