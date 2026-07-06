package dev.marktruong.portcheck.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "line_items")
public class LineItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manifest_id", nullable = false)
    private EntryManifest manifest;

    @Column(name = "hts_code", nullable = false, length = 12)
    private String htsCode;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "declared_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal declaredValue;

    @Column(name = "country_of_origin", nullable = false, length = 2)
    private String countryOfOrigin;

    protected LineItem() {
    }

    public LineItem(EntryManifest manifest, String htsCode, String description,
                     Integer quantity, BigDecimal declaredValue, String countryOfOrigin) {
        this.manifest = manifest;
        this.htsCode = htsCode;
        this.description = description;
        this.quantity = quantity;
        this.declaredValue = declaredValue;
        this.countryOfOrigin = countryOfOrigin;
    }

    public Long getId() {
        return id;
    }

    public EntryManifest getManifest() {
        return manifest;
    }

    public void setManifest(EntryManifest manifest) {
        this.manifest = manifest;
    }

    public String getHtsCode() {
        return htsCode;
    }

    public void setHtsCode(String htsCode) {
        this.htsCode = htsCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getDeclaredValue() {
        return declaredValue;
    }

    public void setDeclaredValue(BigDecimal declaredValue) {
        this.declaredValue = declaredValue;
    }

    public String getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public void setCountryOfOrigin(String countryOfOrigin) {
        this.countryOfOrigin = countryOfOrigin;
    }
}
