package com.hotel.dao;

import com.hotel.beans.Chambre;
import com.hotel.util.JpaUtil;
import java.util.List;
import java.util.Map;

/** DAO JPA pour l'entité Chambre. */
public class ChambreDao {

    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "id", "c.id",
            "numero", "c.numero",
            "type", "c.type",
            "capacite", "c.capacite",
            "prixParNuit", "c.prixParNuit",
            "etage", "c.etage",
            "statut", "c.statut"
    );

    public Chambre findById(int id) {
        return JpaUtil.execute(em -> em.find(Chambre.class, id));
    }

    public Chambre findByNumero(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            return null;
        }
        String cleanNumero = numero.trim();
        return JpaUtil.execute(em -> {
            List<Chambre> results = em.createQuery(
                    "SELECT c FROM Chambre c WHERE LOWER(c.numero) = LOWER(:numero)", Chambre.class)
                    .setParameter("numero", cleanNumero)
                    .setMaxResults(1)
                    .getResultList();
            return results.isEmpty() ? null : results.get(0);
        });
    }

    public List<Chambre> findAll(String sortBy, String sortDir) {
        String col = SORT_COLUMNS.getOrDefault(sortBy == null ? "" : sortBy, "c.numero");
        String dir = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        String jpql = "SELECT c FROM Chambre c ORDER BY " + col + " " + dir + ", c.id ASC";
        return JpaUtil.execute(em -> em.createQuery(jpql, Chambre.class).getResultList());
    }

    public List<Chambre> findDisponibles() {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT c FROM Chambre c WHERE c.statut = 'DISPONIBLE' ORDER BY c.numero ASC",
                        Chambre.class).getResultList());
    }

    public Chambre save(Chambre chambre) {
        return JpaUtil.executeInTransaction(em -> {
            if (chambre.getId() == 0) {
                em.persist(chambre);
                return chambre;
            }
            return em.merge(chambre);
        });
    }

    public void delete(int id) {
        JpaUtil.runInTransaction(em -> {
            Chambre c = em.find(Chambre.class, id);
            if (c != null) {
                em.remove(c);
            }
        });
    }

    public boolean hasActiveReservations(int chambreId) {
        return JpaUtil.execute(em ->
                em.createQuery(
                        "SELECT COUNT(r) FROM Reservation r WHERE r.chambre.id = :id AND r.statut IN ('CONFIRMEE', 'EN_COURS')",
                        Long.class)
                        .setParameter("id", chambreId)
                        .getSingleResult() > 0);
    }

    public boolean hasAnyReservations(int chambreId) {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(r) FROM Reservation r WHERE r.chambre.id = :id", Long.class)
                        .setParameter("id", chambreId)
                        .getSingleResult() > 0);
    }

    public long countTotal() {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(c) FROM Chambre c", Long.class).getSingleResult());
    }

    public long countByStatut(String statut) {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(c) FROM Chambre c WHERE c.statut = :statut", Long.class)
                        .setParameter("statut", statut)
                        .getSingleResult());
    }
}
