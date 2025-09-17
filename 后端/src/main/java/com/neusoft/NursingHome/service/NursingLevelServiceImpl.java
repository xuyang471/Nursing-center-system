package com.neusoft.NursingHome.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.neusoft.NursingHome.dao.NursingLevelDao;
import com.neusoft.NursingHome.po.NursingLevel;
@Service
public class NursingLevelServiceImpl implements NursingLevelService {
	@Autowired
	private NursingLevelDao nld;


	@Override
	public boolean addNursingLevel(NursingLevel nursingLevel) {
		return nld.add(nursingLevel)>0;
	}

	@Override
	public boolean updateNursingLevelStatus(Integer levelId, Integer status) {
		// TODO Auto-generated method stub
		return nld.updateNursingLevelStatus(levelId, status)>0;
	}

	@Override
	public List<NursingLevel> getNursingLevelsByStatus(Integer status) {
		
		return nld.selectByStatus(status);
	}
    public NursingLevel getLevel(Integer levelId) {
        return nld.getLevel(levelId);
    }

}
