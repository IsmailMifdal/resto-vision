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
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rv_alert")
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Zone zone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertType type;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private Instant createdAt;

    /** Un employé a pris l'alerte en charge. Elle reste ouverte jusqu'à ce que la situation change. */
    private Instant acknowledgedAt;

    private Instant resolvedAt;

    /** L'équipe a signalé une fausse alerte : quand, pourquoi (facultatif) et depuis quel compte. */
    private Instant falseAlarmAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private FalseAlarmReason falseAlarmReason;

    /** Compte qui a signalé la fausse alerte. Visible du gérant dans le journal, jamais dans un rapport. */
    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser falseAlarmBy;

    protected Alert() {}

    public Alert(Zone zone, AlertType type, String message, Instant createdAt) {
        this.zone = zone;
        this.type = type;
        this.message = message;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public Zone getZone() { return zone; }
    public AlertType getType() { return type; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(Instant acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
    public Instant getFalseAlarmAt() { return falseAlarmAt; }
    public FalseAlarmReason getFalseAlarmReason() { return falseAlarmReason; }
    public AppUser getFalseAlarmBy() { return falseAlarmBy; }
    public boolean isFalseAlarm() { return falseAlarmAt != null; }

    /**
     * Signale une fausse alerte. Elle est aussi prise en charge, pour ne plus être annoncée ; elle reste ouverte
     * jusqu'à ce que la situation change, comme une alerte acquittée. Le premier signalement est gardé.
     */
    public void markFalseAlarm(Instant at, FalseAlarmReason reason, AppUser by) {
        if (falseAlarmAt != null) {
            return;
        }
        falseAlarmAt = at;
        falseAlarmReason = reason;
        falseAlarmBy = by;
        if (acknowledgedAt == null) {
            acknowledgedAt = at;
        }
    }
}
