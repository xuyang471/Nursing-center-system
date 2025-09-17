package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.NursingHome.dao.CustomerProjectDao;
import com.neusoft.NursingHome.po.CustomerProject;
import com.neusoft.NursingHome.po.PageResponseBean;
@Service
public class CustomerProjectServiceImpl implements CustomerProjectService {
	@Autowired
	private CustomerProjectDao cpd;

	public PageResponseBean<List<CustomerProject>> getCustomerProjectsByPage(Long current, Long pageSize, Integer customerId, String projectName) {
        IPage<CustomerProject> page = new Page<>(current, pageSize);
        IPage<CustomerProject> result = cpd.getCustomerProjectsByPage(page, customerId, projectName);

        List<CustomerProject> list = result.getRecords();
        long total = result.getTotal();
        PageResponseBean<List<CustomerProject>> responseBean = new PageResponseBean<>();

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

	public boolean addCustomerProjects(List<CustomerProject> customerProjects) {
	    return cpd.addCustomerProjects(customerProjects) > 0;
	}

	@Override
	public CustomerProject getCustomerProjectByCustomerAndProjectId(Integer customerId, Integer projectId) {
		// TODO Auto-generated method stub
		return null;
	}



	@Override
	public boolean updateCustomerProjectConfig(Integer customerId, Integer projectId, Integer originalQuantity,
			Integer additionalQuantity, String deadline) {
		Integer remaining = originalQuantity + additionalQuantity;
		return cpd.updateCustomerProjectConfig(customerId, projectId, remaining, deadline)>0;
	}


	@Override
	public boolean remove(Integer customerId) {
		// TODO Auto-generated method stub
		return cpd.remove(customerId)>0;
	}


	@Override
	public boolean updateRemainingQuantity(Integer customerId, Integer projectId) {
		// TODO Auto-generated method stub
		return cpd.updateRemainingQuantity(customerId, projectId)>0;
	}

}
