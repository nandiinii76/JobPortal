package com.job_portal.job.model;

import java.time.Instant;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(
    name = "companies",
    indexes = {
        @Index(name = "idx_company_owner", columnList = "owner_id")
    }
)
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(length = 2000)
    private String companyDescription;

    @Column(length = 255)
    private String companyWebsite;

    @Column(length = 500)
    private String companyLogo;

    @Column(length = 255)
    private String companyAddress;

    @Column(length = 20)
    private String contactNumber;

    @JsonIgnore
    @Column(name = "invitation_code_hash", nullable = false, unique = true, length = 64)
    private String invitationCodeHash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false, unique = true)
    @JsonIgnore
    private User owner;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Company() {
    }

    public Long getId() {
        return id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyDescription() {
        return companyDescription;
    }

    public void setCompanyDescription(String companyDescription) {
        this.companyDescription = companyDescription;
    }

    public String getCompanyWebsite() {
        return companyWebsite;
    }

    public void setCompanyWebsite(String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    public String getCompanyLogo() {
        return companyLogo;
    }

    public void setCompanyLogo(String companyLogo) {
        this.companyLogo = companyLogo;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getInvitationCodeHash() {
        return invitationCodeHash;
    }

    public void setInvitationCodeHash(String invitationCodeHash) {
        this.invitationCodeHash = invitationCodeHash;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
