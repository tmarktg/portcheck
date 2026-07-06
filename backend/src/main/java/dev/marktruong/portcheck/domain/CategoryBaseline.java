package dev.marktruong.portcheck.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "category_baselines")
public class CategoryBaseline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hts_prefix", nullable = false, unique = true, length = 4)
    private String htsPrefix;

    @Column(name = "baseline_unit_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal baselineUnitValue;

    @Column(nullable = false)
    private String description;

    protected CategoryBaseline() {
    }

    public CategoryBaseline(String htsPrefix, BigDecimal baselineUnitValue, String description) {
        this.htsPrefix = htsPrefix;
        this.baselineUnitValue = baselineUnitValue;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getHtsPrefix() {
        return htsPrefix;
    }

    public BigDecimal getBaselineUnitValue() {
        return baselineUnitValue;
    }

    public String getDescription() {
        return description;
    }
}
