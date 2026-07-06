package dev.marktruong.portcheck.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "importers")
public class Importer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 20)
    private String ein;

    @Column(nullable = false, length = 2)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "bond_status", nullable = false, length = 20)
    private BondStatus bondStatus;

    protected Importer() {
    }

    public Importer(String name, String ein, String country, BondStatus bondStatus) {
        this.name = name;
        this.ein = ein;
        this.country = country;
        this.bondStatus = bondStatus;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEin() {
        return ein;
    }

    public void setEin(String ein) {
        this.ein = ein;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public BondStatus getBondStatus() {
        return bondStatus;
    }

    public void setBondStatus(BondStatus bondStatus) {
        this.bondStatus = bondStatus;
    }
}
