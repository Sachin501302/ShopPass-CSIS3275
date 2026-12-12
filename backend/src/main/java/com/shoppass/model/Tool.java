package com.shoppass.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tools")
public class Tool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String requiredCertificationType;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "bay_id")
    private Bay bay;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRequiredCertificationType() { return requiredCertificationType; }
    public void setRequiredCertificationType(String requiredCertificationType) {
        this.requiredCertificationType = requiredCertificationType;
    }
    public Bay getBay() { return bay; }
    public void setBay(Bay bay) { this.bay = bay; }
}
