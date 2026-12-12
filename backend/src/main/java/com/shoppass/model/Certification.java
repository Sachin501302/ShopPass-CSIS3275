package com.shoppass.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "certifications")
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private UserAccount member;

    @Column(nullable = false)
    private String certificationType;

    @Column(nullable = false)
    private LocalDate grantedOn;

    @Column(nullable = false)
    private LocalDate expiresOn;

    @Column(nullable = false)
    private boolean revoked = false;

    private String revokeReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "granted_by_id")
    private UserAccount grantedBy;

    public CertStatus statusOn(LocalDate date) {
        if (revoked) {
            return CertStatus.REVOKED;
        }
        if (expiresOn.isBefore(date)) {
            return CertStatus.EXPIRED;
        }
        return CertStatus.VALID;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public UserAccount getMember() { return member; }
    public void setMember(UserAccount member) { this.member = member; }
    public String getCertificationType() { return certificationType; }
    public void setCertificationType(String certificationType) { this.certificationType = certificationType; }
    public LocalDate getGrantedOn() { return grantedOn; }
    public void setGrantedOn(LocalDate grantedOn) { this.grantedOn = grantedOn; }
    public LocalDate getExpiresOn() { return expiresOn; }
    public void setExpiresOn(LocalDate expiresOn) { this.expiresOn = expiresOn; }
    public boolean isRevoked() { return revoked; }
    public void setRevoked(boolean revoked) { this.revoked = revoked; }
    public String getRevokeReason() { return revokeReason; }
    public void setRevokeReason(String revokeReason) { this.revokeReason = revokeReason; }
    public UserAccount getGrantedBy() { return grantedBy; }
    public void setGrantedBy(UserAccount grantedBy) { this.grantedBy = grantedBy; }
}
