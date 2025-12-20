/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jakartamission.welcomebean;

import com.mycompany.jakartamission.business.SessionManager;
import com.mycompany.jakartamission.business.UtilisateurEntrepriseBean;
import com.mycompany.jakartamission.entities.Utilisateur;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

/**
 *
 * @author david
 */
@SessionScoped
@Named
public class Welcomebean implements Serializable {
    
    @Inject
    private UtilisateurEntrepriseBean utilisateurEJB;
    
    @Inject
    private SessionManager sessionManager;
    
    // Propriétés pour la conversion de devises
    private String nom;
    private String message;
    private Double montant;
    private Double resultat;
    private String deviseSource = "USD"; // Devise par défaut
    private static final double TAUX_USD_TO_IDR = 15750.0;
    
    // Propriétés pour l'authentification
    private String email;
    private String password;
    private Utilisateur utilisateurConnecte;
    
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
    
    // Getters et Setters pour l'authentification
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public void setUtilisateurConnecte(Utilisateur utilisateurConnecte) {
        this.utilisateurConnecte = utilisateurConnecte;
    }

    /**
     * Méthode d'authentification
     * @return Navigation vers la page home ou null si échec
     */
    public String sAuthentifier() {
        FacesContext context = FacesContext.getCurrentInstance();
        
        // Validation des champs
        if (email == null || email.trim().isEmpty()) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur", "L'email est obligatoire"));
            return null;
        }
        
        if (password == null || password.trim().isEmpty()) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur", "Le mot de passe est obligatoire"));
            return null;
        }
        
        try {
            // Authentifier l'utilisateur via la logique métier
            Utilisateur user = utilisateurEJB.authentifier(email, password);
            
            if (user != null) {
                // Authentification réussie
                utilisateurConnecte = user;
                
                // Stocker l'utilisateur en session
                context.getExternalContext().getSessionMap().put("utilisateurConnecte", user);
                
                // Créer la session avec SessionManager
                sessionManager.createSession("user", user.getEmail()); // Pour le SessionControlFilter
                sessionManager.createSession("username", user.getUsername());
                sessionManager.createSession("userId", user.getId().toString());
                sessionManager.createSession("userEmail", user.getEmail());
                
                // Message de succès
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, 
                    "Connexion réussie", "Bienvenue " + user.getUsername()));
                
                // Réinitialiser les champs
                email = "";
                password = "";
                
                // Redirection vers la page d'accueil
                return "home?faces-redirect=true";
                
            } else {
                // Authentification échouée
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    "Échec de connexion", "Email ou mot de passe incorrect"));
                return null;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur technique", "Une erreur s'est produite lors de la connexion"));
            return null;
        }
    }
    
    /**
     * Méthode de déconnexion
     * @return Navigation vers la page index
     */
    public String seDeconnecter() {
        FacesContext context = FacesContext.getCurrentInstance();
        
        // Invalider la session avec SessionManager
        sessionManager.invalidateSession();
        
        // Réinitialiser l'utilisateur connecté
        utilisateurConnecte = null;
        email = "";
        password = "";
        
        // Message de confirmation
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, 
            "Déconnexion", "Vous avez été déconnecté avec succès"));
        
        // Redirection vers la page de connexion
        return "/index?faces-redirect=true";
    }
    
    /**
     * Vérifie si un utilisateur est connecté
     * @return true si connecté, false sinon
     */
    public boolean isConnecte() {
        return utilisateurConnecte != null;
    }
    
    /**
     * Obtient le nom d'utilisateur connecté
     * @return le nom d'utilisateur ou "Invité"
     */
    public String getNomUtilisateur() {
        if (utilisateurConnecte != null) {
            return utilisateurConnecte.getUsername();
        }
        return "Invité";
    }
}