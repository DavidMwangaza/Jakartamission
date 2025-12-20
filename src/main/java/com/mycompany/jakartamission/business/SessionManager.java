package com.mycompany.jakartamission.business;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;

/**
 * Gestionnaire de session pour stocker et récupérer des informations utilisateur
 * @author david
 */
@Named
@RequestScoped
public class SessionManager {

    /**
     * Crée ou met à jour une valeur dans la session
     * @param key Clé de l'attribut
     * @param value Valeur à stocker
     */
    public void createSession(String key, String value) {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(true);
        session.setAttribute(key, value);
    }

    /**
     * Récupère une valeur depuis la session
     * @param key Clé de l'attribut
     * @return La valeur ou null si non trouvée
     */
    public String getValueFromSession(String key) {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        if (session != null) {
            return (String) session.getAttribute(key);
        }
        return null;
    }

    /**
     * Invalide la session courante (déconnexion)
     */
    public void invalidateSession() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
