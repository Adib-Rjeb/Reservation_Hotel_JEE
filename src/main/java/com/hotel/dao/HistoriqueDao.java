package com.hotel.dao;

import com.hotel.beans.Historique;
import com.hotel.beans.Utilisateur;
import com.hotel.util.JpaUtil;
import jakarta.persistence.TypedQuery;
import java.util.List;

/** DAO JPA pour l'entité Historique (O6 : journal des opérations). */
public class HistoriqueDao {

    public void enregistrer(Utilisateur utilisateur, String action, String entite) {
        if (utilisateur == null || utilisateur.getId() == 0) {
            return;
        }
        JpaUtil.runInTransaction(em -> {
            Utilisateur ref = em.getReference(Utilisateur.class, utilisateur.getId());
            Historique h = new Historique(ref, action, entite);
            em.persist(h);
        });
    }

    public List<Historique> findAll(String actionFilter, int page, int pageSize) {
        boolean hasAction = actionFilter != null && !actionFilter.trim().isEmpty();
        StringBuilder jpql = new StringBuilder(
                "SELECT h FROM Historique h JOIN FETCH h.utilisateur");
        if (hasAction) {
            jpql.append(" WHERE h.action = :action");
        }
        jpql.append(" ORDER BY h.dateAction DESC, h.id DESC");

        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, pageSize);

        return JpaUtil.execute(em -> {
            TypedQuery<Historique> query = em.createQuery(jpql.toString(), Historique.class);
            if (hasAction) {
                query.setParameter("action", actionFilter.trim());
            }
            query.setFirstResult((safePage - 1) * safeSize);
            query.setMaxResults(safeSize);
            return query.getResultList();
        });
    }

    public long countAll(String actionFilter) {
        boolean hasAction = actionFilter != null && !actionFilter.trim().isEmpty();
        StringBuilder jpql = new StringBuilder("SELECT COUNT(h) FROM Historique h");
        if (hasAction) {
            jpql.append(" WHERE h.action = :action");
        }
        return JpaUtil.execute(em -> {
            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
            if (hasAction) {
                query.setParameter("action", actionFilter.trim());
            }
            return query.getSingleResult();
        });
    }
}
