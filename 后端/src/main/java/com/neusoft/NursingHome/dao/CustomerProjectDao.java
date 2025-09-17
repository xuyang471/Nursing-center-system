package com.neusoft.NursingHome.dao;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.neusoft.NursingHome.po.CustomerProject;

public interface CustomerProjectDao extends BaseMapper<CustomerProject> {
//	批量添加客户护理项目 baseMapper中有insertBatch 
	
	@Select("""
            SELECT 
                cp.id,
                cp.customer_id,
                cp.project_id,
                cp.status,
                cp.remaining,
                cp.buy_time,
                cp.deadline,
                cp.level_id,
                c.name AS customer_name,
                nl.level_name,
                np.project_name,
                np.project_info,
                np.money,
                np.cycle,
                np.num
            FROM 
                customerproject cp
            LEFT JOIN 
                customer c ON cp.customer_id = c.customer_id
            LEFT JOIN 
                nursinglevel nl ON cp.level_id = nl.level_id
            LEFT JOIN 
                nursingproject np ON cp.project_id = np.project_id
            WHERE 
                cp.customer_id = #{customerId}
                AND (#{projectName} IS NULL OR np.project_name LIKE CONCAT('%', #{projectName}, '%'))
            """)
    IPage<CustomerProject> getCustomerProjectsByPage(@Param("page") IPage<CustomerProject> page,
                                                            @Param("customerId") Integer customerId,
                                                            @Param("projectName") String projectName);

    /**
     * 续费，更新剩余数量和到期时间
     * customerId 客户的唯一标识符
     * projectId 护理项目的唯一标识符
     * number 更新后的剩余数量
     * deadline 更新后的到期时间
     */
	@Update("UPDATE customerproject " +
            "SET remaining = #{remaining}, " +
            "deadline = #{deadline}, " +
            "status = 1 " +
            "WHERE customer_id = #{customerId} AND project_id = #{projectId}")
    int updateCustomerProjectConfig(Integer customerId, Integer projectId, Integer remaining, String deadline);
    /**
     * 根据 customer_id 和 project_id 获取一条 CustomerProject 记录
     * @param customerId 客户的唯一标识符
     * @param projectId 护理项目的唯一标识符
     * @return 匹配的 CustomerProject 记录
     */
    CustomerProject getCustomerProjectByCustomerAndProjectId(Integer customerId, Integer projectId);

    /**
     * 根据 customer_id 和 project_id 修改剩余数量
     * @param customerId 客户的唯一标识符
     * @param projectId 护理项目的唯一标识符
     * @param number 更新后的剩余数量
     * @return 更新是否成功
     */
    boolean updateCustomerProjectQuantity(Integer customerId, Integer projectId, Integer number);
    



        @Insert("<script>" +
                "INSERT INTO customerproject (customer_id, project_id, remaining, buy_time, deadline, status, level_id)" +
                " VALUES " +
                "<foreach collection='customerProjects' item='cp' separator=','>" +
                "(#{cp.customerId}, #{cp.projectId}, #{cp.remaining}, #{cp.buyTime}, #{cp.deadline}, #{cp.status}, #{cp.levelId})" +
                "</foreach>" +
                "</script>")
        int addCustomerProjects(@Param("customerProjects") List<CustomerProject> customerProjects);
        
        @Delete("DELETE FROM customerproject WHERE customer_id = #{customerId}")
        int remove(@Param("customerId") int customerId);
        
        @Update("UPDATE customerproject SET remaining = remaining - 1 WHERE customer_id = #{customerId} AND project_id = #{projectId}")
        int updateRemainingQuantity(@Param("customerId") Integer customerId, @Param("projectId") Integer projectId);


}
