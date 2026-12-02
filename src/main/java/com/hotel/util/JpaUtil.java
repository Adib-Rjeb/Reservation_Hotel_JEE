package com.hotel.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Utilitaire centralisé pour la gestion de l'EntityManagerFactory JPA/Hibernate
 * et l'exécution sûre des requêtes et transactions.
 */
public final class JpaUtil {
    private static final String DEFAULT_PERSISTENCE_UNIT = "hotelPU";
    private static volatile EntityManagerFactory emf;

    private JpaUtil() { }

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            synchronized (JpaUtil.class) {
                if (emf == null || !emf.isOpen()) {
                    String pu = System.getProperty("hotel.persistence.unit", DEFAULT_PERSISTENCE_UNIT);
                    emf = Persistence.createEntityManagerFactory(pu);
                }
            }
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /** Exécute une opération de lecture en fermant systématiquement l'EntityManager. */
    public static <T> T execute(Function<EntityManager, T> work) {
        EntityManager em = getEntityManager();
        try {
            return work.apply(em);
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    /** Exécute une opération dans une transaction JPA avec rollback automatique en cas d'erreur. */
    public static <T> T executeInTransaction(Function<EntityManager, T> work) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T result = work.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    /** Exécute une opération void dans une transaction JPA. */
    public static void runInTransaction(Consumer<EntityManager> work) {
        executeInTransaction(em -> {
            work.accept(em);
            return null;
        });
    }

    /** Ferme proprement l'EntityManagerFactory (appelé à l'arrêt de l'application). */
    public static synchronized void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            emf = null;
        }
    }
}
