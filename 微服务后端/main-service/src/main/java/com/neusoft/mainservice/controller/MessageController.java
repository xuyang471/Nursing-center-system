package com.neusoft.mainservice.controller;

import com.neusoft.mainservice.po.Message;
import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/messages")

public class MessageController {
 
 @Autowired
 private MessageService messageService;

 // 发送消息（护工申请/管理员分配）
 @PostMapping("/send")
 public ResponseBean<?> sendMessage(@RequestBody Message message) {
     messageService.sendMessage(message);
     return new ResponseBean<>("消息发送成功");
 }

 // 获取未读消息
 @GetMapping("/unread/{userId}")
 public ResponseBean<List<Message>> getUnreadMessages(@PathVariable("userId") Integer userId) {
     return new ResponseBean<>(messageService.getUnreadMessages(userId));
 }

 // 标记为已读
 @PutMapping("/read/{messageId}")
 public ResponseBean<?> markAsRead(@PathVariable("messageId") Integer messageId) {
     messageService.markAsRead(messageId);
     return new ResponseBean<>(200,"已标记为已读");
 }
 
//MessageController.java

@GetMapping("/count")
public ResponseBean<Map<String, Integer>> getMessageCount(@RequestParam("receive") Integer receive) {
  int unreadCount = messageService.getUnreadMessageCount(receive);
  int totalCount = messageService.getTotalMessageCount(receive);
  
  Map<String, Integer> result = new HashMap<>();
  result.put("unreadCount", unreadCount);
  result.put("totalCount", totalCount);
  
  return new ResponseBean<>(result);
}

@GetMapping("/recent")
public ResponseBean<List<Message>> getRecentMessages(
      @RequestParam("receive") Integer receive,
      @RequestParam(value = "limit", defaultValue = "5") int limit) {
  
  List<Message> messages = messageService.getRecentMessages(receive, limit);
  return new ResponseBean<>(messages);
}

@PutMapping("/mark-all-read")
public ResponseBean<?> markAllMessagesRead(@RequestParam("receive") Integer receive) {
  messageService.markAllMessagesRead(receive);
  return new ResponseBean<>("所有消息已标记为已读");
}
}