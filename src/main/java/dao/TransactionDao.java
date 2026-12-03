package dao;

import datasource.MariaDbJpaConnection;
import entity.Transaction;
import jakarta.persistence.EntityManager;

/**
 * DAO for currency exchange transactions. Only storing is needed in this assignment.
 */
public class TransactionDao {

    /** Stores the transaction in the database. The database generates its id. */
    public void persist(Transaction transaction) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        try {
            em.getTransaction().begin();
            em.persist(transaction);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
