package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.neusoft.NursingHome.dao.LevelProjectDao;
import com.neusoft.NursingHome.po.LevelProject;
import com.neusoft.NursingHome.po.NursingProject;
import com.neusoft.NursingHome.po.PageResponseBean;
@Service
public class LevelProjectServiceImpl implements LevelProjectService {
	@Autowired
    private LevelProjectDao levelProjectDao;

    @Autowired
    private NursingProjectService nursingProjectService;

	@Override
	public List<Integer> getNursingProjectsByLevel(Integer levelId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean addProjectToLevel(LevelProject levelProject) {
		// TODO Auto-generated method stub
		return levelProjectDao.add(levelProject)>0;
	}

	@Override
	public boolean removeProjectFromLevel(LevelProject levelProject) {
		// TODO Auto-generated method stub
		return levelProjectDao.removeProjectFromLevel(levelProject)>0;
	}

	/**
     * 分页查询当前护理级别下的护理项目
     */
    public PageResponseBean<List<NursingProject>> pageLevelProjects(Long current, Long pageSize, Integer levelId, String projectName) {
        // 查询当前护理级别下的所有项目 ID
        List<Integer> projectIds = levelProjectDao.getProjectIdsByLevelId(levelId);

        // 查询护理项目数据并分页
        return nursingProjectService.pageProjectsByProjectIds(current, pageSize, projectIds, projectName);
    }

	@Override
	public List<LevelProject> getProjectsNotInLevel(Integer levelId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LevelProject> searchProjectsByName(Integer levelId, String name) {
		// TODO Auto-generated method stub
		return null;
	}

}
