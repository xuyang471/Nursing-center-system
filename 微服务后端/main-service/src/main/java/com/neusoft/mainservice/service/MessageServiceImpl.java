package com.neusoft.mainservice.service;

import com.neusoft.mainservice.MessageWebSocketHandler;
import com.neusoft.mainservice.dao.MessageDao;
import com.neusoft.mainservice.po.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {
    
    @Autowired
    private MessageDao messageMapper; // 需创建Mapper
    
    @Override
    @Transactional
    public void sendMessage(Message message) {
        message.setCreateTime(new Date());
        message.setStatus(0); // 未读
        messageMapper.insert(message);
        
        // 实时推送
        MessageWebSocketHandler.sendMessageToUser(message.getReceive(), message);
    }

    @Override
    public List<Message> getUnreadMessages(Integer userId) {
        return messageMapper.findUnreadByUserId(userId);
    }

    @Override
    public void markAsRead(Integer messageId) {
        messageMapper.updateStatus(messageId, 1);
    }
    @Override
    public int getUnreadMessageCount(Integer receive) {
        return messageMapper.countUnreadByUserId(receive);
    }

    @Override
    public int getTotalMessageCount(Integer receive) {
        return messageMapper.countByUserId(receive);
    }

    @Override
    public List<Message> getRecentMessages(Integer receive, int limit) {
        return messageMapper.findRecentByUserId(receive, limit);
    }

    @Override
    public void markAllMessagesRead(Integer receive) {
    	messageMapper.updateAllStatus(receive, 1);
    }
}