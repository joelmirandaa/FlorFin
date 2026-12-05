package br.com.florfin.user;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    private UUID id;

    private String name;

    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    /** Quando o tutorial de primeiro acesso foi concluído ou pulado. Nulo para quem ainda não viu. */
    @Column(name = "tutorial_completed_at")
    private Instant tutorialCompletedAt;

    protected User() {
    }

    public User(String name, String email, String passwordHash) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Instant getTutorialCompletedAt() {
        return tutorialCompletedAt;
    }

    public void setTutorialCompletedAt(Instant tutorialCompletedAt) {
        this.tutorialCompletedAt = tutorialCompletedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
