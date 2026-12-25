package com.ivanfranchin.bitcoinclient.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import com.ivanfranchin.bitcoinclient.websocket.ChatMessage;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(UIController.class)
class UIControllerChatTests {

  @Autowired private UIController uiController;

  @MockitoBean private SimpMessagingTemplate simpMessagingTemplate;

  @Test
  void testAddChatCommentBroadcastsWhenToUserIsEmpty() {
    ChatMessage chatMessage = new ChatMessage("user1", "", "hello everyone", Instant.now());

    uiController.addChatComment(chatMessage);

    verify(simpMessagingTemplate).convertAndSend(eq("/topic/chat-messages"), eq(chatMessage));
  }

  @Test
  void testAddChatCommentSendsPrivateMessageWhenToUserIsSet() {
    ChatMessage chatMessage = new ChatMessage("user1", "user2", "hello user2", Instant.now());

    uiController.addChatComment(chatMessage);

    verify(simpMessagingTemplate)
        .convertAndSendToUser(eq("user2"), eq("/topic/chat-messages"), eq(chatMessage));
  }
}
