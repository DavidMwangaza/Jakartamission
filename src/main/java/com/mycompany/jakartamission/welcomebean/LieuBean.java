/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/J2EE/EJB40/StatelessEjbClass.java to edit this template
 */
package com.mycompany.jakartamission.welcomebean;

import com.mycompany.jakartamission.business.LieuEntrepriseBean;
import com.mycompany.jakartamission.entities.Lieu;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author david
 */

@Named(value = "lieuBean")
@RequestScoped
public class LieuBean implements Serializable{

    private String nom;
    private String description;
    private double longitude;
    private double latitude;
    private List<Lieu> lieux = new ArrayList<>();
    private Long selectedLieu;
    private String weatherMessage;

    @Inject
    private LieuEntrepriseBean lieuEntrepriseBean;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public List<Lieu> getLieux() { return lieuEntrepriseBean.listerTousLesLieux(); }

    public int getNombreLieux() {
        return lieuEntrepriseBean.listerTousLesLieux().size();
    }

    public String ajouterLieu() {
        if (nom != null && !nom.isEmpty() && description != null && !description.isEmpty()) {
            lieuEntrepriseBean.ajouterLieuEntreprise(nom, description, latitude, longitude);
            // Réinitialiser les champs
            nom = null;
            description = null;
            latitude = 0.0;
            longitude = 0.0;
            // Rediriger vers la liste des lieux
            return "liste_lieux?faces-redirect=true";
        }
        return null;
    }

    public void fetchWeatherMessage(Lieu l) {
        if (selectedLieu != null) {
            // Appel au service web pour obtenir les données météorologiques
            String serviceURL = "http://localhost:8080/j-weather/webapi/JarkartaWeather?latitude="
                    + l.getLatitude() + "&longitude=" + l.getLongitude();
            Client client = ClientBuilder.newClient();
            String response = client.target(serviceURL)
                    .request(MediaType.TEXT_PLAIN)
                    .get(String.class);
            // Enregistrement du message météo dans la variable weatherMessage
            this.weatherMessage = response;
        }
    }
    
    public void updateWeatherMessage(AjaxBehaviorEvent event) {
        Lieu lieu = lieuEntrepriseBean.getLieuById(selectedLieu);
        this.fetchWeatherMessage(lieu);
    }

    public String getWeatherMessage() {
        return weatherMessage;
    }

    public void setWeatherMessage(String weatherMessage) {
        this.weatherMessage = weatherMessage;
    }

    public Long getSelectedLieu() {
        return selectedLieu;
    }

    public void setSelectedLieu(Long selectedLieu) {
        this.selectedLieu = selectedLieu;
    }

    public List<Lieu> getListeLieux() {
        return lieuEntrepriseBean.listerTousLesLieux();
    }
}