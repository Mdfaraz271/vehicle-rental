package com.vehiclerental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "First name is required")
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Password is required")
    @Column(nullable = false)
    private String password;

    @Column(name = "phone")
    private String phone;

    @Column(name = "date_of_birth")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;

    @Column(name = "driving_license")
    private String drivingLicense;

    @Column(name = "national_id")
    private String nationalId;

    @Column(name = "address")
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.CUSTOMER;

    @Enumerated(EnumType.STRING)
    private AccountStatus status = AccountStatus.PENDING;

    @Column(name = "is_verified")
    private boolean verified = false;

    @Column(name = "membership_type")
    @Enumerated(EnumType.STRING)
    private MembershipType membershipType = MembershipType.BASIC;

    @Column(name = "profile_image")
    private String profileImage;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    // ── No-arg constructor (required by JPA) ──────────────────────────────
    public User() {}

    // ── Lifecycle hooks ───────────────────────────────────────────────────
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ── Helper ────────────────────────────────────────────────────────────
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getPhone() { return phone; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getDrivingLicense() { return drivingLicense; }
    public String getNationalId() { return nationalId; }
    public String getAddress() { return address; }
    public Role getRole() { return role; }
    public AccountStatus getStatus() { return status; }
    public boolean isVerified() { return verified; }
    public MembershipType getMembershipType() { return membershipType; }
    public String getProfileImage() { return profileImage; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<Booking> getBookings() { return bookings; }

    // ── Setters ───────────────────────────────────────────────────────────
    public void setId(Long id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public void setDrivingLicense(String drivingLicense) { this.drivingLicense = drivingLicense; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
    public void setAddress(String address) { this.address = address; }
    public void setRole(Role role) { this.role = role; }
    public void setStatus(AccountStatus status) { this.status = status; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public void setMembershipType(MembershipType membershipType) { this.membershipType = membershipType; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setBookings(List<Booking> bookings) { this.bookings = bookings; }

    // ── equals / hashCode (id-based only — avoids lazy collection loops) ──
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User other = (User) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() { return getClass().hashCode(); }

    @Override
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', role=" + role + "}";
    }

    // ── Enums ─────────────────────────────────────────────────────────────
    public enum Role {
        ADMIN, CUSTOMER
    }

    public enum AccountStatus {
        PENDING, ACTIVE, SUSPENDED, BANNED
    }

    public enum MembershipType {
        BASIC, SILVER, GOLD, PLATINUM
    }
}
