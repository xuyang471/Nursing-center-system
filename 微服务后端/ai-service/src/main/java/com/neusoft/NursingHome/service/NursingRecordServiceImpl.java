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
import com.neusoft.NursingHome.dao.NursingRecordDao;
import com.neusoft.NursingHome.po.NursingRecord;
import com.neusoft.NursingHome.po.PageResponseBean;
@Service
public class NursingRecordServiceImpl implements NursingRecordService {
	
	@Autowired
	private NursingRecordDao nursingRecordDao;
	

	@Override
	public List<NursingRecord> getAllNursingRecords() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean addNursingRecord(NursingRecord nursingRecord) {
		// TODO Auto-generated method stub
		return nursingRecordDao.insert(nursingRecord)>0;
	}

	@Override
	public List<NursingRecord> getNursingRecordsByCustomerId(Integer customerId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean deleteNursingRecord(Integer id) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public List<NursingRecord> getNursingRecordsByCustomerAndUser(Integer customerId, Integer userId) {
		// TODO Auto-generated method stub
		return null;
	}
    @Override
    public PageResponseBean<List<NursingRecord>> pageNursingRecords(Long current, Long pageSize, Integer customerId, Integer userId, Date startTime) {
        IPage<NursingRecord> page = new Page<>(current, pageSize);
        IPage<NursingRecord> result;

        // 构造查询参数
        Map<String, Object> params = new HashMap<>();
        params.put("customerId", customerId);
        params.put("userId", userId);
        params.put("startTime", startTime);

        result = nursingRecordDao.selectPage(page, params);

        List<NursingRecord> list = result.getRecords();
        long total = result.getTotal();
        PageResponseBean<List<NursingRecord>> responseBean = new PageResponseBean<>();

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
    public List<NursingRecord> getNursingRecordsByCustomerAndProject(Integer customerId, Integer projectId) {
        return nursingRecordDao.getNursingRecordsByCustomerAndProject(customerId, projectId);
    }
}

