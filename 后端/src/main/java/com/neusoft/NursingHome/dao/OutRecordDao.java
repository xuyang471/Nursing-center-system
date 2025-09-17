package com.neusoft.NursingHome.dao;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.neusoft.NursingHome.po.OutRecord;

public interface OutRecordDao extends BaseMapper<OutRecord> {

	/**
     * 根据审核状态查询外出记录（分页）
     *
     * @param page     分页信息
     * @param status   审核状态
     * @param name     客户姓名（可选）
     * @return         分页结果
     */
    @Select("""
            SELECT o.*, c.name AS name 
            FROM OutRecord o 
            INNER JOIN Customer c ON o.customer_id = c.customer_id 
            WHERE o.status = #{status} AND c.status IN( 1,2,3)
            AND (#{name} IS NULL OR c.name LIKE CONCAT('%', #{name}, '%'))
            ORDER BY o.out_id DESC
            
            """)
    IPage<OutRecord> selectOutByCheckStatusPage(IPage<OutRecord> page, @Param("status") Integer status, @Param("name") String name);
    
	
	/**
     * 根据审核状态查询外出记录 已经完成审核的
     * @param status 审核状态 (0:已提交, 1:审核通过, 2:审核不通过)
     */
    @Select("""
            SELECT o.*, c.name AS name 
            FROM OutRecord o 
            INNER JOIN Customer c ON o.customer_id = c.customer_id 
            WHERE o.status IN (1, 2) AND c.status IN (1,2,3)
            AND (#{name} IS NULL OR c.name LIKE CONCAT('%', #{name}, '%'))
            ORDER BY o.out_id DESC
            """)
    
    IPage<OutRecord> selectOutByCheckOKPage(IPage<OutRecord> page, @Param("name") String name);

    /**
     * 通过客户姓名模糊查询外出记录
     * @param name 客户姓名
     */
    List<OutRecord> selectOutByName(String name);
    
    /**
     * 根据客户 ID 查询外出记录
     * @param customerId 客户的唯一标识符
     * @return 外出记录列表
     */
    List<OutRecord> getOutRecordsByCustomerId(Integer customerId);

    /**
     * 根据 ID 逻辑删除外出记录
     * @param id 外出记录的唯一标识符
     * @return 删除是否成功
     */
    @Delete("DELETE FROM OutRecord o WHERE o.out_id =#{outId}")
    int deleteOutRecord(@Param("outId") Integer outId);
    
    @Update("UPDATE OutRecord SET status = #{status}, check_reason = #{checkReason},check_time = #{checkTime} WHERE out_id = #{outId}")
    int updateOutRecordStatus(@Param("outId") Integer outId, @Param("status") Integer status, @Param("checkReason") String checkReason,@Param("checkTime") Date checkTime);
    
    @Select("SELECT * FROM outrecord " +
            "WHERE customer_id = #{params.customerId} " +
            "AND (#{params.userId} IS NULL OR user_id = #{params.userId}) " +
            "AND (#{params.startTime} IS NULL OR out_time >= #{params.startTime}) " )
    IPage<OutRecord> pageCustomers(IPage<OutRecord> page, @Param("params") Map<String, Object> params);
    
    /**
     * 更新回院时间
     *
     * @param outId  外出记录 ID
     * @param inTime 回院时间
     * @return 更新是否成功
     */
    @Update("UPDATE outrecord SET in_time = #{inTime} WHERE out_id = #{outId}")
    boolean updateInTime(@Param("outId") Integer outId, @Param("inTime") String inTime);
    
    @Insert("INSERT INTO outrecord (customer_id, user_id, out_reason, out_time, plan_time, people, relationship, tel, status) " +
            "VALUES (#{customerId}, #{userId}, #{outReason}, #{outTime}, #{planTime}, #{people}, #{relationship}, #{tel}, #{status})")
    int insertOutRecord(@Param("customerId") Integer customerId, 
                         @Param("userId") Integer userId, 
                         @Param("outReason") String outReason, 
                         @Param("outTime") Date outTime, 
                         @Param("planTime") Date planTime, 
                         @Param("people") String people, 
                         @Param("relationship") String relationship, 
                         @Param("tel") String tel, 
                         @Param("status") Integer status);


}
