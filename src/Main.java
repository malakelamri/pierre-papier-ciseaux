import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Démarre le serveur web et relie les pages au jeu. */
public class Main {

    private static final int PORT = 8080;
    private static final Jeu jeu = new Jeu();

    public static void main(String[] args) throws IOException {
        HttpServer serveur = HttpServer.create(new InetSocketAddress("localhost", PORT), 0);

        // Chaque adresse est reliée à une méthode
        serveur.createContext("/", Main::afficherPage);
        serveur.createContext("/style.css", Main::envoyerCss);
        serveur.createContext("/jouer", Main::jouer);
        serveur.createContext("/recommencer", Main::recommencer);

        serveur.start();
        System.out.println("Jeu disponible sur http://localhost:" + PORT);
        System.out.println("Ctrl + C pour arreter.");
    }

    /** Lit index.html et remplace les {{mots}} par les valeurs du jeu. */
    private static void afficherPage(HttpExchange echange) throws IOException {
        String html = Files.readString(Path.of("web", "index.html"))
            .replace("{{scoreJoueur}}", String.valueOf(jeu.getScoreJoueur()))
            .replace("{{scoreOrdinateur}}", String.valueOf(jeu.getScoreOrdinateur()))
            .replace("{{imageJoueur}}", image(jeu.getChoixJoueur()))
            .replace("{{imageOrdinateur}}", image(jeu.getChoixOrdinateur()))
            .replace("{{message}}", jeu.getMessage());

        envoyer(echange, "text/html", html);
    }

    private static void envoyerCss(HttpExchange echange) throws IOException {
        envoyer(echange, "text/css", Files.readString(Path.of("web", "style.css")));
    }

    /** Reçoit le formulaire, par exemple : choix=pierre */
    private static void jouer(HttpExchange echange) throws IOException {
        if (echange.getRequestMethod().equals("POST")) {
            String corps = new String(echange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            jeu.jouer(corps.replace("choix=", ""));
        }
        retourAccueil(echange);
    }

    private static void recommencer(HttpExchange echange) throws IOException {
        if (echange.getRequestMethod().equals("POST")) {
            jeu.recommencer();
        }
        retourAccueil(echange);
    }

    /** Donne l'emoji qui correspond à un choix. */
    private static String image(String choix) {
        switch (choix) {
            case "pierre":
                return "✊";
            case "papier":
                return "✋";
            case "ciseaux":
                return "✌️";
            default:
                return "❔";
        }
    }

    /** Envoie un texte (HTML ou CSS) au navigateur. */
    private static void envoyer(HttpExchange echange, String type, String texte) throws IOException {
        byte[] donnees = texte.getBytes(StandardCharsets.UTF_8);
        echange.getResponseHeaders().set("Content-Type", type + "; charset=UTF-8");
        echange.sendResponseHeaders(200, donnees.length);
        echange.getResponseBody().write(donnees);
        echange.close();
    }

    /** Redirige vers la page du jeu : actualiser la page ne rejoue pas la manche. */
    private static void retourAccueil(HttpExchange echange) throws IOException {
        echange.getResponseHeaders().set("Location", "/");
        echange.sendResponseHeaders(303, -1);
        echange.close();
    }
}
