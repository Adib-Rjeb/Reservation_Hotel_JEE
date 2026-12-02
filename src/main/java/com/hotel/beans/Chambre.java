package com.hotel.beans;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Entité JPA représentant une chambre d'hôtel. */
@Entity
@Table(name = "chambre")
public class Chambre implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false, length = 20)
    private String type; // SIMPLE | DOUBLE | SUITE

    @Column(nullable = false)
    private int capacite;

    @Column(name = "prix_par_nuit", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixParNuit;

    @Column(nullable = false)
    private int etage;

    @Column(nullable = false, length = 20)
    private String statut; // DISPONIBLE | MAINTENANCE

    @Column(length = 255)
    private String photo;

    @OneToMany(mappedBy = "chambre")
    private List<Reservation> reservations = new ArrayList<>();

    public Chambre() { }

    public Chambre(String numero, String type, int capacite, BigDecimal prixParNuit, int etage, String statut, String photo) {
        this.numero = numero;
        this.type = type;
        this.capacite = capacite;
        this.prixParNuit = prixParNuit;
        this.etage = etage;
        this.statut = statut;
        this.photo = photo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public BigDecimal getPrixParNuit() { return prixParNuit; }
    public void setPrixParNuit(BigDecimal prixParNuit) { this.prixParNuit = prixParNuit; }

    public int getEtage() { return etage; }
    public void setEtage(int etage) { this.etage = etage; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }

    public boolean isDisponible() { return "DISPONIBLE".equals(statut); }
    public boolean isMaintenance() { return "MAINTENANCE".equals(statut); }
}
