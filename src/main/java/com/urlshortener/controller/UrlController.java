package com.urlshortener.controller;

import com.urlshortener.dto.CreateUrlResponse;
import com.urlshortener.dto.UrlPageResponse;
import com.urlshortener.entity.Url;
import com.urlshortener.service.UrlService;
import org.springframework.web.bind.annotation.*;

import com.urlshortener.dto.CreateUrlRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api/v1/urls")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @Value("${app.base-url}")
    private String baseUrl;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateUrlResponse createShortUrl(
            @Valid @RequestBody CreateUrlRequest request) {

        Url url = urlService.createShortUrl(
                request.getOriginalUrl(),
                request.getExpiresAt()
        );

        String shortUrl = baseUrl + "/" + url.getShortCode();

        return new CreateUrlResponse(
                url.getShortCode(),
                shortUrl,
                url.getOriginalUrl(),
                url.getCreatedAt(),
                url.getExpiresAt()
        );
    }

    @GetMapping("/{shortCode}")
    public CreateUrlResponse getUrlDetails(
            @PathVariable String shortCode) {

        Url url = urlService.getUrlByShortCode(shortCode);

        return new CreateUrlResponse(
                url.getShortCode(),
                baseUrl + "/" + url.getShortCode(),
                url.getOriginalUrl(),
                url.getCreatedAt(),
                url.getExpiresAt()
        );
    }

    @DeleteMapping("/{shortCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateUrl(
            @PathVariable String shortCode) {

        urlService.deactivateUrl(shortCode);
    }

    @GetMapping
    public UrlPageResponse getAllUrls(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be >= 0 and size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<Url> urlPage = urlService.getAllUrls(pageable);

        List<CreateUrlResponse> content = urlPage.getContent()
                .stream()
                .map(url -> new CreateUrlResponse(
                        url.getShortCode(),
                        baseUrl + "/" + url.getShortCode(),
                        url.getOriginalUrl(),
                        url.getCreatedAt(),
                        url.getExpiresAt()
                ))
                .toList();

        return new UrlPageResponse(
                content,
                urlPage.getNumber(),
                urlPage.getSize(),
                urlPage.getTotalElements(),
                urlPage.getTotalPages(),
                urlPage.isLast()
        );
    }
}