package com.urlshortener.service;

import com.urlshortener.entity.OutboxEvent;
import com.urlshortener.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxStatusService {

    private final OutboxEventRepository outboxEventRepository;

    public OutboxStatusService(
            OutboxEventRepository outboxEventRepository) {

        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional
    public void markAsPublished(OutboxEvent event) {

        event.markAsPublished();
        outboxEventRepository.save(event);
    }
}