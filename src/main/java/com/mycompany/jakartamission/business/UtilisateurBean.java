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
 * Managed Bean JSF pour gérer les formulaires utilisateur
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
            
            // Stocker le nom d'utilisateur en session pour l'afficher sur la page de confirmation
            context.getExternalContext().getSessionMap().put("newUsername", username);
            
            // Rediriger vers la page de confirmation
            return "confirmation_compte?faces-redirect=true";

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
}
