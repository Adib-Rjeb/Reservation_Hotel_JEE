package com.hotel.dao;

import com.hotel.beans.Reservation;
import com.hotel.util.JpaUtil;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** DAO JPA pour l'entité Reservation. */
public class ReservationDao {

    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "id", "r.id",
            "client", "r.client.nom",
            "chambre", "r.chambre.numero",
            "dateArrivee", "r.dateArrivee",
            "dateDepart", "r.dateDepart",
            "nbPersonnes", "r.nbPersonnes",
            "montantTotal", "r.montantTotal",
            "statut", "r.statut",
            "dateCreation", "r.dateCreation"
    );

    public Reservation findById(int id) {
        return JpaUtil.execute(em -> em.find(Reservation.class, id));
    }

    /** Liste paginée avec recherche par mot-clé, filtre statut et tri par colonne (F4, O3, O4). */
    public List<Reservation> search(String keyword, String statutFilter, String sortBy, String sortDir, int page, int pageSize) {
        String col = SORT_COLUMNS.getOrDefault(sortBy == null ? "" : sortBy, "r.dateCreation");
        String dir = "asc".equalsIgnoreCase(sortDir) ? "ASC" : "DESC";
        if (sortBy != null && !sortBy.isEmpty() && sortDir == null) {
            dir = "ASC";
        }

        StringBuilder jpql = new StringBuilder(
                "SELECT r FROM Reservation r JOIN FETCH r.client c JOIN FETCH r.chambre ch");
        appendWhere(jpql, keyword, statutFilter);
        jpql.append(" ORDER BY ").append(col).append(" ").append(dir).append(", r.id DESC");

        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, pageSize);

        return JpaUtil.execute(em -> {
            TypedQuery<Reservation> query = em.createQuery(jpql.toString(), Reservation.class);
            bindWhereParams(query, keyword, statutFilter);
            query.setFirstResult((safePage - 1) * safeSize);
            query.setMaxResults(safeSize);
            return query.getResultList();
        });
    }

    public long countSearch(String keyword, String statutFilter) {
        StringBuilder jpql = new StringBuilder(
                "SELECT COUNT(r) FROM Reservation r JOIN r.client c JOIN r.chambre ch");
        appendWhere(jpql, keyword, statutFilter);

        return JpaUtil.execute(em -> {
            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
            bindWhereParams(query, keyword, statutFilter);
            return query.getSingleResult();
        });
    }

    /** Export complet avec mêmes filtres et tri (O7). */
    public List<Reservation> findAllForExport(String keyword, String statutFilter, String sortBy, String sortDir) {
        String col = SORT_COLUMNS.getOrDefault(sortBy == null ? "" : sortBy, "r.dateCreation");
        String dir = "asc".equalsIgnoreCase(sortDir) ? "ASC" : "DESC";

        StringBuilder jpql = new StringBuilder(
                "SELECT r FROM Reservation r JOIN FETCH r.client c JOIN FETCH r.chambre ch");
        appendWhere(jpql, keyword, statutFilter);
        jpql.append(" ORDER BY ").append(col).append(" ").append(dir).append(", r.id DESC");

        return JpaUtil.execute(em -> {
            TypedQuery<Reservation> query = em.createQuery(jpql.toString(), Reservation.class);
            bindWhereParams(query, keyword, statutFilter);
            return query.getResultList();
        });
    }

    /**
     * Règle métier 5.2 : vérifie le chevauchement avec une réservation existante non annulée.
     * Deux séjours [a1, d1) et [a2, d2) se chevauchent ssi a1 < d2 et d1 > a2.
     */
    public boolean hasOverlappingReservation(int chambreId, LocalDate dateArrivee, LocalDate dateDepart, Integer excludeId) {
        return JpaUtil.execute(em -> {
            StringBuilder jpql = new StringBuilder(
                    "SELECT COUNT(r) FROM Reservation r WHERE r.chambre.id = :chambreId "
                    + "AND r.statut <> 'ANNULEE' "
                    + "AND r.dateArrivee < :dateDepart "
                    + "AND r.dateDepart > :dateArrivee");
            if (excludeId != null && excludeId > 0) {
                jpql.append(" AND r.id <> :excludeId");
            }
            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class)
                    .setParameter("chambreId", chambreId)
                    .setParameter("dateArrivee", dateArrivee)
                    .setParameter("dateDepart", dateDepart);
            if (excludeId != null && excludeId > 0) {
                query.setParameter("excludeId", excludeId);
            }
            return query.getSingleResult() > 0;
        });
    }

    public Reservation save(Reservation reservation) {
        return JpaUtil.executeInTransaction(em -> {
            if (reservation.getId() == 0) {
                em.persist(reservation);
                return reservation;
            }
            return em.merge(reservation);
        });
    }

    public void delete(int id) {
        JpaUtil.runInTransaction(em -> {
            Reservation r = em.find(Reservation.class, id);
            if (r != null) {
                em.remove(r);
            }
        });
    }

    public long countByStatut(String statut) {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(r) FROM Reservation r WHERE r.statut = :statut", Long.class)
                        .setParameter("statut", statut)
                        .getSingleResult());
    }

    public long countActive() {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(r) FROM Reservation r WHERE r.statut IN ('CONFIRMEE', 'EN_COURS')", Long.class)
                        .getSingleResult());
    }

    /** Chambres distinctes actuellement occupées à la date du jour (parmi celles DISPONIBLE). */
    public long countOccupiedAvailableRooms(LocalDate today) {
        return JpaUtil.execute(em ->
                em.createQuery(
                        "SELECT COUNT(DISTINCT r.chambre.id) FROM Reservation r "
                        + "WHERE r.chambre.statut = 'DISPONIBLE' "
                        + "AND (r.statut = 'EN_COURS' OR (r.statut = 'CONFIRMEE' AND r.dateArrivee <= :today AND r.dateDepart > :today))",
                        Long.class)
                        .setParameter("today", today)
                        .getSingleResult());
    }

    /** Revenu estimé = somme des montants des réservations non annulées. */
    public BigDecimal sumRevenuEstime() {
        return JpaUtil.execute(em -> {
            BigDecimal total = em.createQuery(
                    "SELECT COALESCE(SUM(r.montantTotal), 0) FROM Reservation r WHERE r.statut <> 'ANNULEE'",
                    BigDecimal.class)
                    .getSingleResult();
            return total != null ? total : BigDecimal.ZERO;
        });
    }

    public List<Reservation> findRecent(int limit) {
        return JpaUtil.execute(em ->
                em.createQuery(
                        "SELECT r FROM Reservation r JOIN FETCH r.client JOIN FETCH r.chambre "
                        + "ORDER BY r.dateCreation DESC, r.id DESC",
                        Reservation.class)
                        .setMaxResults(limit)
                        .getResultList());
    }

    private void appendWhere(StringBuilder jpql, String keyword, String statutFilter) {
        boolean hasKw = keyword != null && !keyword.trim().isEmpty();
        boolean hasStatut = statutFilter != null && !statutFilter.trim().isEmpty();
        if (!hasKw && !hasStatut) return;

        jpql.append(" WHERE 1=1");
        if (hasKw) {
            jpql.append(" AND (LOWER(c.nom) LIKE LOWER(:kw)")
                .append(" OR LOWER(c.prenom) LIKE LOWER(:kw)")
                .append(" OR LOWER(c.cin) LIKE LOWER(:kw)")
                .append(" OR LOWER(ch.numero) LIKE LOWER(:kw))");
        }
        if (hasStatut) {
            jpql.append(" AND r.statut = :statut");
        }
    }

    private void bindWhereParams(TypedQuery<?> query, String keyword, String statutFilter) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            query.setParameter("kw", "%" + keyword.trim() + "%");
        }
        if (statutFilter != null && !statutFilter.trim().isEmpty()) {
            query.setParameter("statut", statutFilter.trim());
        }
    }
}
