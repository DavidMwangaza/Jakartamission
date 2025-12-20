package com.mycompany.jakartamission.business;

import com.mycompany.jakartamission.entities.Utilisateur;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 * EJB pour les opérations de base de données sur les utilisateurs
 * @author david
 */
@Stateless
public class UtilisateurEntrepriseBean {

    @PersistenceContext
    private EntityManager em;

    /**
     * Vérifie si un utilisateur existe déjà
     */
    public boolean utilisateurExiste(String username, String email) {
        try {
            Long count = em.createQuery(
                "SELECT COUNT(u) FROM Utilisateur u WHERE u.username = :username OR u.email = :email", 
                Long.class)
                .setParameter("username", username)
                .setParameter("email", email)
                .getSingleResult();
            return count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Crée un nouvel utilisateur
     */
    public void creerUtilisateur(Utilisateur utilisateur) {
        em.persist(utilisateur);
        em.flush();
    }

    /**
     * Liste tous les utilisateurs
     */
    public List<Utilisateur> listerTousLesUtilisateurs() {
        return em.createQuery("SELECT u FROM Utilisateur u", Utilisateur.class).getResultList();
    }

    /**
     * Supprime un utilisateur
     */
    public void supprimerUtilisateur(Long id) {
        Utilisateur utilisateur = em.find(Utilisateur.class, id);
        if (utilisateur != null) {
            em.remove(utilisateur);
        }
    }

    /**
     * Trouve un utilisateur par email
     */
    public Utilisateur trouverUtilisateurParEmail(String email) {
        try {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Trouve un utilisateur par nom d'utilisateur
     */
    public Utilisateur trouverUtilisateurParUsername(String username) {
        try {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.username = :username", Utilisateur.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}
