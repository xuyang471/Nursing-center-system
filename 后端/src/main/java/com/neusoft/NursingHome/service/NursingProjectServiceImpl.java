package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.NursingHome.dao.NursingProjectDao;
import com.neusoft.NursingHome.po.NursingProject;
import com.neusoft.NursingHome.po.PageResponseBean;
@Service
public class NursingProjectServiceImpl implements NursingProjectService {
	@Autowired
	private NursingProjectDao nursingProjectDao;

	@Override
	public boolean addNursingProject(NursingProject nursingProject) {
		// TODO Auto-generated method stub
		return nursingProjectDao.insertNursingProject(nursingProject)>0;
	}

	@Override
	public boolean updateNursingProject(NursingProject nursingProject) {
		// TODO Auto-generated method stub
		return nursingProjectDao.updateNursingProject(nursingProject);
	}

	@Override
	public NursingProject getNursingProjectById(Integer projectId) {
		// TODO Auto-generated method stub
		return nursingProjectDao.selectById(projectId);
	}

	@Override
	public boolean deleteNursingProject(Integer projectId) {
	    return nursingProjectDao.updateDelById(projectId);
	}

	@Override
	public PageResponseBean<List<NursingProject>> pageNursingProjectsByStatus(Long current, Long pageSize, Integer status, String name) {
	    IPage<NursingProject> page = new Page<>(current, pageSize);
	    IPage<NursingProject> result = nursingProjectDao.selectProjectByStatusPage(page, status, name);
	    
	    List<NursingProject> list = result.getRecords();
	    long total = result.getTotal();
	    PageResponseBean<List<NursingProject>> responseBean = new PageResponseBean<>();
	    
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
	public List<NursingProject> searchNursingProjectsByName(String name) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public PageResponseBean<List<NursingProject>> pageProjectsByProjectIds(Long current, Long pageSize, List<Integer> projectIds, String projectName) {
	    // 新增：projectIds为空时直接返回空结果，避免SQL IN ()语法错误
	    PageResponseBean<List<NursingProject>> responseBean = new PageResponseBean<>();
	    if (projectIds == null || projectIds.isEmpty()) {
	        responseBean.setStates(200);
	        responseBean.setData(new ArrayList<>());
	        responseBean.setTotal(0);
	        return responseBean;
	    }
	    // 创建分页对象
	    IPage<NursingProject> page = new Page<>(current, pageSize);
	    
	    // 查询分页数据
	    IPage<NursingProject> result = nursingProjectDao.selectByProjectIdsAndName(page, projectIds, projectName);
	    
	    // 获取查询结果和总数
	    List<NursingProject> list = result.getRecords();
	    long total = result.getTotal();
	    
	    // 构建响应
	    responseBean.setStates(200);
	    responseBean.setData(list);
	    responseBean.setTotal(total);
	    
	    return responseBean;
	}

	@Override
	public List<NursingProject> getProjectsNotInLevel(Integer levelId, String projectName) {
		// TODO Auto-generated method stub
		return nursingProjectDao.getProjectsNotInLevel(levelId,projectName);
	}

}
