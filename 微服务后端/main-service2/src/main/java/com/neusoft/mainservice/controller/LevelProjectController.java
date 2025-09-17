package com.neusoft.mainservice.controller;


import com.neusoft.mainservice.po.LevelProject;
import com.neusoft.mainservice.po.NursingProject;
import com.neusoft.mainservice.po.PageResponseBean;
import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.service.LevelProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/levelproject")

public class LevelProjectController {

    @Autowired
    private LevelProjectService levelProjectService;

    /**
     * 获取指定护理级别下的所有护理项目 ID
     * @param levelId 护理级别 ID
     * @return 包含护理项目 ID 列表的 ResponseBean
     */
    @GetMapping("/projects/{levelId}")
    public ResponseBean<List<Integer>> getNursingProjectsByLevel(@PathVariable Integer levelId) {
        List<Integer> projectIds = levelProjectService.getNursingProjectsByLevel(levelId);
        return new ResponseBean<>(projectIds);
    }

    /**
     * 将护理项目添加到指定的护理级别
     * @param levelProject 包含护理级别 ID 和护理项目 ID 的 LevelProject 对象
     * @return 添加结果的 ResponseBean
     */
    @PostMapping("/add")
    public ResponseBean<Boolean> addProjectToLevel(@RequestBody LevelProject levelProject) {
        boolean result = levelProjectService.addProjectToLevel(levelProject);
        return new ResponseBean<>(result);
    }

    /**
     * 将指定护理级别下的护理项目移除
     * @param levelProject 包含护理级别 ID 和护理项目 ID 的 LevelProject 对象
     * @return 移除结果的 ResponseBean
     */
    @PostMapping("/remove")
    public ResponseBean<Boolean> removeProjectFromLevel(@RequestBody LevelProject levelProject) {
        boolean result = levelProjectService.removeProjectFromLevel(levelProject);
        return new ResponseBean<>(result);
    }

    /**
     * 分页查询当前护理级别下的护理项目
     */
    @GetMapping("/page")
    public ResponseBean<PageResponseBean<List<NursingProject>>> pageLevelProjects(
            @RequestParam("current") Long current,
            @RequestParam("pageSize") Long pageSize,
            @RequestParam("levelId") Integer levelId,
            @RequestParam(value = "projectName", required = false) String projectName) {
        return new ResponseBean<>(levelProjectService.pageLevelProjects(current, pageSize, levelId, projectName));
    }
}