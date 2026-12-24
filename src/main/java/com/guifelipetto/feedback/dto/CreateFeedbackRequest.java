package com.guifelipetto.feedback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateFeedbackRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 80, message = "Nome deve ter no máximo 80 caracteres")
        String authorName,

        @NotBlank(message = "Tela ou seção alvo é obrigatória")
        @Size(max = 60, message = "Tela alvo deve ter no máximo 60 caracteres")
        String targetPage,

        @NotBlank(message = "Mensagem é obrigatória")
        @Size(min = 5, max = 500, message = "Mensagem deve ter entre 5 e 500 caracteres")
        String message
) {}
