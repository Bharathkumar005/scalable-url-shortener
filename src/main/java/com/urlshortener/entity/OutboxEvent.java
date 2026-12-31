package com.urlshortener.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    @Column(nullable = false)
    private String shortCode;

    @Column(nullable = false)
    private Instant clickedAt;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false)
    private String status = "PENDING";

    protected OutboxEvent() {
    }

    public OutboxEvent(
            String eventId,
            String shortCode,
            Instant clickedAt,
            String eventType) {

        this.eventId = eventId;
        this.shortCode = shortCode;
        this.clickedAt = clickedAt;
        this.eventType = eventType;
    }

    public Long getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getShortCode() {
        return shortCode;
    }

    public Instant getClickedAt() {
        return clickedAt;
    }

    public String getEventType() {
        return eventType;
    }

    public String getStatus() {
        return status;
    }

    public void markAsPublished() {
        this.status = "PUBLISHED";
    }
}