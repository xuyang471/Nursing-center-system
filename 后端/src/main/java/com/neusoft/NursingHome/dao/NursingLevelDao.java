package com.neusoft.NursingHome.dao;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.NursingHome.po.NursingLevel;

public interface NursingLevelDao extends BaseMapper<NursingLevel> {

    
//    返回所有的护理级别 baseMapper中selectList
    
//    insert 新增护理级别
    
    /**
     * 更新护理级别的状态
     * id 护理级别的唯一标识符
     * status 新的状态值（0:停用 1:启用）
     */
	@Update("UPDATE nursinglevel SET status = #{status} WHERE level_id = #{levelId}")
	int updateNursingLevelStatus(@Param("levelId") Integer levelId, @Param("status") Integer status);
    
    /**
     * 根据状态查询护理级别
     * @param status 状态值（0:停用 1:启用）
     * @return 符合条件的护理级别列表
     */

    @Select("SELECT * FROM nursinglevel WHERE status = #{status}")
    List<NursingLevel> selectByStatus(Integer status);
    
    @Insert("INSERT INTO nursinglevel (level_name, status) VALUES (#{levelName}, #{status})")
    int add(NursingLevel nursingLevel);
    
    @Select("SELECT * FROM nursinglevel WHERE level_id = #{levelId}")
    NursingLevel getLevel(@Param("levelId") Integer levelId);

}
