package com.guifelipetto.feedback.service;

import com.guifelipetto.feedback.ai.FeedbackClassifier;
import com.guifelipetto.feedback.domain.Feedback;
import com.guifelipetto.feedback.domain.FeedbackCategory;
import com.guifelipetto.feedback.domain.FeedbackStatus;
import com.guifelipetto.feedback.domain.Sentiment;
import com.guifelipetto.feedback.dto.ClassificationResult;
import com.guifelipetto.feedback.dto.CreateFeedbackRequest;
import com.guifelipetto.feedback.dto.FeedbackResponse;
import com.guifelipetto.feedback.exception.ResourceNotFoundException;
import com.guifelipetto.feedback.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository repository;

    @Mock
    private FeedbackClassifier classifier;

    private FeedbackService service;
    private Clock fixedClock;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-06-01T10:00:00Z"), ZoneOffset.UTC);
        service = new FeedbackService(repository, classifier, fixedClock);
    }

    @Test
    void createsPendingFeedbackWithAiClassification() {
        CreateFeedbackRequest request = new CreateFeedbackRequest(
                "Ana Silva",
                "Projetos",
                "Ótimo layout na página de projetos!"
        );
        when(classifier.classify("Projetos", "Ótimo layout na página de projetos!"))
                .thenReturn(new ClassificationResult(FeedbackCategory.UI_UX, Sentiment.POSITIVE, "Elogio ao layout"));
        when(repository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0));

        FeedbackResponse response = service.submit(request);

        ArgumentCaptor<Feedback> captor = ArgumentCaptor.forClass(Feedback.class);
        verify(repository).save(captor.capture());
        Feedback saved = captor.getValue();

        assertThat(saved.getStatus()).isEqualTo(FeedbackStatus.PENDING);
        assertThat(saved.getCategory()).isEqualTo(FeedbackCategory.UI_UX);
        assertThat(saved.getSentiment()).isEqualTo(Sentiment.POSITIVE);
        assertThat(response.status()).isEqualTo(FeedbackStatus.PENDING);
        assertThat(response.aiSummary()).isEqualTo("Elogio ao layout");
    }

    @Test
    void moderatesExistingFeedbackToApproved() {
        UUID id = UUID.randomUUID();
        Feedback existing = Feedback.createPending(
                "Carlos",
                "Home",
                "Muito bom trabalho!",
                FeedbackCategory.GENERAL,
                Sentiment.POSITIVE,
                "Feedback positivo",
                Instant.parse("2026-05-30T10:00:00Z")
        );
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0));

        FeedbackResponse response = service.moderate(id, FeedbackStatus.APPROVED);

        assertThat(response.status()).isEqualTo(FeedbackStatus.APPROVED);
        assertThat(response.moderatedAt()).isEqualTo(fixedClock.instant());
    }

    @Test
    void throwsNotFoundWhenModeratingUnknownFeedback() {
        UUID missingId = UUID.randomUUID();
        when(repository.findById(missingId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.moderate(missingId, FeedbackStatus.APPROVED))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
