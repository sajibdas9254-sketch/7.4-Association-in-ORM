package entity;

import jakarta.persistence.*;

/**
 * Entity: a currency stored in the currency table.
 * rate = how many units of this currency you get for 1 US dollar (USD).
 */
@Entity
@Table(name = "currency")
public class Currency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 3)
    private String abbreviation;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private double rate;

    public Currency() {
        // needed by JPA
    }

    public Currency(String abbreviation, String name, double rate) {
        this.abbreviation = abbreviation;
        this.name = name;
        this.rate = rate;
    }

    public int getId() { return id; }

    public String getAbbreviation() { return abbreviation; }
    public void setAbbreviation(String abbreviation) { this.abbreviation = abbreviation; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getRate() { return rate; }
    public void setRate(double rate) { this.rate = rate; }

    @Override
    public String toString() {
        return abbreviation + " - " + name;
    }
}
