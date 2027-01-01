
package com.urlshortener.service;

import com.urlshortener.repository.ProcessedEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClickEventProcessingService {

    private final ProcessedEventRepository processedEventRepository;

    public ClickEventProcessingService(
            ProcessedEventRepository processedEventRepository) {

        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public boolean processIfNew(String eventId) {

        int inserted =
                processedEventRepository.insertIfNotExists(eventId);

        return inserted == 1;
    }
}