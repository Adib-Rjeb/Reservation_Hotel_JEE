package com.hotel.dao;

import com.hotel.beans.Utilisateur;
import com.hotel.util.JpaUtil;
import com.hotel.util.PasswordUtil;
import java.util.List;

/** DAO JPA pour l'entité Utilisateur. */
public class UtilisateurDao {

    public Utilisateur findById(int id) {
        return JpaUtil.execute(em -> em.find(Utilisateur.class, id));
    }

    public Utilisateur findByLogin(String login) {
        if (login == null || login.trim().isEmpty()) {
            return null;
        }
        String cleanLogin = login.trim();
        return JpaUtil.execute(em -> {
            List<Utilisateur> results = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE LOWER(u.login) = LOWER(:login)", Utilisateur.class)
                    .setParameter("login", cleanLogin)
                    .setMaxResults(1)
                    .getResultList();
            return results.isEmpty() ? null : results.get(0);
        });
    }

    /** Retourne l'utilisateur si login + mot de passe sont corrects, sinon null. */
    public Utilisateur authentifier(String login, String motDePasse) {
        Utilisateur u = findByLogin(login);
        if (u != null && PasswordUtil.verify(motDePasse, u.getMotDePasse())) {
            return u;
        }
        return null;
    }

    public List<Utilisateur> findAll() {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT u FROM Utilisateur u ORDER BY u.id ASC", Utilisateur.class)
                        .getResultList());
    }

    public Utilisateur save(Utilisateur utilisateur) {
        return JpaUtil.executeInTransaction(em -> {
            if (utilisateur.getId() == 0) {
                em.persist(utilisateur);
                return utilisateur;
            }
            return em.merge(utilisateur);
        });
    }

    public void delete(int id) {
        JpaUtil.runInTransaction(em -> {
            Utilisateur u = em.find(Utilisateur.class, id);
            if (u != null) {
                em.remove(u);
            }
        });
    }

    public long countAdmins() {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(u) FROM Utilisateur u WHERE u.role = 'ADMIN'", Long.class)
                        .getSingleResult());
    }

    public boolean hasHistorique(int utilisateurId) {
        return JpaUtil.execute(em ->
                em.createQuery("SELECT COUNT(h) FROM Historique h WHERE h.utilisateur.id = :id", Long.class)
                        .setParameter("id", utilisateurId)
                        .getSingleResult() > 0);
    }
}
