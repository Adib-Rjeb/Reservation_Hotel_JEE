package com.hotel.beans;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Entité JPA représentant un utilisateur de l'application (ADMIN ou RECEPTIONNISTE). */
@Entity
@Table(name = "utilisateur")
public class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @Column(name = "mot_de_passe", nullable = false, length = 255)
    private String motDePasse; // toujours stocké sous forme hachée

    @Column(nullable = false, length = 20)
    private String role; // ADMIN | RECEPTIONNISTE

    @OneToMany(mappedBy = "utilisateur")
    private List<Historique> historiques = new ArrayList<>();

    public Utilisateur() { }

    public Utilisateur(int id, String nom, String login, String motDePasse, String role) {
        this.id = id;
        this.nom = nom;
        this.login = login;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public List<Historique> getHistoriques() { return historiques; }
    public void setHistoriques(List<Historique> historiques) { this.historiques = historiques; }

    /** Pratique pour l'EL : ${sessionScope.user.admin} */
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
