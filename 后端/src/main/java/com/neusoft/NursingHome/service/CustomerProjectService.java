package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.NursingHome.po.CustomerProject;
import com.neusoft.NursingHome.po.PageResponseBean;

public interface CustomerProjectService {


	/**
     * 分页获取客户的护理项目信息，支持模糊搜索
     *
     * @param current 当前页码
     * @param pageSize 每页大小
     * @param customerId 客户 ID
     * @param projectName 护理项目名称（模糊搜索）
     * @return 客户护理项目信息分页结果
     */
    PageResponseBean<List<CustomerProject>> getCustomerProjectsByPage(Long current, Long pageSize, Integer customerId, String projectName);
        
    /**
     * 续费，更新剩余数量和到期时间
     * @param customerId 客户的唯一标识符
     * @param projectId 护理项目的唯一标识符
     * @param number 更新后的剩余数量
     * @param deadline 更新后的到期时间
     * @return 更新是否成功
     */
    boolean updateCustomerProjectConfig(Integer customerId, Integer projectId, 
    		 Integer originalQuantity,
    	        Integer additionalQuantity, String deadline);

    /**
     * 批量添加客户护理项目
     * @param customerProjects 客户护理项目列表
     * @return 添加是否成功
     */
    boolean addCustomerProjects(List<CustomerProject> customerProjects);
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
    boolean updateRemainingQuantity(Integer customerId, Integer projectId);
    boolean remove(Integer customerId);
}