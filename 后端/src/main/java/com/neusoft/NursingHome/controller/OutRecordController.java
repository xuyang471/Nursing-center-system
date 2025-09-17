package com.neusoft.NursingHome.controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.neusoft.NursingHome.po.OutRecord;
import com.neusoft.NursingHome.po.PageResponseBean;
import com.neusoft.NursingHome.po.ResponseBean;
import com.neusoft.NursingHome.service.OutRecordService;

@RestController
@RequestMapping("/outrecord")
@CrossOrigin("*")
public class OutRecordController {

    @Autowired
    private OutRecordService outRecordService;


 // Controller 层
    @GetMapping("/page")
    public PageResponseBean<List<OutRecord>> pageOutRecordsByStatus(
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam Integer status,
            @RequestParam(required = false) String name) {
        return outRecordService.pageOutRecordsByStatus(current, pageSize, status, name);
    }
    
    @GetMapping("/okpage")
    public PageResponseBean<List<OutRecord>> pageOutRecordsByOKStatus(
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam(required = false) String name) {
        return outRecordService.pageOutRecordsByOKStatus(current, pageSize, name);
    }

    /**
     * 通过客户姓名模糊查询外出记录
     * @param name 客户姓名
     * @return 包含符合条件的外出记录列表的 ResponseBean
     */
    @GetMapping("/searchByName/{name}")
    public ResponseBean<List<OutRecord>> searchOutRecordsByName(@PathVariable String name) {
        List<OutRecord> outRecords = outRecordService.searchOutRecordsByName(name);
        return new ResponseBean<>(outRecords);
    }

    /**
     * 添加外出记录
     * @param outRecord 外出记录对象
     * @return 添加结果的 ResponseBean
     */
    @PostMapping("/add")
    public ResponseBean<Boolean> addOutRecord(@RequestBody Map<String, Object> map) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        OutRecord record = new OutRecord();
        try {
            if(map.get("outTime") != null) {
                record.setOutTime(sdf.parse(map.get("outTime").toString()));
            }
            if(map.get("planTime") != null) {
                record.setPlanTime(sdf.parse(map.get("planTime").toString()));
            }
        } catch (Exception e) {
            return new ResponseBean<>(500, "时间格式错误");
        }
        if(map.get("customerId") != null) record.setCustomerId(Integer.parseInt(map.get("customerId").toString()));
        if(map.get("userId") != null) record.setUserId(Integer.parseInt(map.get("userId").toString()));
        if(map.get("outReason") != null) record.setOutReason(map.get("outReason").toString());
        if(map.get("people") != null) record.setPeople(map.get("people").toString());
        if(map.get("relationship") != null) record.setRelationship(map.get("relationship").toString());
        if(map.get("tel") != null) record.setTel(map.get("tel").toString());
        if(map.get("status") != null) record.setStatus(Integer.parseInt(map.get("status").toString()));
        boolean result = outRecordService.addOutRecord(record);
        return new ResponseBean<>(result);
    }

    /**
     * 更新外出记录
     * @param outRecord 更新后的外出记录对象
     * @return 更新结果的 ResponseBean
     */
    @PostMapping("/update")
    public ResponseBean<Boolean> updateOutRecord(@RequestBody OutRecord outRecord) {
        boolean result =  outRecordService.updateOutRecordStatus(
                outRecord.getOutId(),
                outRecord.getStatus(),
                outRecord.getCheckReason(),
                outRecord.getCheckTime());
        return new ResponseBean<>(result);
    }

    /**
     * 根据客户 ID 查询外出记录
     * @param customerId 客户的唯一标识符
     * @return 包含符合条件的外出记录列表的 ResponseBean
     */
    @GetMapping("/customer/{customerId}")
    public ResponseBean<List<OutRecord>> getOutRecordsByCustomerId(@PathVariable Integer customerId) {
        List<OutRecord> outRecords = outRecordService.getOutRecordsByCustomerId(customerId);
        return new ResponseBean<>(outRecords);
    }

    /**
     * 根据 ID 逻辑删除外出记录
     * @param id 外出记录的唯一标识符
     * @return 删除结果的 ResponseBean
     */
    @PostMapping("/delete")
    public ResponseBean<Boolean> deleteOutRecord(@RequestParam Integer outId) {
        boolean result = outRecordService.deleteOutRecord(outId);
        return new ResponseBean<>(result);
    }
    
    @GetMapping("/customerpage")
    public PageResponseBean<List<OutRecord>> pageCustomers(
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam Integer customerId,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")Date startTime) { 
    	
        return outRecordService.pageCustomers(current, pageSize, customerId, userId, startTime); // 将 startTime 传递给服务层
    }
    /**
     * 更新回院时间
     *
     * @param outId  外出记录 ID
     * @param inTime 回院时间
     * @return 更新结果
     */
    @PostMapping("/updateInTime")
    public PageResponseBean<String> updateInTime(@RequestParam Integer outId, @RequestParam String inTime) {
    	System.out.println(outId);
    	System.out.println(inTime);
        boolean result = outRecordService.updateInTime(outId, inTime);
        PageResponseBean<String> responseBean = new PageResponseBean<>();
        if (result) {
            responseBean.setStates(200);
            responseBean.setData("时间更新成功");
        } else {
            responseBean.setStates(500);
            responseBean.setMsg("时间更新失败");
        }
        return responseBean;
    }
}