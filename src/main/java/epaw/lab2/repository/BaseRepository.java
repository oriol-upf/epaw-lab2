package epaw.lab2.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import epaw.lab2.util.JPAUtil;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class BaseRepository {

    protected final EntityManagerFactory emf;

    protected BaseRepository() {
        this.emf = JPAUtil.getEntityManagerFactory();
    }

    /**
     * Executes a void operation within a transaction.
     */
    protected void executeInTransaction(Consumer<EntityManager> action) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            action.accept(em);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Executes a query or any operation that returns a result.
     */
    protected <R> R execute(Function<EntityManager, R> action) {
        EntityManager em = emf.createEntityManager();
        try {
            return action.apply(em);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            em.close();
        }
    }
}
