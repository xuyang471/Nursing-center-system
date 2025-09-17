package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.NursingHome.dao.BedInformationDao;
import com.neusoft.NursingHome.dao.BedUseDao;
import com.neusoft.NursingHome.dao.CustomerDao;
import com.neusoft.NursingHome.po.BedInformation;
import com.neusoft.NursingHome.po.BedUse;
import com.neusoft.NursingHome.po.Customer;
import com.neusoft.NursingHome.po.PageResponseBean;

@Service
public class BedUseServiceImpl implements BedUseService {

	@Autowired
	private BedUseDao beduseDao;
	
	@Autowired
	private CustomerDao customerDao;
	
	@Autowired
	private BedInformationDao bedInformationDao;

	@Override
	public boolean createBedUsageRecord(BedUse bedUse) {
		// TODO Auto-generated method stub
		if (bedUse==null){
			throw new IllegalArgumentException("参数为空");
		}
		int res=beduseDao.insert(bedUse);
		if(res==1) {
			return true;
		}
		return false;
	}

	@Override
	public boolean updateBedUsageRecordEndTime(Integer id, Date endTime) {
		// TODO Auto-generated method stub
		if (id==null || endTime==null){
			throw new IllegalArgumentException("参数为空");
		}
		int res=beduseDao.updateBedUsageRecord(id, endTime);
		if(res==1) {
			return true;
		}
		return false;
	}

	@Override
	public boolean updateBedUsageRecordStatus(Integer id, Integer status) {
		// TODO Auto-generated method stub
		if (id==null || status==null){
			throw new IllegalArgumentException("参数为空");
		}
		int res=beduseDao.updateBedUsageRecordStatus(id, status);
		if(res==1) {
			return true;
		}
		return false;
	}

	@Override
	public List<BedUse> getBedUsageRecordsByStatus(Byte status) {
		// TODO Auto-generated method stub
		if (status==null){
			throw new IllegalArgumentException("参数为空");
		}
		return beduseDao.getBedUsageRecordsByStatus(status);
	}

	@Override
	public List<BedUse> getBedUsageRecordsByCustomerNameAndStatus(String customerName, Byte status) {
		// TODO Auto-generated method stub
		if (customerName==null || status==null){
			throw new IllegalArgumentException("参数为空");
		}
		return beduseDao.getBedUsageRecordsByCustomerNameAndStatus(customerName, status);
	}

	@Override
	public List<BedUse> getBedUsageRecordsByBeginTime(Date beginTime) {
		// TODO Auto-generated method stub
		if (beginTime==null){
			throw new IllegalArgumentException("参数为空");
		}
		return beduseDao.getBedUsageRecordsByBeginTime(beginTime);
	}

	@Override
	public BedUse getBedUsageRecordById(Integer id) {
		// TODO Auto-generated method stub
		if (id==null){
			throw new IllegalArgumentException("参数为空");
		}
		return beduseDao.getBedUsageRecordById(id);
	}

public PageResponseBean<List<BedUse>> page(Long current, Long pageSize, Integer status, String customerName, String beginTime) {
    IPage<BedUse> page = new Page<>(current, pageSize);

    // 构造查询条件，包括客户姓名的模糊查询
    IPage<BedUse> result = beduseDao.getPageData(page, status, customerName, beginTime);

    List<BedUse> bedUseList = result.getRecords();
    long total = result.getTotal();

    // 拼接额外信息
    for (BedUse bedUse : bedUseList) {
        // 查找客户信息
        Customer customer = customerDao.getCustomerById(bedUse.getCustomerId());
        if (customer != null) {
            bedUse.setCustomerName(customer.getName());
        }

        // 查找床位信息
        BedInformation bedInfo = bedInformationDao.getBedInfoById(bedUse.getBedId());
        if (bedInfo != null) {
            bedUse.setNumber(bedInfo.getNumber());
        }
    }

    PageResponseBean<List<BedUse>> responseBean = new PageResponseBean<>();
    if (total > 0) {
        responseBean.setStates(200);
        responseBean.setData(bedUseList);
        responseBean.setTotal(total);
    } else {
        responseBean.setData(new ArrayList<>());
        responseBean.setTotal(0);
        responseBean.setStates(500);
        responseBean.setMsg("no data");
    }

    return responseBean;
}
	
	public boolean addBedRecord(BedUse bedRecord) {
		return beduseDao.insert(bedRecord)>0;
    }
	
	public boolean updateBedUseStatus(Integer customerId, Integer bedId) {
	    return beduseDao.updateBedUseStatus(customerId, bedId) > 0;
	}
	
	// 服务层方法
	@Transactional
	public boolean swapBed(BedUse swapRequest) {
	    Integer recordId = swapRequest.getUseId();
	    String newBedNumber = swapRequest.getNumber(); // 获取新的床位编号
	    Date endTime = swapRequest.getEndTime();
	    Integer customerId = swapRequest.getCustomerId(); // 获取 customerId


	    // 更新旧床位的结束时间和状态
	    int updateResult = beduseDao.updateBedUsageRecordStatus(recordId, 0);
	    BedInformation newBedInfo = bedInformationDao.getBedInfoByRoom(newBedNumber);
	    Integer newBedId = newBedInfo.getBedId(); // 获取床位ID

	    // 更新客户床位信息
	    customerDao.updateBedIdForCustomer(customerId, newBedId);

	    // 插入新的床位使用记录
	    BedUse newBedUse = new BedUse();
	    newBedUse.setCustomerId(customerId);
	    newBedUse.setBeginTime(new Date()); // 当前时间为新的入住时间
	    newBedUse.setEndTime(endTime); // 新记录的结束时间初始为 null
	    newBedUse.setBedId(newBedId);
	    newBedUse.setStatus((byte)1); // 新记录状态为当前
	    int insertResult = beduseDao.insert(newBedUse);
	    return insertResult > 0;
	}
	
	public boolean deleteBedUse(Integer useId) {
        int deleteResult = beduseDao.deleteBedUse(useId);
        return deleteResult>0;

    }
	
}
