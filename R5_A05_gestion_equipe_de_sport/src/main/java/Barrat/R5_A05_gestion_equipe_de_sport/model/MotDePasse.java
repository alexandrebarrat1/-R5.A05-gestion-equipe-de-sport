package Barrat.R5_A05_gestion_equipe_de_sport.model;

import java.security.SecureRandom;

public class MotDePasse {

    private static final String LETTRES =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789#!_$%";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generer(int longueur) {
        StringBuilder sb = new StringBuilder(longueur);
        for (int i = 0; i < longueur; i++) {
            sb.append(LETTRES.charAt(RANDOM.nextInt(LETTRES.length())));
        }
        return sb.toString();
    }

}
