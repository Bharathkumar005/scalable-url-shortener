package com.urlshortener.controller;

import com.urlshortener.entity.Url;
import com.urlshortener.service.UrlService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.urlshortener.event.ClickEvent;
import com.urlshortener.service.OutboxService;

@RestController
public class RedirectController {

    private final UrlService urlService;
    private final OutboxService outboxService;

    public RedirectController(
            UrlService urlService,
            OutboxService outboxService) {

        this.urlService = urlService;
        this.outboxService = outboxService;
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode) {

        String originalUrl =
                urlService.getOriginalUrlForRedirect(shortCode);

        ClickEvent event = new ClickEvent(shortCode);

        outboxService.saveClickEvent(event);

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, originalUrl)
                .build();
    }
}