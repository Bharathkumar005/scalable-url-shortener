package com.urlshortener.service;

import com.urlshortener.entity.OutboxEvent;
import com.urlshortener.event.ClickEvent;
import com.urlshortener.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;

    public OutboxService(
            OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional
    public void saveClickEvent(ClickEvent event) {

        OutboxEvent outboxEvent = new OutboxEvent(
                event.getEventId(),
                event.getShortCode(),
                event.getClickedAt(),
                event.getEventType()
        );

        outboxEventRepository.save(outboxEvent);
    }
}