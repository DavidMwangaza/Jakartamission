package com.mycompany.jakartamission.business;

import com.mycompany.jakartamission.entities.Utilisateur;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

/**
 * @author david
 */
@Named(value = "utilisateurBean")
@RequestScoped
public class UtilisateurBean implements Serializable {

    @Inject
    private UtilisateurEntrepriseBean utilisateurEJB;

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit avoir entre 3 et 50 caractères")
    private String username;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,}$",
            message = "Le mot de passe doit contenir au moins une majuscule, un chiffre et un caractère spécial"
    )
    private String password;

    @NotBlank(message = "Veuillez confirmer votre mot de passe")
    private String confirmPassword;

    private String description;
    
    // Propriétés pour la modification du mot de passe
    private String ancienMotDePasse;
    private String confirmationMotDePasse;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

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

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAncienMotDePasse() {
        return ancienMotDePasse;
    }

    public void setAncienMotDePasse(String ancienMotDePasse) {
        this.ancienMotDePasse = ancienMotDePasse;
    }

    public String getConfirmationMotDePasse() {
        return confirmationMotDePasse;
    }

    public void setConfirmationMotDePasse(String confirmationMotDePasse) {
        this.confirmationMotDePasse = confirmationMotDePasse;
    }

    public String ajouterUtilisateur() {
        FacesContext context = FacesContext.getCurrentInstance();

        if (password == null || !password.equals(confirmPassword)) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Les mots de passe ne correspondent pas", null));
            return null;
        }

        // Vérifier si l'utilisateur existe déjà
        if (utilisateurEJB.utilisateurExiste(username, email)) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Ce nom d'utilisateur et cette adresse existent déjà.", null));
            return null;
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        Utilisateur u = new Utilisateur();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(hashedPassword);
        u.setDescription(description);

        try {
            utilisateurEJB.creerUtilisateur(u);
            
            // Message de succès
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, 
                "Compte créé avec succès", 
                "Bienvenue " + username + " ! Vous pouvez maintenant vous connecter."));
            
            // Rediriger vers la page de connexion
            return "index?faces-redirect=true";

        } catch (Exception e) {
            e.printStackTrace();
            String messageErreur = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur technique : " + messageErreur, null));
            return null;
        }
    }

    public boolean verifierMotDePasse(String password, String hashedPassword) {
        return BCrypt.checkpw(password, hashedPassword);
    }

    public List<Utilisateur> listerTousLesUtilisateurs() {
        return utilisateurEJB.listerTousLesUtilisateurs();
    }

    public void supprimerUtilisateur(Long id) {
        utilisateurEJB.supprimerUtilisateur(id);
    }

    public Utilisateur trouverUtilisateurParEmail(String email) {
        return utilisateurEJB.trouverUtilisateurParEmail(email);
    }

    // --- MÉTHODE DE CONNEXION (LOGIN) ---
    public String connecter() {
        FacesContext context = FacesContext.getCurrentInstance();

        // 1. Chercher l'utilisateur par son email ou username
        Utilisateur u = utilisateurEJB.trouverUtilisateurParUsername(username);
        if (u == null) {
            u = utilisateurEJB.trouverUtilisateurParEmail(username); // Si pas trouvé par username, essayer par email
        }

        // 2. Vérifier si l'utilisateur existe ET si le mot de passe correspond
        if (u != null && BCrypt.checkpw(password, u.getPassword())) {
            // SUCCÈS : Stocker l'utilisateur en session
            context.getExternalContext().getSessionMap().put("user", u);
            return "welcome?faces-redirect=true";
        } else {
            // ÉCHEC
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Échec de connexion", "Nom d'utilisateur ou mot de passe incorrect"));
            return null;
        }
    }
    
    /**
     * Mettre à jour le profil de l'utilisateur connecté
     */
    public String mettreAJourProfil() {
        FacesContext context = FacesContext.getCurrentInstance();
        
        try {
            // Récupérer l'utilisateur connecté depuis WelcomeBean
            Utilisateur utilisateurConnecte = (Utilisateur) context.getExternalContext()
                    .getSessionMap().get("utilisateurConnecte");
            
            if (utilisateurConnecte == null) {
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    "Erreur", "Aucun utilisateur connecté"));
                return null;
            }
            
            // Mettre à jour seulement la description (username et email sont read-only)
            utilisateurEJB.mettreAJourProfil(utilisateurConnecte);
            
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, 
                "Succès", "Votre profil a été mis à jour avec succès"));
            
            return null; // Rester sur la même page
            
        } catch (Exception e) {
            e.printStackTrace();
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur technique", "Impossible de mettre à jour le profil"));
            return null;
        }
    }
    
    /**
     * Changer le mot de passe de l'utilisateur connecté
     */
    public String changerMotDePasse() {
        FacesContext context = FacesContext.getCurrentInstance();
        
        // Validation des champs
        if (ancienMotDePasse == null || ancienMotDePasse.trim().isEmpty()) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur", "L'ancien mot de passe est obligatoire"));
            return null;
        }
        
        if (password == null || password.trim().isEmpty()) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur", "Le nouveau mot de passe est obligatoire"));
            return null;
        }
        
        if (password.length() < 8) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur", "Le nouveau mot de passe doit contenir au moins 8 caractères"));
            return null;
        }
        
        if (!password.equals(confirmationMotDePasse)) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur", "Les mots de passe ne correspondent pas"));
            return null;
        }
        
        try {
            // Récupérer l'utilisateur connecté
            Utilisateur utilisateurConnecte = (Utilisateur) context.getExternalContext()
                    .getSessionMap().get("utilisateurConnecte");
            
            if (utilisateurConnecte == null) {
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    "Erreur", "Aucun utilisateur connecté"));
                return null;
            }
            
            // Vérifier que l'ancien mot de passe est correct
            if (!BCrypt.checkpw(ancienMotDePasse, utilisateurConnecte.getPassword())) {
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    "Erreur", "L'ancien mot de passe est incorrect"));
                return null;
            }
            
            // Hasher le nouveau mot de passe
            String nouveauHashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
            
            // Mettre à jour le mot de passe
            utilisateurEJB.changerMotDePasse(utilisateurConnecte.getId(), nouveauHashedPassword);
            
            // Mettre à jour l'objet en session
            utilisateurConnecte.setPassword(nouveauHashedPassword);
            
            // Réinitialiser les champs
            ancienMotDePasse = "";
            password = "";
            confirmationMotDePasse = "";
            
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, 
                "Succès", "Votre mot de passe a été modifié avec succès"));
            
            return null; // Rester sur la même page
            
        } catch (Exception e) {
            e.printStackTrace();
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Erreur technique", "Impossible de changer le mot de passe"));
            return null;
        }
    }
}
