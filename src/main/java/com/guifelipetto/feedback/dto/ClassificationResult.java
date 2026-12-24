package com.guifelipetto.feedback.dto;

import com.guifelipetto.feedback.domain.FeedbackCategory;
import com.guifelipetto.feedback.domain.Sentiment;

public record ClassificationResult(
        FeedbackCategory category,
        Sentiment sentiment,
        String summary
) {}
