package com.mycompany.jakartamission.business;

import com.mycompany.jakartamission.entities.Utilisateur;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class UtilisateurEntrepriseBean {

    @PersistenceContext
    private EntityManager em;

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

    public void creerUtilisateur(Utilisateur utilisateur) {
        em.persist(utilisateur);
        em.flush();
    }

     public List<Utilisateur> listerTousLesUtilisateurs() {
        return em.createQuery("SELECT u FROM Utilisateur u", Utilisateur.class).getResultList();
    }

    public void supprimerUtilisateur(Long id) {
        Utilisateur utilisateur = em.find(Utilisateur.class, id);
        if (utilisateur != null) {
            em.remove(utilisateur);
        }
    }

    public Utilisateur trouverUtilisateurParEmail(String email) {
        try {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public Utilisateur trouverUtilisateurParUsername(String username) {
        try {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.username = :username", Utilisateur.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public Utilisateur authentifier(String email, String password) {
        // Trouver l'utilisateur par email
        Utilisateur utilisateur = trouverUtilisateurParEmail(email);
        
        // Vérifier si l'utilisateur existe et si le mot de passe correspond
        if (utilisateur != null && verifierMotDePasse(password, utilisateur.getPassword())) {
            return utilisateur;
        }
        
        return null;
    }
    
    /**
     * Vérifie si un mot de passe en clair correspond au hash BCrypt
     */
    private boolean verifierMotDePasse(String motDePasseClair, String motDePasseHash) {
        try {
            return BCrypt.checkpw(motDePasseClair, motDePasseHash);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Mettre à jour le profil de l'utilisateur
     */
    public void mettreAJourProfil(Utilisateur utilisateur) {
        Utilisateur u = em.find(Utilisateur.class, utilisateur.getId());
        if (u != null) {
            u.setDescription(utilisateur.getDescription());
            em.merge(u);
            em.flush();
        }
    }
    
    /**
     * Changer le mot de passe d'un utilisateur
     */
    public void changerMotDePasse(Long utilisateurId, String nouveauHashedPassword) {
        Utilisateur u = em.find(Utilisateur.class, utilisateurId);
        if (u != null) {
            u.setPassword(nouveauHashedPassword);
            em.merge(u);
            em.flush();
        }
    }
}
