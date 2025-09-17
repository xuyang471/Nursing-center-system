package com.neusoft.mainservice.controller;

import com.neusoft.mainservice.po.NursingLevel;
import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.service.NursingLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/nursinglevel")

public class NursingLevelController {

    @Autowired
    private NursingLevelService nursingLevelService;


    /**
     * 添加新的护理级别
     * @param nursingLevel 护理级别对象
     * @return 添加结果的 ResponseBean
     */
    @PostMapping("/add")
    public ResponseBean<Boolean> addNursingLevel(@RequestBody NursingLevel nursingLevel) {
        boolean result = nursingLevelService.addNursingLevel(nursingLevel);
        return new ResponseBean<>(result);
    }

    /**
     * 更新护理级别的状态
     * @param levelId 护理级别的唯一标识符
     * @param status 新的状态值（0:停用 1:启用）
     * @return 更新结果的 ResponseBean
     */
    @PostMapping("/status")
    public ResponseBean<Boolean> updateNursingLevelStatus(
    		@RequestParam("levelId") Integer levelId,
    		@RequestParam("status") Integer status) {
        boolean result = nursingLevelService.updateNursingLevelStatus(levelId, status);
        return new ResponseBean<>(result);
    }

    /**
     * 根据状态查询护理级别
     * @param status 状态值（0:停用 1:启用）
     * @return 包含符合条件的护理级别列表的 ResponseBean
     */
    @GetMapping("/search")
    public ResponseBean<List<NursingLevel>> getNursingLevelsByStatus(@RequestParam("status") Integer status) {
        List<NursingLevel> nursingLevels = nursingLevelService.getNursingLevelsByStatus(status);
        return new ResponseBean<>(nursingLevels);
    }
    /**
     * 根据护理级别 ID 查询护理级别名称
     *
     * @param levelId 护理级别 ID
     * @return 护理级别名称
     */
    @GetMapping("/name")
    public ResponseBean<NursingLevel> getLevelNameById(@RequestParam("levelId") Integer levelId) {
    	NursingLevel level = nursingLevelService.getLevel(levelId);
    	return new ResponseBean<>(level);
    }
        
}