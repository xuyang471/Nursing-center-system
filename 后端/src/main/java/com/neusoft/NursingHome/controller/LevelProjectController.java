package com.neusoft.NursingHome.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.neusoft.NursingHome.po.LevelProject;
import com.neusoft.NursingHome.po.NursingProject;
import com.neusoft.NursingHome.po.PageResponseBean;
import com.neusoft.NursingHome.po.ResponseBean;
import com.neusoft.NursingHome.service.LevelProjectService;

@RestController
@RequestMapping("/levelproject")
@CrossOrigin("*")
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
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam Integer levelId,
            @RequestParam(required = false) String projectName) {
        return new ResponseBean<>(levelProjectService.pageLevelProjects(current, pageSize, levelId, projectName));
    }
}