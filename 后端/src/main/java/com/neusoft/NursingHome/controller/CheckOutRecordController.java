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

import com.neusoft.NursingHome.po.CheckOutRecord;
import com.neusoft.NursingHome.po.PageResponseBean;
import com.neusoft.NursingHome.po.ResponseBean;
import com.neusoft.NursingHome.service.CheckOutRecordService;

@RestController
@RequestMapping("/checkout")
@CrossOrigin("*")
public class CheckOutRecordController {

    @Autowired
    private CheckOutRecordService checkOutRecordService;

    /**
     * 添加外出记录
     * @param checkOutRecord 外出记录对象
     * @return 返回添加结果的 ResponseBean
     */
    @PostMapping("/add")
    public ResponseBean<Boolean> addCheckOutRecord(@RequestBody Map<String, Object> map) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        CheckOutRecord record = new CheckOutRecord();
        try {
            if(map.get("checkoutTime") != null) {
                record.setCheckoutTime(sdf.parse(map.get("checkoutTime").toString()));
            }
        } catch (Exception e) {
            return new ResponseBean<>(500, "时间格式错误");
        }
        if(map.get("customerId") != null) record.setCustomerId(Integer.parseInt(map.get("customerId").toString()));
        if(map.get("userId") != null) record.setUserId(Integer.parseInt(map.get("userId").toString()));
        if(map.get("checkoutType") != null) record.setCheckoutType(Integer.parseInt(map.get("checkoutType").toString()));
        if(map.get("checkoutReason") != null) record.setCheckoutReason(map.get("checkoutReason").toString());
        if(map.get("status") != null) record.setStatus(Integer.parseInt(map.get("status").toString()));
        boolean result = checkOutRecordService.addCheckOutRecord(record);
        return new ResponseBean<>(result);
    }


    /**
     * 根据客户 ID 查询外出记录
     * @param customerId 客户的唯一标识符
     * @return 包含符合条件的外出记录列表的 ResponseBean
     */
    @GetMapping("/customer/{customerId}")
    public ResponseBean<List<CheckOutRecord>> getOutRecordsByCustomerId(@PathVariable Integer customerId) {
        List<CheckOutRecord> CheckoutRecords = checkOutRecordService.getCheckOutRecordsByCustomerId(customerId);
        return new ResponseBean<>(CheckoutRecords);
    }

    /**
     * 根据 ID 逻辑删除外出记录
     * @param id 外出记录的唯一标识符
     * @return 删除结果的 ResponseBean
     */
    @PostMapping("/delete")
    public ResponseBean<Boolean> deleteOutRecord(@RequestParam Integer checkoutId) {
        boolean result = checkOutRecordService.deleteCheckOutRecord(checkoutId);
        return new ResponseBean<>(result);
    }
    


    /**
     * 根据审核状态分页查询退住记录
     *
     * @param current  当前页码
     * @param pageSize 每页大小
     * @param status   审核状态
     * @param name     客户姓名（可选）
     * @return         分页响应对象
     */
    @GetMapping("/page")
    public PageResponseBean<List<CheckOutRecord>> pageCheckOutRecordsByStatus(
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam Integer status,
            @RequestParam(required = false) String name) {
        return checkOutRecordService.pageCheckOutRecordsByStatus(current, pageSize, status, name);
    }

    /**
     * 分页查询已审核的退住记录
     *
     * @param current  当前页码
     * @param pageSize 每页大小
     * @param name     客户姓名（可选）
     * @return         分页响应对象
     */
    @GetMapping("/okpage")
    public PageResponseBean<List<CheckOutRecord>> pageCheckOutRecordsByOKStatus(
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam(required = false) String name) {
        return checkOutRecordService.pageCheckOutRecordsByOKStatus(current, pageSize, name);
    }

    /**
     * 更新退住记录
     *
     * @param checkOutRecord 更新后的退住记录对象
     * @return 更新结果的响应对象
     */
    @PostMapping("/update")
    public ResponseBean<Boolean> updateCheckOutRecord(@RequestBody CheckOutRecord checkOutRecord) {
        boolean result = checkOutRecordService.updateCheckOutRecordStatus(
                checkOutRecord.getCheckoutId(),
                checkOutRecord.getStatus(),
                checkOutRecord.getCheckReason(),
                checkOutRecord.getCheckTime());
        return new ResponseBean<>(result);
    }
    /**
     * 获取客户退住记录分页数据
     */
    @GetMapping("/customerpage")
    public PageResponseBean<List<CheckOutRecord>> getCheckoutPage(
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam Integer customerId,
            @RequestParam (required = false) Integer userId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")Date startTime) {
        return checkOutRecordService.getCheckoutPage(current, pageSize, customerId, userId, startTime);
    }
}