package com.guifelipetto.feedback.ai;

import com.guifelipetto.feedback.domain.FeedbackCategory;
import com.guifelipetto.feedback.domain.Sentiment;
import com.guifelipetto.feedback.dto.ClassificationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeterministicFeedbackClassifierTest {

    private DeterministicFeedbackClassifier classifier;

    @BeforeEach
    void setUp() {
        classifier = new DeterministicFeedbackClassifier();
    }

    @Test
    void classifiesPositiveDesignFeedbackAsUiUxAndPositive() {
        ClassificationResult result = classifier.classify(
                "Home",
                "Adorei o design e o layout do portfólio, muito bonito e limpo!"
        );

        assertThat(result.category()).isEqualTo(FeedbackCategory.UI_UX);
        assertThat(result.sentiment()).isEqualTo(Sentiment.POSITIVE);
        assertThat(result.summary()).isNotBlank();
    }

    @Test
    void classifiesBugReportWithNegativeSentiment() {
        ClassificationResult result = classifier.classify(
                "Projetos",
                "Encontrei um erro quebrado ao abrir o link do projeto, página não funciona."
        );

        assertThat(result.category()).isEqualTo(FeedbackCategory.BUG);
        assertThat(result.sentiment()).isEqualTo(Sentiment.NEGATIVE);
    }

    @Test
    void classifiesPerformanceCommentAppropriately() {
        ClassificationResult result = classifier.classify(
                "Projetos",
                "O carregamento está muito rápido e otimizado no celular."
        );

        assertThat(result.category()).isEqualTo(FeedbackCategory.PERFORMANCE);
        assertThat(result.sentiment()).isEqualTo(Sentiment.POSITIVE);
    }

    @Test
    void fallsBackToGeneralAndNeutralForPlainMessage() {
        ClassificationResult result = classifier.classify(
                "Contato",
                "Passei aqui para registrar uma mensagem sobre a página de contato."
        );

        assertThat(result.category()).isEqualTo(FeedbackCategory.GENERAL);
        assertThat(result.sentiment()).isEqualTo(Sentiment.NEUTRAL);
    }
}
