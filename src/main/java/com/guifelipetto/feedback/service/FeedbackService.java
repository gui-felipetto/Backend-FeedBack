package com.guifelipetto.feedback.service;

import com.guifelipetto.feedback.ai.FeedbackClassifier;
import com.guifelipetto.feedback.domain.Feedback;
import com.guifelipetto.feedback.domain.FeedbackStatus;
import com.guifelipetto.feedback.domain.Sentiment;
import com.guifelipetto.feedback.dto.ClassificationResult;
import com.guifelipetto.feedback.dto.CreateFeedbackRequest;
import com.guifelipetto.feedback.dto.FeedbackResponse;
import com.guifelipetto.feedback.dto.FeedbackStatsResponse;
import com.guifelipetto.feedback.exception.ResourceNotFoundException;
import com.guifelipetto.feedback.repository.FeedbackRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class FeedbackService {

    private final FeedbackRepository repository;
    private final FeedbackClassifier classifier;
    private final Clock clock;

    public FeedbackService(
            FeedbackRepository repository,
            FeedbackClassifier classifier,
            Clock clock
    ) {
        this.repository = repository;
        this.classifier = classifier;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> listApproved(Pageable pageable) {
        return repository.findByStatusOrderByCreatedAtDesc(FeedbackStatus.APPROVED, pageable)
                .map(FeedbackResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> listForModeration(FeedbackStatus status, Pageable pageable) {
        if (status != null) {
            return repository.findByStatusOrderByCreatedAtDesc(status, pageable)
                    .map(FeedbackResponse::from);
        }
        return repository.findAllByOrderByCreatedAtDesc(pageable)
                .map(FeedbackResponse::from);
    }

    @Transactional
    public FeedbackResponse submit(CreateFeedbackRequest request) {
        ClassificationResult classification = classifier.classify(request.targetPage(), request.message());
        Feedback feedback = Feedback.createPending(
                request.authorName(),
                request.targetPage(),
                request.message(),
                classification.category(),
                classification.sentiment(),
                classification.summary(),
                clock.instant()
        );
        return FeedbackResponse.from(repository.save(feedback));
    }

    @Transactional
    public FeedbackResponse moderate(UUID id, FeedbackStatus status) {
        Feedback feedback = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback não encontrado: " + id));
        feedback.moderate(status, clock.instant());
        return FeedbackResponse.from(repository.save(feedback));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Feedback não encontrado: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public FeedbackStatsResponse getStats() {
        return new FeedbackStatsResponse(
                repository.count(),
                repository.countByStatus(FeedbackStatus.APPROVED),
                repository.countByStatus(FeedbackStatus.PENDING),
                repository.countByStatus(FeedbackStatus.REJECTED),
                repository.countBySentiment(Sentiment.POSITIVE),
                repository.countBySentiment(Sentiment.NEUTRAL),
                repository.countBySentiment(Sentiment.NEGATIVE)
        );
    }
}
