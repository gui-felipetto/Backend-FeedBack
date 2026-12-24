package com.guifelipetto.feedback.dto;

import com.guifelipetto.feedback.domain.Feedback;
import com.guifelipetto.feedback.domain.FeedbackCategory;
import com.guifelipetto.feedback.domain.FeedbackStatus;
import com.guifelipetto.feedback.domain.Sentiment;

import java.time.Instant;
import java.util.UUID;

public record FeedbackResponse(
        UUID id,
        String authorName,
        String targetPage,
        String message,
        FeedbackStatus status,
        FeedbackCategory category,
        Sentiment sentiment,
        String aiSummary,
        Instant createdAt,
        Instant moderatedAt
) {
    public static FeedbackResponse from(Feedback feedback) {
        return new FeedbackResponse(
                feedback.getId(),
                feedback.getAuthorName(),
                feedback.getTargetPage(),
                feedback.getMessage(),
                feedback.getStatus(),
                feedback.getCategory(),
                feedback.getSentiment(),
                feedback.getAiSummary(),
                feedback.getCreatedAt(),
                feedback.getModeratedAt()
        );
    }
}
