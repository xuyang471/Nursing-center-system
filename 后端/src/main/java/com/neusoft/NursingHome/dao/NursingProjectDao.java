package com.neusoft.NursingHome.dao;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.NursingHome.po.NursingProject;

public interface NursingProjectDao extends BaseMapper<NursingProject> {
	
	
	 /**
     * 逻辑删除护理项目，通过修改删除标志实现
     * projectId 要删除的护理项目的唯一标识符
     */
	@Update("UPDATE nursingproject SET del = 1 WHERE project_id = #{projectId} AND del = 0")
	boolean updateDelById(@Param("projectId") Integer projectId);
    
    /**
     * 根据状态查询护理项目（分页）
     *
     * @param page     分页信息
     * @param status   项目状态
     * @param name     项目名称（可选）
     * @return         分页结果
     */
    @Select("""
            SELECT * 
            FROM nursingproject 
            WHERE status = #{status}
              AND del = 0
              AND (#{projectName} IS NULL OR project_name LIKE CONCAT('%', #{projectName}, '%'))
            """)
    IPage<NursingProject> selectProjectByStatusPage(IPage<NursingProject> page, @Param("status") Integer status, @Param("projectName") String projectName);

    /**
     * 通过护理项目名称模糊查询
     * name 护理项目名称（支持模糊匹配）
     * 匹配的护理项目列表
     */
    List<NursingProject> selectByName(String name);
    
    @Insert("INSERT INTO nursingproject (project_name, number, project_info, money, cycle, num, status, del) " +
            "VALUES (#{projectName}, #{number}, #{projectInfo}, #{money}, #{cycle}, #{num}, #{status}, 0)")
    int insertNursingProject(NursingProject nursingProject);
    
    @Select("SELECT * FROM nursingproject WHERE project_id = #{projectId}")
    NursingProject selectById(@Param("projectId") Integer projectId);
    
    @Update("UPDATE nursingproject " +
            "SET project_name = #{projectName}, " +
            "number = #{number}, " +
            "project_info = #{projectInfo}, " +
            "money = #{money}, " +
            "cycle = #{cycle}, " +
            "num = #{num}, " +
            "status = #{status} " +
            "WHERE project_id = #{projectId} AND del = 0")
    boolean updateNursingProject(NursingProject nursingProject);
    
    @Select("<script>" +
            "SELECT * " +
            "FROM nursingproject np " +
            "WHERE np.del = 0 " +
            "AND np.status = 1 " +
            "<if test='projectIds != null and projectIds.size() > 0'>" +
            "   AND np.project_id IN " +
            "   <foreach collection='projectIds' item='item' open='(' separator=',' close=')'>" +
            "       #{item} " +
            "   </foreach> " +
            "</if>" +
            "<if test='projectName != null and projectName != \"\"'> " +
            "   AND np.project_name LIKE CONCAT('%', #{projectName}, '%') " +
            "</if> " +
            "</script>")
    IPage<NursingProject> selectByProjectIdsAndName(
            IPage<NursingProject> page,
            @Param("projectIds") List<Integer> projectIds,
            @Param("projectName") String projectName);
    
    @Select("<script>" +
            "SELECT * " +
            "FROM nursingproject np " +
            "WHERE np.del = 0 " +
            "  AND np.status = 1 " + // 添加 status = 1 的条件
            "  AND np.project_id NOT IN (" +
            "    SELECT project_id " +
            "    FROM levelproject " +
            "    WHERE level_id = #{levelId}" +
            "  )" +
            "  <if test='projectName != null and projectName != \"\"'>" +
            "    AND np.project_name LIKE CONCAT('%', #{projectName}, '%')" +
            "  </if>" +
            "</script>")
    List<NursingProject> getProjectsNotInLevel(
            @Param("levelId") Integer levelId,
            @Param("projectName") String projectName);
    
    @Select("SELECT COUNT(*) FROM nursingproject WHERE del = 0")
    Long countActiveNursingProjects();

    
}