package com.neusoft.NursingHome.service;

import java.util.List;

import com.neusoft.NursingHome.po.Message;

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