package com.guifelipetto.feedback.dto;

import com.guifelipetto.feedback.domain.FeedbackStatus;
import jakarta.validation.constraints.NotNull;

public record ModerateFeedbackRequest(
        @NotNull(message = "Status de moderação é obrigatório")
        FeedbackStatus status
) {}
