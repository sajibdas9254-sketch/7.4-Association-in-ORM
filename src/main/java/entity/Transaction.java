package entity;

import jakarta.persistence.*;

/**
 * Entity: one currency exchange transaction, e.g. 100 EUR to SEK.
 * Each transaction is associated with two currencies: the source and the target.
 */
@Entity
@Table(name = "currency_transaction")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // the database server generates the id
    private int id;

    private double amount;

    @ManyToOne
    @JoinColumn(name = "source_currency_id", nullable = false)
    private Currency source;

    @ManyToOne
    @JoinColumn(name = "target_currency_id", nullable = false)
    private Currency target;

    public Transaction() {
        // needed by JPA
    }

    public Transaction(double amount, Currency source, Currency target) {
        this.amount = amount;
        this.source = source;
        this.target = target;
    }

    public int getId() { return id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Currency getSource() { return source; }
    public void setSource(Currency source) { this.source = source; }

    public Currency getTarget() { return target; }
    public void setTarget(Currency target) { this.target = target; }
}
