package com.guifelipetto.feedback.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "feedbacks")
public class Feedback {

    @Id
    private UUID id;

    @Column(name = "author_name", nullable = false, length = 80)
    private String authorName;

    @Column(name = "target_page", nullable = false, length = 60)
    private String targetPage;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FeedbackStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private FeedbackCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "sentiment", nullable = false, length = 20)
    private Sentiment sentiment;

    @Column(name = "ai_summary", length = 200)
    private String aiSummary;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "moderated_at")
    private Instant moderatedAt;

    protected Feedback() {
        // Required by JPA
    }

    private Feedback(
            UUID id,
            String authorName,
            String targetPage,
            String message,
            FeedbackStatus status,
            FeedbackCategory category,
            Sentiment sentiment,
            String aiSummary,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.authorName = Objects.requireNonNull(authorName, "authorName must not be null");
        this.targetPage = Objects.requireNonNull(targetPage, "targetPage must not be null");
        this.message = Objects.requireNonNull(message, "message must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.sentiment = Objects.requireNonNull(sentiment, "sentiment must not be null");
        this.aiSummary = aiSummary;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static Feedback createPending(
            String authorName,
            String targetPage,
            String message,
            FeedbackCategory category,
            Sentiment sentiment,
            String aiSummary,
            Instant createdAt
    ) {
        return new Feedback(
                UUID.randomUUID(),
                authorName.trim(),
                targetPage.trim(),
                message.trim(),
                FeedbackStatus.PENDING,
                category,
                sentiment,
                aiSummary,
                createdAt
        );
    }

    public void moderate(FeedbackStatus newStatus, Instant moderatedAt) {
        this.status = Objects.requireNonNull(newStatus, "newStatus must not be null");
        this.moderatedAt = Objects.requireNonNull(moderatedAt, "moderatedAt must not be null");
    }

    public UUID getId() {
        return id;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getTargetPage() {
        return targetPage;
    }

    public String getMessage() {
        return message;
    }

    public FeedbackStatus getStatus() {
        return status;
    }

    public FeedbackCategory getCategory() {
        return category;
    }

    public Sentiment getSentiment() {
        return sentiment;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getModeratedAt() {
        return moderatedAt;
    }
}
