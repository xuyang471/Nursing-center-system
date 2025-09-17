package com.neusoft.NursingHome;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.NursingHome.po.Message;

//MessageWebSocketHandler.java
public class MessageWebSocketHandler extends TextWebSocketHandler {

 private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
 private static  ObjectMapper objectMapper = new ObjectMapper();

 @Override
 public void afterConnectionEstablished(WebSocketSession session) {
     String query = session.getUri().getQuery();
     Map<String, String> params = parseQueryString(query);
     String userId = params.get("userId");
     sessions.put(userId, session);
 }
//解析查询字符串的辅助方法
 private Map<String, String> parseQueryString(String query) {
     Map<String, String> params = new HashMap<>();
     if (query == null || query.isEmpty()) return params;
     
     System.out.println("解析查询字符串: " + query);
     
     String[] pairs = query.split("&");
     for (String pair : pairs) {
         int idx = pair.indexOf("=");
         if (idx > 0) {
             String key = pair.substring(0, idx);
             String value = pair.substring(idx + 1);
             params.put(key, value);
             System.out.println("解析参数: " + key + " = " + value);
         }
     }
     return params;
 }

 @Override
 protected void handleTextMessage(WebSocketSession session, TextMessage message) {
     // 可处理客户端发来的消息（如已读回执）
 }

 @Override
 public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
     sessions.values().remove(session);
 }

 // 向指定用户发送消息
 public static void sendMessageToUser(Integer userId, Message message) {
     WebSocketSession session = sessions.get(userId.toString());
     System.out.println(session);
     if (session != null && session.isOpen()) {
         try {
             String json = objectMapper.writeValueAsString(message);
             session.sendMessage(new TextMessage(json));
             System.out.println("已经发送消息");
         } catch (Exception e) {
             e.printStackTrace();
         }
     }
 }
}
