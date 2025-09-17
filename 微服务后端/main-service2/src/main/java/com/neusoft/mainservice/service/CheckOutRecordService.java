package com.neusoft.mainservice.service;

import com.neusoft.mainservice.po.CheckOutRecord;
import com.neusoft.mainservice.po.PageResponseBean;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


@Service
public interface CheckOutRecordService {


    /**
     * 通过客户姓名模糊查询外出记录
     * @param name 客户姓名
     * @return 外出记录列表
     */
    List<CheckOutRecord> searchCheckOutRecordsByName(String name);

   

    /**
     * 添加外出记录
     * @param checkOutRecord 外出记录对象
     * @return 添加是否成功
     */
    boolean addCheckOutRecord(CheckOutRecord checkOutRecord);

  
    
    /**
     * 根据客户 ID 查询退住记录
     * @param customerId 客户的唯一标识符
     * @return 退住记录列表
     */
    List<CheckOutRecord> getCheckOutRecordsByCustomerId(Integer customerId);

    /**
     * 根据 ID 逻辑删除退住记录
     * @param id 退住记录的唯一标识符
     * @return 删除是否成功
     */
    boolean deleteCheckOutRecord(Integer id);
    
    PageResponseBean<List<CheckOutRecord>> pageCheckOutRecordsByStatus(Long current, Long pageSize, Integer status, String name);
    PageResponseBean<List<CheckOutRecord>> pageCheckOutRecordsByOKStatus(Long current, Long pageSize, String name);
    boolean updateCheckOutRecordStatus(Integer checkoutId, Integer status, String checkReason, Date checkTime);
    PageResponseBean<List<CheckOutRecord>> getCheckoutPage(Long current, Long pageSize, Integer customerId, Integer userId, Date startTime);
    
}