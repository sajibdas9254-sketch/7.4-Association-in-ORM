package controller;

import dao.CurrencyDao;
import dao.TransactionDao;
import entity.Currency;
import entity.Transaction;

import java.util.List;

/**
 * Controller: application logic of the converter.
 * Gets the currencies from the database through CurrencyDao and stores every
 * conversion as a Transaction through TransactionDao.
 * Only Strings and numbers are passed here, never JavaFX components.
 */
public class CurrencyController {
    private static final String DB_ERROR = "Database is not available. Please check the connection and try again.";

    private final CurrencyDao currencyDao = new CurrencyDao();
    private final TransactionDao transactionDao = new TransactionDao();

    /** Returns all currencies for the choice boxes in the view. */
    public List<Currency> getCurrencies() throws ConverterException {
        try {
            return currencyDao.getAllCurrencies();
        } catch (RuntimeException e) {
            System.out.println("Database error: " + e.getMessage());
            throw new ConverterException(DB_ERROR);
        }
    }

    /**
     * Converts the amount from one currency to another and stores the conversion
     * as a transaction in the database.
     * Rates are units per 1 USD, so: result = amount / rateFrom * rateTo
     */
    public double convert(String amountText, String fromAbbreviation, String toAbbreviation) throws ConverterException {
        if (amountText == null || amountText.trim().isEmpty()) {
            throw new ConverterException("Please enter an amount to convert.");
        }
        if (fromAbbreviation == null || toAbbreviation == null) {
            throw new ConverterException("Please choose both currencies.");
        }
        double amount;
        try {
            amount = Double.parseDouble(amountText.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ConverterException("Please enter a valid number as the amount.");
        }
        if (amount < 0) {
            throw new ConverterException("The amount cannot be negative.");
        }
        try {
            Currency from = currencyDao.find(fromAbbreviation);
            Currency to = currencyDao.find(toAbbreviation);
            if (from == null || to == null) {
                throw new ConverterException("The chosen currency was not found in the database.");
            }
            double result = amount / from.getRate() * to.getRate();

            // store the conversion as a transaction (new in 7.4)
            transactionDao.persist(new Transaction(amount, from, to));

            return result;
        } catch (RuntimeException e) {
            System.out.println("Database error: " + e.getMessage());
            throw new ConverterException(DB_ERROR);
        }
    }
}
