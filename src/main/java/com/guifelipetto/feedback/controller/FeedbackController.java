package com.guifelipetto.feedback.controller;

import com.guifelipetto.feedback.dto.CreateFeedbackRequest;
import com.guifelipetto.feedback.dto.FeedbackResponse;
import com.guifelipetto.feedback.dto.FeedbackStatsResponse;
import com.guifelipetto.feedback.exception.RateLimitExceededException;
import com.guifelipetto.feedback.security.RateLimiterService;
import com.guifelipetto.feedback.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/feedbacks")
@Tag(name = "Feedbacks Públicos", description = "Envio e consulta de feedbacks aprovados")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final RateLimiterService rateLimiterService;

    public FeedbackController(FeedbackService feedbackService, RateLimiterService rateLimiterService) {
        this.feedbackService = feedbackService;
        this.rateLimiterService = rateLimiterService;
    }

    @GetMapping
    @Operation(summary = "Listar feedbacks aprovados")
    public Page<FeedbackResponse> listApproved(@PageableDefault(size = 20) Pageable pageable) {
        return feedbackService.listApproved(pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar novo feedback (entra como pendente para moderação)")
    public FeedbackResponse submit(
            @Valid @RequestBody CreateFeedbackRequest request,
            HttpServletRequest httpRequest
    ) {
        String clientIp = resolveClientIp(httpRequest);
        if (!rateLimiterService.tryConsume(clientIp)) {
            throw new RateLimitExceededException("Muitos feedbacks enviados em sequência. Tente novamente em instantes.");
        }
        return feedbackService.submit(request);
    }

    @GetMapping("/stats")
    @Operation(summary = "Obter estatísticas agregadas de feedbacks")
    public FeedbackStatsResponse getStats() {
        return feedbackService.getStats();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
