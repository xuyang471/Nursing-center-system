package com.neusoft.NursingHome.dao;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.NursingHome.po.LevelProject;

public interface LevelProjectDao extends BaseMapper<LevelProject> {
	
	/**
     * 查询指定护理级别下的所有项目 ID
     */
    @Select("SELECT project_id FROM levelproject WHERE level_id = #{levelId}")
    List<Integer> getProjectIdsByLevelId(@Param("levelId") Integer levelId);
    

//     insert 将护理项目添加到指定的护理级别
    @Insert("INSERT INTO levelproject (level_id, project_id) VALUES (#{levelId}, #{projectId})")
    int add(LevelProject levelProject);


    /**
     * 将指定护理级别下的护理项目移除
     * data LevelProject 对象，包含要移除关联的护理级别 ID 和护理项目 ID
     */
    @Delete("DELETE FROM levelproject WHERE level_id = #{levelId} AND project_id = #{projectId}")
    int removeProjectFromLevel(LevelProject data);

    /**
     * 按护理项目名称模糊搜索，并筛选出在指定护理级别下的护理项目
     * levelId 护理级别 ID
     * name 护理项目名称（支持模糊匹配）
     * @return 不在指定护理级别下的护理项目列表
     */
    List<LevelProject> searchProjectsByName(Integer levelId, String name);
    
    
}
