package com.mycompany.jakartamission.welcomebean;

import com.mycompany.jakartamission.business.LieuEntrepriseBean;
import com.mycompany.jakartamission.business.SessionManager;
import com.mycompany.jakartamission.business.UtilisateurEntrepriseBean;
import com.mycompany.jakartamission.business.VisiteEntrepriseBean;
import com.mycompany.jakartamission.entities.Visite;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

/**
 * Bean pour gérer les visites de lieux
 * @author david
 */
@Named(value = "visiteBean")
@SessionScoped
public class VisiteBean implements Serializable {
    
    @Inject
    private VisiteEntrepriseBean visiteEntrepriseBean;
    
    @Inject
    private LieuEntrepriseBean lieuEntrepriseBean;
    
    @Inject
    private UtilisateurEntrepriseBean utilisateurEntrepriseBean;
    
    @Inject
    private SessionManager sessionManager;
    
    private Long lieuId;
    private String commentaire;
    private Integer note;
    
    /**
     * Creates a new instance of VisiteBean
     */
    public VisiteBean() {
    }
    
    /**
     * Affiche le formulaire de visite
     * @return navigation vers la page de visite
     */
    public String afficherFormulaireVisite() {
        return "visite?faces-redirect=true";
    }
    
    /**
     * Enregistrer une nouvelle visite
     */
    public String enregistrerVisite() {
        try {
            if (sessionManager != null && sessionManager.getUtilisateurConnecte() != null) {
                Long userId = sessionManager.getUtilisateurConnecte().getId();
                
                // Vérifier que tous les champs sont remplis
                if (lieuId == null || note == null || commentaire == null || commentaire.trim().isEmpty()) {
                    return null; // Reste sur la page avec les messages d'erreur JSF
                }
                
                visiteEntrepriseBean.creerVisite(lieuId, userId, commentaire, note);
                
                // Réinitialiser les champs
                commentaire = null;
                note = null;
                lieuId = null;
                
                return "liste_visites?faces-redirect=true";
            }
            // Si pas connecté, rediriger vers la page de connexion
            return "index?faces-redirect=true";
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Obtenir toutes les visites
     * @return 
     */
    public List<Visite> getVisites() {
        return visiteEntrepriseBean.listerToutesLesVisites();
    }
    
    /**
     * Obtenir les visites de l'utilisateur connecté
     */
    public List<Visite> getMesVisites() {
        if (sessionManager != null && sessionManager.getUtilisateurConnecte() != null) {
            Long userId = sessionManager.getUtilisateurConnecte().getId();
            return visiteEntrepriseBean.listerVisitesParUtilisateur(userId);
        }
        return List.of();
    }
    
    /**
     * Supprimer une visite
     * @param visiteId
     */
    public void supprimerVisite(Long visiteId) {
        visiteEntrepriseBean.supprimerVisite(visiteId);
    }

    // Getters et Setters
    public Long getLieuId() {
        return lieuId;
    }

    public void setLieuId(Long lieuId) {
        this.lieuId = lieuId;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public Integer getNote() {
        return note;
    }

    public void setNote(Integer note) {
        this.note = note;
    }
}
