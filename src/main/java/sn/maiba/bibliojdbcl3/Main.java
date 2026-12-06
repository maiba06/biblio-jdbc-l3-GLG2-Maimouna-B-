package sn.maiba.bibliojdbcl3;

import sn.maiba.bibliojdbcl3.dao.StatsDao;
import sn.maiba.bibliojdbcl3.dao.StatsDaoImpl;
import sn.maiba.bibliojdbcl3.model.Stat;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final StatsDao STATS = new StatsDaoImpl();

    public static void main(String[] args) {
        try (Connection ignored = DatabaseConnection.getConnection()) {
            System.out.println("Connexion PostgreSQL réussie.");
        } catch (SQLException e) {
            System.err.println("Connexion impossible : " + e.getMessage());
            System.err.println("Vérifie le serveur, la base, le port, l'utilisateur et le mot de passe.");
            return;
        }

        while (true) {
            System.out.println("\n========== BIBLIOJDBC ==========");
            System.out.println("6 - Statistiques de la bibliothèque");
            System.out.println("0 - Quitter");
            System.out.print("Ton choix : ");
            String choix = SCANNER.nextLine().trim();

            if (choix.equals("0")) {
                System.out.println("Au revoir.");
                break;
            } else if (choix.equals("6")) {
                afficherStatistiques();
            } else {
                System.out.println("Choix invalide.");
            }
        }
    }

    private static void afficherStatistiques() {
        try {
            System.out.println("\n1) Les 5 livres les plus empruntés");
            afficherListe(STATS.topBorrowedBooks(5));

            System.out.println("\n2) Nombre d'emprunts par catégorie");
            afficherListe(STATS.loansByCategory());

            System.out.println("\n3) Les 5 étudiants les plus actifs");
            afficherListe(STATS.topStudents(5));

            double taux = STATS.occupancyRate();
            System.out.println("\n4) Taux d'occupation du fonds");
            System.out.printf("Taux : %.2f %% (arrondi à une décimale : %.1f %%)%n", taux, taux);
        } catch (SQLException e) {
            System.err.println("Erreur SQL : " + e.getMessage());
        }
    }

    private static void afficherListe(List<Stat> liste) {
        System.out.printf("%-35s | %s%n", "Libellé", "Total");
        System.out.println("--------------------------------------------+------");
        for (Stat stat : liste) {
            System.out.printf("%-35s | %d%n", stat.getLabel(), stat.getTotal());
        }
    }
}