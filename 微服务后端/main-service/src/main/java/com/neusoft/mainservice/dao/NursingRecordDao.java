package com.neusoft.mainservice.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.neusoft.mainservice.po.NursingRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;
@Mapper
public interface NursingRecordDao extends BaseMapper<NursingRecord> {
//	添加护理 记录用baseMapper的insert方法
	
	/**
     * 获取所有的护理记录
     * @return 所有护理记录的列表
     */
    List<NursingRecord> getAllNursingRecords();

    /**
     * 根据客户 ID 获取单个客户的护理记录
     * customerId 客户的唯一标识符
     * @return 该客户的护理记录列表
     */
    List<NursingRecord> getNursingRecordsByCustomerId(Integer customerId);

    /**
     * 根据客户ID和项目ID获取护理记录
     */
    @Select("SELECT * FROM nursingrecord WHERE customer_id = #{customerId} AND project_id = #{projectId}")
    List<NursingRecord> getNursingRecordsByCustomerAndProject(@Param("customerId") Integer customerId, @Param("projectId") Integer projectId);

    /**
     * 根据 ID 逻辑删除护理记录
     *  id 护理记录的唯一标识符
     */
    int deleteNursingRecord(Integer id);

    /**
     * 查询指定护工护理的某个客户的护理记录
     * customerId 客户的唯一标识符
     * userId 护工的唯一标识符
     * @return 符合条件的护理记录列表
     */
    List<NursingRecord> selectByCustomerAndUser(Integer customerId, Integer userId);
    
    @Insert("INSERT INTO nursingrecord (customer_id, project_id, time, number, user_id, status, info) " +
            "VALUES (#{customerId}, #{projectId}, #{time}, 1, #{userId}, 1, #{info})")
    int insert(NursingRecord nursingRecord);
    
    /**
     * 分页查询护理记录
     * @param page 分页对象
     * @param customerId 客户 ID（必选）
     * @param userId 护工 ID（可选）
     * @return 分页结果
     */
    @Select("SELECT * FROM nursingrecord " +
            "WHERE customer_id = #{params.customerId} " +
            "AND (#{params.userId} IS NULL OR user_id = #{params.userId}) " +
            "AND (#{params.startTime} IS NULL OR time >= #{params.startTime}) " )
    IPage<NursingRecord> selectPage(IPage<NursingRecord> page, @Param("params") Map<String, Object> params);

}
