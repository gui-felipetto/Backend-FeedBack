package com.guifelipetto.feedback.ai;

import com.guifelipetto.feedback.domain.FeedbackCategory;
import com.guifelipetto.feedback.domain.Sentiment;
import com.guifelipetto.feedback.dto.ClassificationResult;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class DeterministicFeedbackClassifier implements FeedbackClassifier {

    private static final List<String> BUG_KEYWORDS = List.of(
            "bug", "erro", "quebrado", "falha", "nao funciona", "broken", "crash", "404", "500"
    );
    private static final List<String> PERFORMANCE_KEYWORDS = List.of(
            "lento", "rapido", "velocidade", "carregamento", "otimizado", "performance", "lag", "fluido"
    );
    private static final List<String> UI_UX_KEYWORDS = List.of(
            "design", "layout", "visual", "bonito", "cores", "interface", "ux", "ui", "responsivo", "navegacao"
    );
    private static final List<String> SUGGESTION_KEYWORDS = List.of(
            "sugestao", "poderia", "seria legal", "adicionar", "incluir", "melhorar", "ideia"
    );
    private static final List<String> CONTENT_KEYWORDS = List.of(
            "conteudo", "texto", "descricao", "projeto", "formacao", "curriculo", "biografia", "informacao"
    );

    private static final List<String> POSITIVE_KEYWORDS = List.of(
            "otimo", "excelente", "adorei", "parabens", "bonito", "limpo", "rapido", "otimizado",
            "incrivel", "muito bom", "moderno", "profissional", "top", "legal", "gostei", "great", "awesome"
    );
    private static final List<String> NEGATIVE_KEYWORDS = List.of(
            "erro", "quebrado", "ruim", "feio", "lento", "falha", "nao funciona", "confuso",
            "pessimo", "bug", "problema", "broken", "bad", "slow"
    );

    @Override
    public ClassificationResult classify(String targetPage, String message) {
        String normalized = normalize(message);

        FeedbackCategory category = detectCategory(normalized);
        Sentiment sentiment = detectSentiment(normalized);
        String summary = buildSummary(targetPage, category, sentiment);

        return new ClassificationResult(category, sentiment, summary);
    }

    private FeedbackCategory detectCategory(String text) {
        if (containsAny(text, BUG_KEYWORDS)) {
            return FeedbackCategory.BUG;
        }
        if (containsAny(text, PERFORMANCE_KEYWORDS)) {
            return FeedbackCategory.PERFORMANCE;
        }
        if (containsAny(text, UI_UX_KEYWORDS)) {
            return FeedbackCategory.UI_UX;
        }
        if (containsAny(text, SUGGESTION_KEYWORDS)) {
            return FeedbackCategory.SUGGESTION;
        }
        if (containsAny(text, CONTENT_KEYWORDS)) {
            return FeedbackCategory.CONTENT;
        }
        return FeedbackCategory.GENERAL;
    }

    private Sentiment detectSentiment(String text) {
        long positiveHits = countHits(text, POSITIVE_KEYWORDS);
        long negativeHits = countHits(text, NEGATIVE_KEYWORDS);

        if (negativeHits > positiveHits) {
            return Sentiment.NEGATIVE;
        }
        if (positiveHits > negativeHits) {
            return Sentiment.POSITIVE;
        }
        return Sentiment.NEUTRAL;
    }

    private String buildSummary(String targetPage, FeedbackCategory category, Sentiment sentiment) {
        String page = (targetPage == null || targetPage.isBlank()) ? "Geral" : targetPage.trim();
        String summary = "Feedback " + sentiment.name().toLowerCase(Locale.ROOT)
                + " em " + page + " (" + category.name() + ")";
        return summary.length() > 200 ? summary.substring(0, 200) : summary;
    }

    private boolean containsAny(String text, List<String> keywords) {
        return keywords.stream().anyMatch(keyword -> matchesWord(text, keyword));
    }

    private long countHits(String text, List<String> keywords) {
        return keywords.stream().filter(keyword -> matchesWord(text, keyword)).count();
    }

    private boolean matchesWord(String text, String keyword) {
        Pattern pattern = Pattern.compile("(?<![a-z0-9])" + Pattern.quote(keyword) + "(?![a-z0-9])");
        return pattern.matcher(text).find();
    }

    private String normalize(String input) {
        if (input == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
