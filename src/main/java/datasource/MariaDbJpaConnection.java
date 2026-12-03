package datasource;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Datasource: creates one EntityManager (JPA / Hibernate) and reuses it.
 * The settings are in src/main/resources/META-INF/persistence.xml.
 */
public class MariaDbJpaConnection {
    private static EntityManagerFactory emf = null;
    private static EntityManager em = null;

    public static EntityManager getInstance() {
        if (em == null) {
            if (emf == null) {
                emf = Persistence.createEntityManagerFactory("CurrencyConverterMariaDbUnit");
            }
            em = emf.createEntityManager();
        }
        return em;
    }

    public static void terminate() {
        if (em != null && em.isOpen()) {
            em.close();
        }
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
