package com.urlshortener.service;

import com.urlshortener.exception.UrlGoneException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlRepository;
import org.springframework.stereotype.Service;

import com.urlshortener.entity.Url;
import com.urlshortener.util.Base62Encoder;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.Duration;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

@Service
public class UrlService {

    private final UrlRepository urlRepository;
    private final RedisService redisService;
    private final ConcurrentHashMap<String, CompletableFuture<String>>
            inFlightRequests = new ConcurrentHashMap<>();

    public UrlService(UrlRepository urlRepository, RedisService redisService) {
        this.urlRepository = urlRepository;
        this.redisService = redisService;
    }

    @Transactional
    public Url createShortUrl(String originalUrl, Instant expiresAt) {

        Url url = new Url(
                null,
                originalUrl,
                Instant.now(),
                expiresAt
        );

        Url savedUrl = urlRepository.save(url);

        String shortCode = Base62Encoder.encode(savedUrl.getId());

        savedUrl.setShortCode(shortCode);

        return urlRepository.save(savedUrl);
    }

    public Url getUrlByShortCode(String shortCode) {

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new UrlNotFoundException(
                                "URL not found: " + shortCode));

        // Check whether URL is deactivated
        if (!Boolean.TRUE.equals(url.getIsActive())) {
            throw new UrlGoneException(
                    "This URL has been deactivated");
        }

        // Check whether URL has expired
        if (url.getExpiresAt() != null &&
                !url.getExpiresAt().isAfter(Instant.now())) {

            throw new UrlGoneException(
                    "This URL has expired");
        }

        return url;
    }

    @Transactional
    public void deactivateUrl(String shortCode) {

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new UrlNotFoundException(
                                "URL not found: " + shortCode));

        if (!Boolean.TRUE.equals(url.getIsActive())) {
            throw new UrlGoneException(
                    "This URL has already been deactivated");
        }

        url.setIsActive(false);
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        redisService.deleteValue("url:" + shortCode);
                    }
                }
        );
    }

    public Page<Url> getAllUrls(Pageable pageable) {
        return urlRepository.findAll(pageable);
    }

    public String getOriginalUrlForRedirect(String shortCode) {

        String cacheKey = "url:" + shortCode;

        // 1. Check Redis first
        String cachedUrl = null;

        try {
            cachedUrl = redisService.getValue(cacheKey);
        } catch (org.springframework.data.redis.RedisConnectionFailureException e) {
            System.out.println("Redis unavailable. Falling back to MySQL.");
        }

        if (cachedUrl != null) {
            System.out.println("Redis Cache HIT: " + shortCode);
            return cachedUrl;
        }

        System.out.println("Redis Cache MISS: " + shortCode);

        CompletableFuture<String> newFuture = new CompletableFuture<>();

        CompletableFuture<String> existingFuture =
                inFlightRequests.putIfAbsent(shortCode, newFuture);

        if (existingFuture != null) {
            try {
                return existingFuture.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Request interrupted", e);
            } catch (java.util.concurrent.ExecutionException e) {
                Throwable cause = e.getCause();

                if (cause instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }

                throw new IllegalStateException(cause);
            }
        }

        // 2. Cache miss: fetch from MySQL and validate
        try {
            Url url = getUrlByShortCode(shortCode);

            String originalUrl = url.getOriginalUrl();



            // Continue with your existing TTL calculation and Redis cache write

        // 3. Set cache expiration (maximum 10 minutes)
        Duration ttl = Duration.ofMinutes(10);

        // If the URL expires sooner, use its remaining lifetime
        if (url.getExpiresAt() != null) {
            Duration remaining = Duration.between(
                    Instant.now(), url.getExpiresAt()
            );

            if (remaining.compareTo(ttl) < 0) {
                ttl = remaining;
            }
        }

        // 4. Store in Redis
        if (!ttl.isZero() && !ttl.isNegative()) {
            try {
                redisService.setValue(
                        cacheKey,
                        url.getOriginalUrl(),
                        ttl
                );
            } catch (org.springframework.data.redis.RedisConnectionFailureException e) {
                System.out.println("Redis unavailable. Skipping cache write.");
            }
        }
        newFuture.complete(originalUrl);
        return originalUrl;

        } catch (RuntimeException e) {
            newFuture.completeExceptionally(e);
            throw e;
        } finally {
            inFlightRequests.remove(shortCode, newFuture);
        }
    }
}