package com.neusoft.mainservice.service;

import com.neusoft.mainservice.po.Message;

import java.util.List;



//MessageService.java
public interface MessageService {
 void sendMessage(Message message);
 List<Message> getUnreadMessages(Integer userId);
 void markAsRead(Integer messageId);
 int getUnreadMessageCount(Integer receive);
 int getTotalMessageCount(Integer receive);
 List<Message> getRecentMessages(Integer receive, int limit);
 void markAllMessagesRead(Integer receive);
}