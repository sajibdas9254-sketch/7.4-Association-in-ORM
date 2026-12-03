package dao;

import datasource.MariaDbJpaConnection;
import entity.Currency;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

import java.util.List;

/**
 * DAO for the currency table, now using JPA instead of SQL.
 */
public class CurrencyDao {

    /** Returns the currency with the given abbreviation, or null if it is not found. */
    public Currency find(String abbreviation) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        List<Currency> result = em.createQuery(
                        "SELECT c FROM Currency c WHERE c.abbreviation = :abbreviation", Currency.class)
                .setParameter("abbreviation", abbreviation)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    /** Returns the exchange rate (units per 1 USD) of the currency with the given abbreviation. */
    public double getExchangeRate(String abbreviation) {
        Currency currency = find(abbreviation);
        if (currency == null) {
            throw new PersistenceException("Currency " + abbreviation + " was not found in the database.");
        }
        return currency.getRate();
    }

    /** Returns all currencies, used to fill the currency lists in the user interface. */
    public List<Currency> getAllCurrencies() {
        EntityManager em = MariaDbJpaConnection.getInstance();
        return em.createQuery("SELECT c FROM Currency c ORDER BY c.abbreviation", Currency.class)
                .getResultList();
    }
}
