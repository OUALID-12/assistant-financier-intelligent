package com.fintech.assistant.repository;

import com.fintech.assistant.model.Conversation;
import com.fintech.assistant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    List<Conversation> findByUserOrderByCreatedAtDesc(User user);

    List<Conversation> findTop10ByUserOrderByCreatedAtDesc(User user);
}
