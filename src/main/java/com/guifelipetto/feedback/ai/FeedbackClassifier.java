package com.guifelipetto.feedback.ai;

import com.guifelipetto.feedback.dto.ClassificationResult;

public interface FeedbackClassifier {

    ClassificationResult classify(String targetPage, String message);
}
