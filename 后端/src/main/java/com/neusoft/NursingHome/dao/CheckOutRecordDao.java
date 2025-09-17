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
import com.neusoft.NursingHome.po.CheckOutRecord;

public interface CheckOutRecordDao extends BaseMapper<CheckOutRecord> {
	

    /**
     * 通过客户姓名模糊查询外出记录
     * @param name 客户姓名
     */
    List<CheckOutRecord> selectOutByName(String name);
    
    /**
     * 根据审核状态查询退住记录（分页）
     *
     * @param page     分页信息
     * @param status   审核状态
     * @param name     客户姓名（可选）
     * @return         分页结果
     */
    @Select("""
            SELECT cr.*, c.name AS name 
            FROM CheckOutRecord cr 
            INNER JOIN Customer c ON cr.customer_id = c.customer_id 
            WHERE cr.status = #{status} AND c.status BETWEEN 1 AND 3
            AND (#{name} IS NULL OR c.name LIKE CONCAT('%', #{name}, '%'))
            ORDER BY cr.checkout_id DESC
            """)
    IPage<CheckOutRecord> selectCheckOutByCheckStatusPage(IPage<CheckOutRecord> page, @Param("status") Integer status, @Param("name") String name);

    /**
     * 查询已审核的退住记录（分页）
     *
     * @param page     分页信息
     * @param name     客户姓名（可选）
     * @return         分页结果
     */
    @Select("""
            SELECT cr.*, c.name AS name 
            FROM CheckOutRecord cr 
            JOIN Customer c ON cr.customer_id = c.customer_id 
            WHERE cr.status IN (1, 2) AND c.status BETWEEN 1 AND 3
            AND (#{name} IS NULL OR c.name LIKE CONCAT('%', #{name}, '%'))
            ORDER BY cr.checkout_id DESC
            """)
    IPage<CheckOutRecord> selectCheckOutByCheckOKPage(IPage<CheckOutRecord> page, @Param("name") String name);

    /**
     * 更新退住记录的审核状态、审核理由和审核时间
     *
     * @param checkoutId 退住记录 ID
     * @param status     审核状态
     * @param checkReason 审核理由
     * @param checkTime  审核时间
     * @return           影响的行数
     */
    @Update("""
            UPDATE CheckOutRecord 
            SET status = #{status}, 
                check_reason = #{checkReason}, 
                check_time = #{checkTime} 
            WHERE checkout_id = #{checkoutId}
            """)
    int updateCheckOutRecordStatus(@Param("checkoutId") Integer checkoutId, 
                                  @Param("status") Integer status, 
                                  @Param("checkReason") String checkReason,
                                  @Param("checkTime") Date checkTime);
    
    @Select("SELECT * FROM CheckOutRecord " +
            "WHERE customer_id = #{params.customerId} " +
            "AND (#{params.userId} IS NULL OR user_id = #{params.userId}) " +
            "AND (#{params.startTime} IS NULL OR checkout_time >= #{params.startTime})"+
            "ORDER BY checkout_id DESC"
            )
    
    IPage<CheckOutRecord> pageCheckOutRecords(IPage<CheckOutRecord> page, @Param("params") Map<String, Object> params);
    
    @Delete("DELETE FROM CheckOutRecord o WHERE o.checkout_id =#{checkoutId}")
    int deleteOutRecord(@Param("checkoutId") Integer checkoutId);
    
    @Insert("INSERT INTO checkoutrecord (customer_id, checkout_type, checkout_reason, checkout_time, status,user_id) " +
            "VALUES (#{customerId}, #{checkoutType}, #{checkoutReason}, #{checkoutTime}, #{status},#{userId})")
    int insertCheckoutRecord(@Param("customerId") Integer customerId, 
    						 @Param("userId") Integer userId, 
                             @Param("checkoutType") Integer checkoutType, 
                             @Param("checkoutReason") String checkoutReason, 
                             @Param("checkoutTime") Date checkoutTime, 
                             @Param("status") Integer status);


}
