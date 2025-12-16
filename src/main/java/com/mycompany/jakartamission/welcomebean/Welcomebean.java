/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jakartamission.welcomebean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;

/**
 *
 * @author david
 */
@SessionScoped
@Named
public class Welcomebean implements Serializable {
    private String nom;
    private String message;
    
    // Propriétés pour la conversion de devises
    private Double montant;
    private Double resultat;
    private String deviseSource = "USD"; // Devise par défaut
    private static final double TAUX_USD_TO_IDR = 15750.0;
    
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getMessage() {
        return message;
    }
    
    public Double getMontant() {
        return montant;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public Double getResultat() {
        return resultat;
    }

    public String getDeviseSource() {
        return deviseSource;
    }

    public void setDeviseSource(String deviseSource) {
        this.deviseSource = deviseSource;
    }
    
    public void afficher(){
        this.message= "Welcome to Indonesia dear "+this.nom;
    }
    
    public void convertir(){
        if(this.montant != null && this.montant > 0){
            if("USD".equals(this.deviseSource)){
                // USD vers IDR
                this.resultat = this.montant * TAUX_USD_TO_IDR;
            } else {
                // IDR vers USD
                this.resultat = this.montant / TAUX_USD_TO_IDR;
            }
        } else {
            this.resultat = 0.0;
        }
    }
    
    public String getDeviseDestination() {
        return "USD".equals(this.deviseSource) ? "IDR" : "USD";
    }
}