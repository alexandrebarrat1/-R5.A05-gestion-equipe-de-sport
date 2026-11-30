package Barrat.R5_A05_gestion_equipe_de_sport.model.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

import Barrat.R5_A05_gestion_equipe_de_sport.model.Joueur;

public record JoueurCreeAvecMdp(@JsonUnwrapped Joueur joueur, String mdp) {}
