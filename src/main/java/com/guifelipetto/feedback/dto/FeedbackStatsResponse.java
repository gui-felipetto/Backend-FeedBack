package com.guifelipetto.feedback.dto;

public record FeedbackStatsResponse(
        long total,
        long approved,
        long pending,
        long rejected,
        long positive,
        long neutral,
        long negative
) {}
