package com.urlshortener.event;

import java.time.Instant;
import java.util.UUID;

public class ClickEvent {

    private String eventId;
    private String shortCode;
    private Instant clickedAt;
    private String eventType;

    public ClickEvent() {
    }
    public ClickEvent(
            String eventId,
            String shortCode,
            Instant clickedAt,
            String eventType) {

        this.eventId = eventId;
        this.shortCode = shortCode;
        this.clickedAt = clickedAt;
        this.eventType = eventType;
    }

    public ClickEvent(String shortCode) {
        this.eventId = UUID.randomUUID().toString();
        this.shortCode = shortCode;
        this.clickedAt = Instant.now();
        this.eventType = "URL_CLICKED";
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
}