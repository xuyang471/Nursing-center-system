package com.neusoft.mainservice.dao;

//MessageDao.java

import com.neusoft.mainservice.po.Message;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageDao {

 // 插入新消息
 @Insert("INSERT INTO message (send, receive, content, status, create_time) " +
         "VALUES (#{send}, #{receive}, #{content}, #{status}, #{createTime})")
 @Options(useGeneratedKeys = true, keyProperty = "id")
 int insert(Message message);

 // 查询用户所有未读消息
 @Select("SELECT * FROM message WHERE receive = #{userId} AND status = 0 ORDER BY create_time DESC")
 List<Message> findUnreadByUserId(Integer userId);

 // 更新消息状态
 @Update("UPDATE message SET status = #{status} WHERE id = #{messageId}")
 int updateStatus(@Param("messageId") Integer messageId, @Param("status") Integer status);

 // 根据ID查询消息
 @Select("SELECT * FROM message WHERE id = #{id}")
 Message findById(Integer id);

 // 查询用户所有消息（分页）
 @Select("SELECT * FROM message WHERE receive = #{userId} ORDER BY create_time DESC")
 List<Message> findByUserId(Integer userId);
 
 // 查询对话历史
 @Select("SELECT * FROM message " +
         "WHERE (send = #{userId1} AND receive = #{userId2}) " +
         "   OR (send = #{userId2} AND receive = #{userId1}) " +
         "ORDER BY create_time DESC")
 List<Message> findConversation(@Param("userId1") Integer userId1, @Param("userId2") Integer userId2);
 
 @Select("SELECT COUNT(*) FROM message WHERE receive = #{receive} AND status = 0")
 int countUnreadByUserId(Integer receive);

 @Select("SELECT COUNT(*) FROM message WHERE receive = #{receive}")
 int countByUserId(Integer receive);

 @Select("SELECT * FROM message WHERE receive = #{receive} ORDER BY create_time DESC LIMIT #{limit}")
 List<Message> findRecentByUserId(@Param("receive") Integer receive, @Param("limit") int limit);

 @Update("UPDATE message SET status = #{status} WHERE receive = #{receive} AND status = 0")
 void updateAllStatus(@Param("receive") Integer receive, @Param("status") Integer status);
}