package com.guifelipetto.feedback.repository;

import com.guifelipetto.feedback.domain.Feedback;
import com.guifelipetto.feedback.domain.FeedbackStatus;
import com.guifelipetto.feedback.domain.Sentiment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {

    Page<Feedback> findByStatusOrderByCreatedAtDesc(FeedbackStatus status, Pageable pageable);

    Page<Feedback> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(FeedbackStatus status);

    long countBySentiment(Sentiment sentiment);
}
