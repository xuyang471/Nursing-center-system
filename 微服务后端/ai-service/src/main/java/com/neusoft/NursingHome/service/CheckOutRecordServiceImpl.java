package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.NursingHome.dao.CheckOutRecordDao;
import com.neusoft.NursingHome.po.CheckOutRecord;
import com.neusoft.NursingHome.po.PageResponseBean;
@Service
public class CheckOutRecordServiceImpl implements CheckOutRecordService {
	
	@Autowired
	private CheckOutRecordDao cod;

	// Service 层
	public PageResponseBean<List<CheckOutRecord>> pageCheckOutRecordsByStatus(Long current, Long pageSize, Integer status, String name) {
	    IPage<CheckOutRecord> page = new Page<>(current, pageSize);
	    IPage<CheckOutRecord> result = cod.selectCheckOutByCheckStatusPage(page, status, name);
	    
	    List<CheckOutRecord> list = result.getRecords();
	    long total = result.getTotal();
	    PageResponseBean<List<CheckOutRecord>> responseBean = new PageResponseBean<>();
	    
	    if (total > 0) {
	        responseBean.setStates(200);
	        responseBean.setData(list);
	        responseBean.setTotal(total);
	    } else {
	        responseBean.setData(new ArrayList<>());
	        responseBean.setTotal(0);
	        responseBean.setStates(500);
	        responseBean.setMsg("no data");
	    }
	    
	    return responseBean;
	}
	public PageResponseBean<List<CheckOutRecord>> getCheckoutPage(Long current, Long pageSize, Integer customerId, Integer userId, Date startTime) {
        IPage<CheckOutRecord> page = new Page<>(current, pageSize);
        Map<String, Object> params = new HashMap<>();
        params.put("customerId", customerId);
        params.put("userId", userId);
        params.put("startTime", startTime); // 将 startTime 添加到查询参数中
        IPage<CheckOutRecord> result = cod.pageCheckOutRecords(page, params); // 通过 DAO 查询数据
        List<CheckOutRecord> list = result.getRecords();
        long total = result.getTotal();
        PageResponseBean<List<CheckOutRecord>> responseBean = new PageResponseBean<>();
        if (total > 0) {
            responseBean.setStates(200);
            responseBean.setData(list);
            responseBean.setTotal(total);
        } else {
            responseBean.setData(List.of());
            responseBean.setTotal(0);
            responseBean.setStates(500);
            responseBean.setMsg("no data");
        }
        return responseBean;
    }

	public PageResponseBean<List<CheckOutRecord>> pageCheckOutRecordsByOKStatus(Long current, Long pageSize, String name) {
	    IPage<CheckOutRecord> page = new Page<>(current, pageSize);
	    IPage<CheckOutRecord> result = cod.selectCheckOutByCheckOKPage(page, name);
	    
	    List<CheckOutRecord> list = result.getRecords();
	    long total = result.getTotal();
	    PageResponseBean<List<CheckOutRecord>> responseBean = new PageResponseBean<>();
	    
	    if (total > 0) {
	        responseBean.setStates(200);
	        responseBean.setData(list);
	        responseBean.setTotal(total);
	    } else {
	        responseBean.setData(new ArrayList<>());
	        responseBean.setTotal(0);
	        responseBean.setStates(500);
	        responseBean.setMsg("no data");
	    }
	    
	    return responseBean;
	}

	public boolean updateCheckOutRecordStatus(Integer checkoutId, Integer status, String checkReason, Date checkTime) {
	    int rowsAffected = cod.updateCheckOutRecordStatus(checkoutId, status, checkReason, checkTime);
	    return rowsAffected > 0;
	}

	@Override
	public List<CheckOutRecord> searchCheckOutRecordsByName(String name) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean addCheckOutRecord(CheckOutRecord checkOutRecord) {
		// TODO Auto-generated method stub
		return cod.insertCheckoutRecord(checkOutRecord.getCustomerId(), checkOutRecord.getUserId(), checkOutRecord.getCheckoutType(), checkOutRecord.getCheckoutReason(), checkOutRecord.getCheckoutTime(), checkOutRecord.getStatus())>0;
	}

	@Override
	public List<CheckOutRecord> getCheckOutRecordsByCustomerId(Integer customerId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean deleteCheckOutRecord(Integer id) {
		// TODO Auto-generated method stub
		return cod.deleteOutRecord(id)>0;
	}

}
