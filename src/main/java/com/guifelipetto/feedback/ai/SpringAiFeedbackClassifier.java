package com.guifelipetto.feedback.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guifelipetto.feedback.dto.ClassificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
@ConditionalOnProperty(prefix = "app.ai", name = "enabled", havingValue = "true")
@ConditionalOnBean(ChatModel.class)
public class SpringAiFeedbackClassifier implements FeedbackClassifier {

    private static final Logger log = LoggerFactory.getLogger(SpringAiFeedbackClassifier.class);

    private static final String SYSTEM_PROMPT = """
            Você classifica feedbacks de um portfólio de engenharia de software.
            Responda APENAS com JSON válido no formato:
            {"category":"UI_UX|PERFORMANCE|CONTENT|BUG|SUGGESTION|GENERAL","sentiment":"POSITIVE|NEUTRAL|NEGATIVE","summary":"resumo curto em português com no máximo 160 caracteres"}
            """;

    private final ChatClient chatClient;
    private final DeterministicFeedbackClassifier fallback;
    private final ObjectMapper objectMapper;

    public SpringAiFeedbackClassifier(
            ChatModel chatModel,
            DeterministicFeedbackClassifier fallback,
            ObjectMapper objectMapper
    ) {
        this.chatClient = ChatClient.builder(chatModel).build();
        this.fallback = fallback;
        this.objectMapper = objectMapper;
    }

    @Override
    public ClassificationResult classify(String targetPage, String message) {
        try {
            String content = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user("Página: " + targetPage + "\nMensagem: " + message)
                    .call()
                    .content();

            if (content == null || content.isBlank()) {
                return fallback.classify(targetPage, message);
            }

            ClassificationResult parsed = objectMapper.readValue(content.trim(), ClassificationResult.class);
            if (parsed.category() == null || parsed.sentiment() == null) {
                return fallback.classify(targetPage, message);
            }
            return parsed;
        } catch (Exception ex) {
            log.warn("Spring AI classification failed; falling back to deterministic classifier: {}", ex.getMessage());
            return fallback.classify(targetPage, message);
        }
    }
}
