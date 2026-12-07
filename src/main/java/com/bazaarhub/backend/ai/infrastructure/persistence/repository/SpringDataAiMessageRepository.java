package com.bazaarhub.backend.ai.infrastructure.persistence.repository;

import com.bazaarhub.backend.ai.infrastructure.persistence.entity.AiMessageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataAiMessageRepository extends JpaRepository<AiMessageEntity, Long> {

    List<AiMessageEntity> findByConversationIdOrderByCreatedAtAsc(Long conversationId);

    Page<AiMessageEntity> findByConversationIdOrderByCreatedAtDesc(Long conversationId, Pageable pageable);
}
