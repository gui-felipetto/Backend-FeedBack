package com.guifelipetto.feedback.controller;

import com.guifelipetto.feedback.domain.FeedbackStatus;
import com.guifelipetto.feedback.dto.FeedbackResponse;
import com.guifelipetto.feedback.dto.ModerateFeedbackRequest;
import com.guifelipetto.feedback.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/feedbacks")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Moderação de Feedbacks (Admin)", description = "Gestão administrativa de feedbacks")
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    public AdminFeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping
    @Operation(summary = "Listar todos os feedbacks com filtro opcional de status")
    public Page<FeedbackResponse> listAll(
            @RequestParam(required = false) FeedbackStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return feedbackService.listForModeration(status, pageable);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Aprovar ou rejeitar um feedback")
    public FeedbackResponse moderate(
            @PathVariable UUID id,
            @Valid @RequestBody ModerateFeedbackRequest request
    ) {
        return feedbackService.moderate(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir um feedback")
    public void delete(@PathVariable UUID id) {
        feedbackService.delete(id);
    }
}
