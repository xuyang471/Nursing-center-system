package com.neusoft.NursingHome.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.neusoft.NursingHome.dao.BedInformationDao;
import com.neusoft.NursingHome.po.BedInformation;

@Service
public class BedInformationServiceImpl implements BedInformationService {

	@Autowired
	private BedInformationDao bedinformationDao;

	@Override
	public Integer getBedCount() {
		// TODO Auto-generated method stub
		return bedinformationDao.countAll();
	}

	@Override
	public Integer getFreeBedCount() {
		// TODO Auto-generated method stub
		return bedinformationDao.countFree();
	}

	@Override
	public Integer getBusyBedCount() {
		// TODO Auto-generated method stub
		return bedinformationDao.countBusy();
	}

	@Override
	public Integer getOutBedCount() {
		// TODO Auto-generated method stub
		return bedinformationDao.countOut();
	}

	@Override
	public List<String> getFloors() {
		// TODO Auto-generated method stub
		return bedinformationDao.getFloors();
	}

	@Override
	public List<String> getRoomsByFloor(String floor) {
		// TODO Auto-generated method stub
		if (floor==null){
			throw new IllegalArgumentException("参数为空");
		}
		return bedinformationDao.getRoomsByFloor(floor);
	}

	@Override
	public List<BedInformation> getBedsByRoom(String room) {
		// TODO Auto-generated method stub
		if (room==null){
			throw new IllegalArgumentException("参数为空");
		}
		return bedinformationDao.getBedsByRoom(room);
	}

	@Override
	public boolean updateBedStatus(Integer bedId, Byte status) {
		// TODO Auto-generated method stub
		if (bedId==null || status==null){
			throw new IllegalArgumentException("参数为空");
		}
		int res=bedinformationDao.updateBedStatus(bedId, status);
		if(res==1) {
			return true;
		}
		return false;
	}

	@Override
	public boolean addBedInfo(BedInformation bedInformation) {
		// TODO Auto-generated method stub
		if (bedInformation==null){
			throw new IllegalArgumentException("参数为空");
		}
		int res=bedinformationDao.insert(bedInformation);
		if(res==1) {
			return true;
		}
		return false;
	}

	@Override
	public BedInformation getBedInfoById(Integer bedId) {
		// TODO Auto-generated method stub
		if (bedId==null){
			throw new IllegalArgumentException("参数为空");
		}
		return bedinformationDao.getBedInfoById(bedId);
	}

	@Override
	public boolean deleteBedInfo(Integer bedId) {
		// TODO Auto-generated method stub
		if (bedId==null){
			throw new IllegalArgumentException("参数为空");
		}
		int res=bedinformationDao.deleteById(bedId);
		if(res==1) {
			return true;
		}
		return false;
	}
	

	@Override
	public BedInformation getBedInfoByRoom(String number) {
		// TODO Auto-generated method stub
		return bedinformationDao.getBedInfoByRoom(number);
	}
	
	public boolean updateBedStatus(Integer bedId) {
	    return bedinformationDao.updateStatus(bedId) > 0;
	}
	
	@Override
    public Map<String, String> getStatusByFloor(String floor) {
        Map<String, String> result = bedinformationDao.getStatusByFloor(floor);
        Map<String, String> response = new HashMap<>();

        if (result != null) {
            Object freeObj = result.get("free");
            Object outObj = result.get("status_out");
            Object busyObj = result.get("busy");

            if (freeObj instanceof Number) {
                response.put("free", ((Number) freeObj).intValue() + "");
            }
            if (outObj instanceof Number) {
                response.put("out", ((Number) outObj).intValue() + "");
            }
            if (busyObj instanceof Number) {
                response.put("busy", ((Number) busyObj).intValue() + "");
            }
        }

        return response;
    }

}
