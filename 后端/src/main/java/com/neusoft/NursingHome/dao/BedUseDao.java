package com.neusoft.NursingHome.dao;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.neusoft.NursingHome.po.BedUse;


public interface BedUseDao extends BaseMapper<BedUse> {

//创建床位记录在BaseMapper中有

    /**
     * 更新床位使用记录的结束时间
     * @param id 使用记录ID
     * @param endTime 结束时间
     * @return 更新的记录数
     */
    @Update("update beduse set end_time=#{endTime} where use_id=#{id}")
    int updateBedUsageRecord(Integer id, Date endTime);

    /**
     * 更新床位使用记录状态（逻辑删除）
     * @param id 使用记录ID
     * @param status 新状态（0:历史 1:当前）
     * @return 更新的记录数
     */
    @Update("update beduse set status=#{status} where use_id=#{id}")
    int updateBedUsageRecordStatus(Integer id, Integer status);

    /**
     * 按照状态 status 筛选床位使用记录
     * @param status 状态值（0:历史 1:当前）
     * @return 符合条件的床位使用记录列表
     */
    @Select("select * from beduse where status=#{status}")
    @Results({
            @Result(property="useId",column="use_id"),
            @Result(property="customerId",column="customer_id"),
            @Result(property="beginTime",column="begin_time"),
            @Result(property="endTime",column="end_time"),
            @Result(property="bedId",column="bed_id")
    })
    List<BedUse> getBedUsageRecordsByStatus(Byte status);

    /**
     * 按照客户名称和状态搜索记录
     * @param customerName 客户名称
     * @param status 状态值（0:历史 1:当前）
     * @return 符合条件的床位使用记录列表
     */
    @Select("select bu.*,c.name as customerName from beduse bu join customer c on bu.customer_id=c.customer_id where c.name like concat('%',#{customerName},'%') and bu.status=#{status}")
    @Results({
            @Result(property="useId",column="use_id"),
            @Result(property="customerId",column="customer_id"),
            @Result(property="beginTime",column="begin_time"),
            @Result(property="endTime",column="end_time"),
            @Result(property="bedId",column="bed_id")
    })
    List<BedUse> getBedUsageRecordsByCustomerNameAndStatus(String customerName, Byte status);

    /**
     * 按照入住日期搜索记录
     * @param beginTime 入住日期
     * @return 符合条件的床位使用记录列表
     */
    @Select("select * from beduse where date(begin_time)=#{beginTime}")
    @Results({
            @Result(property="useId",column="use_id"),
            @Result(property="customerId",column="customer_id"),
            @Result(property="beginTime",column="begin_time"),
            @Result(property="endTime",column="end_time"),
            @Result(property="bedId",column="bed_id")
    })
    List<BedUse> getBedUsageRecordsByBeginTime(Date beginTime);

    /**
     * 根据记录id获取一条数据
     * @param id 使用记录ID
     * @return 床位使用记录详情
     */
    @Select("select * from beduse where use_id=#{id}")
    @Results({
            @Result(property="useId",column="use_id"),
            @Result(property="customerId",column="customer_id"),
            @Result(property="beginTime",column="begin_time"),
            @Result(property="endTime",column="end_time"),
            @Result(property="bedId",column="bed_id")
    })
    BedUse getBedUsageRecordById(Integer id);

    /**
     * 根据状态查询护理项目（分页）
     *
     * @param page     分页信息
     * @return         分页结果
     */
    @Select("SELECT bu.*,bi.number,c.name as customerName FROM beduse bu " +
            "left join bedinformation bi on bu.bed_id = bi.bed_id " +
            "left join customer c on bu.customer_id=c.customer_id " +
            "where bu.status = #{status}")
    @Results({
            @Result(property="useId",column="use_id"),
            @Result(property="customerId",column="customer_id"),
            @Result(property="beginTime",column="begin_time"),
            @Result(property="endTime",column="end_time"),
            @Result(property="bedId",column="bed_id")
    })
    IPage<BedUse> page(IPage<BedUse> page, Long status);
    
    @Insert("INSERT INTO beduse (customer_id, begin_time, end_time, bed_id, status) VALUES (#{customerId}, #{beginTime}, #{endTime}, #{bedId}, 1)")
    int insert(BedUse bedRecord);
    
    @Update("UPDATE beduse SET status = 0, end_time = CURRENT_TIMESTAMP WHERE customer_id = #{customerId} AND bed_id = #{bedId}")
    int updateBedUseStatus(@Param("customerId") Integer customerId, @Param("bedId") Integer bedId);
    
    @Select("SELECT bed_id FROM beduse WHERE customer_id = #{customerId} AND status = 1")
    Integer findBedIdByCustomerId(@Param("customerId") Integer customerId);

    @Update("UPDATE beduse SET end_time = #{deadline} WHERE bed_id = #{bedId} AND customer_id = #{customerId} AND status = 1")
    int updateBedUseEndTime(@Param("bedId") Integer bedId, @Param("customerId") Integer customerId, @Param("deadline") Date deadline);

    
    @Select("""
            SELECT * 
            FROM beduse 
            WHERE status = #{status}
              AND (#{customerName} IS NULL OR EXISTS (
                  SELECT 1 FROM customer WHERE beduse.customer_id = customer.customer_id AND customer.name LIKE CONCAT('%', #{customerName}, '%')
              ))
              AND (#{beginTime} IS NULL OR begin_time >= #{beginTime})
            ORDER BY use_id DESC
            """)
    IPage<BedUse> getPageData(IPage<BedUse> page, @Param("status") Integer status, @Param("customerName") String customerName, @Param("beginTime") String beginTime);
    
    @Delete("DELETE FROM beduse WHERE use_id = #{useId}")
    int deleteBedUse(@Param("useId") Integer useId);


}
