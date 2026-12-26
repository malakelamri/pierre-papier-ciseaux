import java.util.Random;

/** Contient les règles du jeu et le score. */
public class Jeu {

    private static final String[] CHOIX = {"pierre", "papier", "ciseaux"};

    private final Random hasard = new Random();

    private int scoreJoueur = 0;
    private int scoreOrdinateur = 0;
    private String choixJoueur = "";
    private String choixOrdinateur = "";
    private String message = "Choisissez pour commencer !";

    /** Joue une manche : l'ordinateur choisit au hasard, puis on compare. */
    public void jouer(String choix) {
        if (!estValide(choix)) {
            return;
        }

        choixJoueur = choix;
        choixOrdinateur = CHOIX[hasard.nextInt(CHOIX.length)];

        if (choixJoueur.equals(choixOrdinateur)) {
            message = "Égalité !";
        } else if (gagne(choixJoueur, choixOrdinateur)) {
            scoreJoueur++;
            message = "Vous avez gagné !";
        } else {
            scoreOrdinateur++;
            message = "Vous avez perdu !";
        }
    }

    /** Renvoie true si le choix a bat le choix b. */
    public static boolean gagne(String a, String b) {
        return (a.equals("pierre") && b.equals("ciseaux"))
            || (a.equals("papier") && b.equals("pierre"))
            || (a.equals("ciseaux") && b.equals("papier"));
    }

    /** Remet la partie à zéro. */
    public void recommencer() {
        scoreJoueur = 0;
        scoreOrdinateur = 0;
        choixJoueur = "";
        choixOrdinateur = "";
        message = "Choisissez pour commencer !";
    }

    private static boolean estValide(String choix) {
        for (String c : CHOIX) {
            if (c.equals(choix)) {
                return true;
            }
        }
        return false;
    }

    public int getScoreJoueur() {
        return scoreJoueur;
    }

    public int getScoreOrdinateur() {
        return scoreOrdinateur;
    }

    public String getChoixJoueur() {
        return choixJoueur;
    }

    public String getChoixOrdinateur() {
        return choixOrdinateur;
    }

    public String getMessage() {
        return message;
    }
}
