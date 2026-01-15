package com.mycompany.jakartamission.business;

import com.mycompany.jakartamission.entities.Lieu;
import com.mycompany.jakartamission.entities.Utilisateur;
import com.mycompany.jakartamission.entities.Visite;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.Date;
import java.util.List;

/**
 * EJB pour gérer les opérations métier sur les visites
 * @author david
 */
@Stateless
public class VisiteEntrepriseBean {
    
    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;
    
    /**
     * Créer une nouvelle visite
     */
    public void creerVisite(Long lieuId, Long utilisateurId, String commentaire, Integer note) {
        if (lieuId == null || utilisateurId == null) {
            throw new IllegalArgumentException("L'ID du lieu et de l'utilisateur sont requis");
        }
        
        Lieu lieu = em.find(Lieu.class, lieuId);
        Utilisateur utilisateur = em.find(Utilisateur.class, utilisateurId);
        
        if (lieu == null) {
            throw new IllegalArgumentException("Lieu introuvable avec l'ID: " + lieuId);
        }
        
        if (utilisateur == null) {
            throw new IllegalArgumentException("Utilisateur introuvable avec l'ID: " + utilisateurId);
        }
        
        Visite visite = new Visite();
        visite.setLieu(lieu);
        visite.setUtilisateur(utilisateur);
        visite.setCommentaire(commentaire);
        visite.setNote(note);
        visite.setDateVisite(new Date());
        
        em.persist(visite);
    }
    
    /**
     * Lister toutes les visites
     */
    public List<Visite> listerToutesLesVisites() {
        TypedQuery<Visite> query = em.createQuery(
            "SELECT v FROM Visite v ORDER BY v.dateVisite DESC", Visite.class);
        return query.getResultList();
    }
    
    /**
     * Lister les visites d'un utilisateur
     */
    public List<Visite> listerVisitesParUtilisateur(Long utilisateurId) {
        TypedQuery<Visite> query = em.createQuery(
            "SELECT v FROM Visite v WHERE v.utilisateur.id = :userId ORDER BY v.dateVisite DESC", 
            Visite.class);
        query.setParameter("userId", utilisateurId);
        return query.getResultList();
    }
    
    /**
     * Lister les visites d'un lieu
     */
    public List<Visite> listerVisitesParLieu(Long lieuId) {
        TypedQuery<Visite> query = em.createQuery(
            "SELECT v FROM Visite v WHERE v.lieu.id = :lieuId ORDER BY v.dateVisite DESC", 
            Visite.class);
        query.setParameter("lieuId", lieuId);
        return query.getResultList();
    }
    
    /**
     * Obtenir une visite par ID
     */
    public Visite getVisiteById(Long id) {
        return em.find(Visite.class, id);
    }
    
    /**
     * Supprimer une visite
     */
    public void supprimerVisite(Long visiteId) {
        Visite visite = em.find(Visite.class, visiteId);
        if (visite != null) {
            em.remove(visite);
        }
    }
    
    /**
     * Calculer la note moyenne d'un lieu
     */
    public Double getMoyenneNotesLieu(Long lieuId) {
        TypedQuery<Double> query = em.createQuery(
            "SELECT AVG(v.note) FROM Visite v WHERE v.lieu.id = :lieuId", 
            Double.class);
        query.setParameter("lieuId", lieuId);
        Double moyenne = query.getSingleResult();
        return moyenne != null ? moyenne : 0.0;
    }
    
    /**
     * Compter le nombre de visites d'un lieu
     */
    public Long compterVisitesLieu(Long lieuId) {
        TypedQuery<Long> query = em.createQuery(
            "SELECT COUNT(v) FROM Visite v WHERE v.lieu.id = :lieuId", 
            Long.class);
        query.setParameter("lieuId", lieuId);
        return query.getSingleResult();
    }
}
