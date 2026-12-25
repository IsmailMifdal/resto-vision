package com.restovision.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "rv_user")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Restaurant restaurant;

    /** Mot de passe provisoire : il n'ouvre rien tant que son propriétaire n'en a pas choisi un autre. */
    @Column(nullable = false)
    private boolean mustChangePassword;

    protected AppUser() {}

    public AppUser(String email, String passwordHash, Role role, Restaurant restaurant) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.restaurant = restaurant;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public Restaurant getRestaurant() { return restaurant; }
    public boolean isMustChangePassword() { return mustChangePassword; }

    /** Mot de passe donné par l'éditeur, à remplacer à la prochaine connexion. */
    public void setTemporaryPassword(String hash) {
        this.passwordHash = hash;
        this.mustChangePassword = true;
    }

    /** Mot de passe choisi par le propriétaire du compte. */
    public void setChosenPassword(String hash) {
        this.passwordHash = hash;
        this.mustChangePassword = false;
    }
}
