package com.hotel.dao;

import com.hotel.beans.Client;
import com.hotel.util.JpaUtil;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Map;

/** DAO JPA pour l'entité Client. */
public class ClientDao {

    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "id", "c.id",
            "nom", "c.nom",
            "prenom", "c.prenom",
            "email", "c.email",
            "telephone", "c.telephone",
            "cin", "c.cin"
    );

    public Client findById(int id) {
        return JpaUtil.execute(em -> em.find(Client.class, id));
    }

    public Client findByCin(String cin) {
        if (cin == null || cin.trim().isEmpty()) {
            return null;
        }
        String cleanCin = cin.trim();
        return JpaUtil.execute(em -> {
            List<Client> results = em.createQuery(
                    "SELECT c FROM Client c WHERE LOWER(c.cin) = LOWER(:cin)", Client.class)
                    .setParameter("cin", cleanCin)
                    .setMaxResults(1)
                    .getResultList();
            return results.isEmpty() ? null : results.get(0);
        });
    }

    /** Recherche par mot-clé (nom, prénom, CIN) et tri par colonne (F4, O4). */
    public List<Client> findAll(String keyword, String sortBy, String sortDir) {
        String col = SORT_COLUMNS.getOrDefault(sortBy == null ? "" : sortBy, "c.nom");
        String dir = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        boolean hasKw = keyword != null && !keyword.trim().isEmpty();

        StringBuilder jpql = new StringBuilder("SELECT c FROM Client c");
        if (hasKw) {
            jpql.append(" WHERE LOWER(c.nom) LIKE LOWER(:kw)")
                .append(" OR LOWER(c.prenom) LIKE LOWER(:kw)")
                .append(" OR LOWER(c.cin) LIKE LOWER(:kw)");
        }
        jpql.append(" ORDER BY ").append(col).append(" ").append(dir).append(", c.id ASC");

        return JpaUtil.execute(em -> {
            TypedQuery<Client> query = em.createQuery(jpql.toString(), Client.class);
            if (hasKw) {
                query.setParameter("kw", "%" + keyword.trim() + "%");
            }
            return query.getResultList();
        });
    }

    public Client save(Client client) {
        return JpaUtil.executeInTransaction(em -> {
            if (client.getId() == 0) {
                em.persist(client);
                return client;
            }
            return em.merge(client);
        });
    }

    public void delete(int id) {
        JpaUtil.runInTransaction(em -> {
            Client c = em.find(Client.class, id);
            if (c != null) {
                em.remove(c);
            }
        });
    }

    /** Règle métier 5.2 : un client ayant une réservation active ne peut pas être supprimé. */
    public boolean hasActiveReservations(int clientId) {
        return JpaUtil.execute(em ->
                em.createQuery(
                        "SELECT COUNT(r) FROM Reservation r WHERE r.client.id = :id AND r.statut IN ('CONFIRMEE', 'EN_COURS')",
                        Long.class)
                        .setParameter("id", clientId)
                        .getSingleResult() > 0);
    }

    public boolean hasAnyReservations(int clientId) {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(r) FROM Reservation r WHERE r.client.id = :id", Long.class)
                        .setParameter("id", clientId)
                        .getSingleResult() > 0);
    }

    public long countTotal() {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(c) FROM Client c", Long.class).getSingleResult());
    }
}
