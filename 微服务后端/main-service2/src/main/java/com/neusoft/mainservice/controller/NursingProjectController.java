package com.neusoft.mainservice.controller;

import com.neusoft.mainservice.po.NursingProject;
import com.neusoft.mainservice.po.PageResponseBean;
import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.service.NursingProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/nursingproject")

public class NursingProjectController {

    @Autowired
    private NursingProjectService nursingProjectService;

    /**
     * 根据状态查询护理项目（分页）
     *
     * @param current  当前页码
     * @param pageSize 每页大小
     * @param status   项目状态
     * @param name     项目名称（可选）
     * @return 分页结果
     */
    @GetMapping("/page")
    public PageResponseBean<List<NursingProject>> pageNursingProjectsByStatus(
            @RequestParam("current") Long current,
            @RequestParam("pageSize") Long pageSize,
            @RequestParam("status") Integer status,
            @RequestParam(value = "projectName", required = false) String projectName) {
        return nursingProjectService.pageNursingProjectsByStatus(current, pageSize, status, projectName);
    }

    /**
     * 添加新的护理项目
     * @param nursingProject 护理项目对象
     * @return 添加结果的 ResponseBean
     */
    @PostMapping("/add")
    public ResponseBean<Boolean> addNursingProject(@RequestBody NursingProject nursingProject) {
        boolean result = nursingProjectService.addNursingProject(nursingProject);
        return new ResponseBean<>(result);
    }

    /**
     * 更新护理项目信息
     * @param nursingProject 更新后的护理项目对象
     * @return 更新结果的 ResponseBean
     */
    @PutMapping("/update")
    public ResponseBean<Boolean> updateNursingProject(@RequestBody NursingProject nursingProject) {
        boolean result = nursingProjectService.updateNursingProject(nursingProject);
        return new ResponseBean<>(result);
    }


    @GetMapping("/name")
    public ResponseBean<NursingProject> getNursingProjectById(@RequestParam("projectId") Integer projectId) {
    	NursingProject project = nursingProjectService.getNursingProjectById(projectId);
        return new ResponseBean<>(project);
}

    /**
     * 逻辑删除护理项目
     * @param projectId 护理项目的唯一标识符
     * @return 删除结果的 ResponseBean
     */
    @DeleteMapping("/delete/{projectId}")
    public ResponseBean<Boolean> deleteNursingProject(@PathVariable("projectId") Integer projectId) {
        boolean result = nursingProjectService.deleteNursingProject(projectId);
        return new ResponseBean<>(result);
    }



    /**
     * 通过护理项目名称模糊查询
     * @param name 护理项目名称（支持模糊匹配）
     * @return 包含匹配的护理项目列表的 ResponseBean
     */
    @GetMapping("/searchByName/{name}")
    public ResponseBean<List<NursingProject>> searchNursingProjectsByName(@PathVariable("name") String name) {
        List<NursingProject> projects = nursingProjectService.searchNursingProjectsByName(name);
        return new ResponseBean<>(projects);
    }
    
    /**
     * 获取不在当前护理级别下的护理项目
     *
     * @param levelId   当前护理级别 ID
     * @param projectName 项目名称（可选，用于模糊查询）
     * @return 包含护理项目的响应对象
     */
    @GetMapping("/notInLevel")
    public ResponseBean<List<NursingProject>> getProjectsNotInLevel(
            @RequestParam Integer levelId,
            @RequestParam(required = false) String projectName) {
        
    	List<NursingProject> projects= nursingProjectService.getProjectsNotInLevel(levelId, projectName);
        
    	return new ResponseBean<>(projects);
    }

}