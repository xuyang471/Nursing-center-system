package com.neusoft.NursingHome.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.neusoft.NursingHome.po.CustomerProject;
import com.neusoft.NursingHome.po.PageResponseBean;
import com.neusoft.NursingHome.po.ResponseBean;
import com.neusoft.NursingHome.service.CustomerProjectService;

@RestController
@RequestMapping("/customerproject")
@CrossOrigin("*")
public class CustomerProjectController {

    @Autowired
    private CustomerProjectService customerProjectService;

    /**
     * 查询客户购买的护理项目信息
     * @param customerId 客户的唯一标识符
     * @return 包含客户购买护理项目列表的 ResponseBean
     */
    /**
     * 分页获取客户的护理项目信息，支持模糊搜索
     *
     * @param current 当前页码
     * @param pageSize 每页大小
     * @param customerId 客户 ID
     * @param projectName 护理项目名称（模糊搜索）
     * @return 客户护理项目信息分页结果
     */
    @GetMapping("/projects")
    public PageResponseBean<List<CustomerProject>> getCustomerProjectsByPage(
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam Integer customerId,
            @RequestParam(required = false) String projectName) {
        return customerProjectService.getCustomerProjectsByPage(current, pageSize, customerId, projectName);
    }
    /**
     * 续费，更新剩余数量和到期时间
     * @param customerId 客户的唯一标识符
     * @param projectId 护理项目的唯一标识符
     * @param number 更新后的剩余数量
     * @param deadline 更新后的到期时间
     * @return 更新结果的 ResponseBean
     */
    @PostMapping("/renew")
    public ResponseBean<?> renewNursingProject(
        @RequestParam Integer customerId,
        @RequestParam Integer projectId,
        @RequestParam Integer originalQuantity,
        @RequestParam Integer additionalQuantity,
        @RequestParam String deadline) {
        boolean result = customerProjectService.updateCustomerProjectConfig(customerId, projectId, originalQuantity,additionalQuantity ,deadline);
        return new ResponseBean<>(result);
    }

    @PostMapping("/add")
    public ResponseBean<Boolean> addCustomerProjects(@RequestBody List<CustomerProject> customerProjects) {
        boolean result = customerProjectService.addCustomerProjects(customerProjects);
        return new ResponseBean<>(result);
    }
    /**
     * 根据 customer_id 和 project_id 获取一条 CustomerProject 记录
     * @param customerId 客户的唯一标识符
     * @param projectId 护理项目的唯一标识符
     * @return 包含 CustomerProject 记录的 ResponseBean
     */
    @GetMapping("/project/{customerId}/{projectId}")
    public ResponseBean<CustomerProject> getCustomerProjectByCustomerAndProjectId(
            @PathVariable Integer customerId,
            @PathVariable Integer projectId) {
        CustomerProject project = customerProjectService.getCustomerProjectByCustomerAndProjectId(customerId, projectId);
        return new ResponseBean<>(project);
    }


    @PostMapping("/remove")
    public ResponseBean<Boolean> removeLevel(@RequestParam Integer customerId) {
    	boolean result=customerProjectService.remove(customerId);
        return new ResponseBean<>(result);
    }
}