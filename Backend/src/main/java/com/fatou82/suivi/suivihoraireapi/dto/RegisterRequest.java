package com.fatou82.suivi.suivihoraireapi.dto;

import lombok.Data;

import java.util.List;

@Data
public class RegisterRequest {
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private String adresse;
    private String numero;
    // Date attendu en format dd/MM/yyyy ou ISO (yyyy-MM-dd)
    private String dateEmbauche;
    // Nom du poste (ex: "Comptable")
    private List<String> roleNames;// Ex: "MANAGER", "RESSOURCE_HUMAINE", "EMPLOYE"
    private String poste;
    private Boolean actif;

}
