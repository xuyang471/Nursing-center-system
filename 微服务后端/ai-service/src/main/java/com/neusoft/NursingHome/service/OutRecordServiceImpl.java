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
import com.neusoft.NursingHome.dao.OutRecordDao;
import com.neusoft.NursingHome.po.OutRecord;
import com.neusoft.NursingHome.po.PageResponseBean;
@Service
public class OutRecordServiceImpl implements OutRecordService {
	@Autowired
	private OutRecordDao od;

	@Override
	public List<OutRecord> getAllOutRecords() {
		// TODO Auto-generated method stub
		return null;
	}

	// Service 层
	public PageResponseBean<List<OutRecord>> pageOutRecordsByStatus(Long current, Long pageSize, Integer status, String name) {
	    IPage<OutRecord> page = new Page<>(current, pageSize);
	    IPage<OutRecord> result = od.selectOutByCheckStatusPage(page, status, name);
	    
	    List<OutRecord> list = result.getRecords();
	    long total = result.getTotal();
	    PageResponseBean<List<OutRecord>> responseBean = new PageResponseBean<>();
	    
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


	@Override
	public List<OutRecord> searchOutRecordsByName(String name) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean addOutRecord(OutRecord outRecord) {
		// TODO Auto-generated method stub
		return od.insertOutRecord(outRecord.getCustomerId(), outRecord.getUserId(), outRecord.getOutReason(), outRecord.getOutTime(), outRecord.getPlanTime(), outRecord.getPeople(), outRecord.getRelationship(), outRecord.getTel(), outRecord.getStatus())>0;
	}

	 public boolean updateOutRecordStatus(Integer outId, Integer status, String checkReason,Date checkTime) {
	        int rowsAffected = od.updateOutRecordStatus(outId, status, checkReason,checkTime);
	        return rowsAffected > 0;
	    }

	@Override
	public List<OutRecord> getOutRecordsByCustomerId(Integer customerId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean deleteOutRecord(Integer id) {
		// TODO Auto-generated method stub
		return od.deleteOutRecord(id)>0;
	}
	
	public PageResponseBean<List<OutRecord>> pageOutRecordsByOKStatus(Long current, Long pageSize, String name) {
	    IPage<OutRecord> page = new Page<>(current, pageSize);
	    IPage<OutRecord> result = od.selectOutByCheckOKPage(page, name);
	    
	    List<OutRecord> list = result.getRecords();
	    long total = result.getTotal();
	    PageResponseBean<List<OutRecord>> responseBean = new PageResponseBean<>();
	    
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
	public PageResponseBean<List<OutRecord>> pageCustomers(
            Long current,Long pageSize,Integer customerId,Integer userId,Date startTime) { 
        IPage<OutRecord> page = new Page<>(current, pageSize);
        Map<String, Object> params = new HashMap<>();
        params.put("customerId", customerId);
        params.put("userId", userId);
        params.put("startTime", startTime); // 将 startTime 添加到查询参数中
        IPage<OutRecord> result = od.pageCustomers(page, params); // 通过 DAO 查询数据
        List<OutRecord> list = result.getRecords();
        long total = result.getTotal();
        PageResponseBean<List<OutRecord>> responseBean = new PageResponseBean<>();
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
	
	
	/**
     * 更新回院时间
     *
     * @param outId  外出记录 ID
     * @param inTime 回院时间
     * @return 更新是否成功
     */
    public boolean updateInTime(Integer outId, String inTime) {
        return od.updateInTime(outId, inTime);
    }
	


}
