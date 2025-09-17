package com.neusoft.NursingHome.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.neusoft.NursingHome.dao.ScheduleDao;
import com.neusoft.NursingHome.po.Schedule;

@Service
public class ScheduleServiceImpl implements ScheduleService  {
    @Autowired
    private ScheduleDao scheduleDao;

    public List<Schedule> getSchedules(Long userId) {
        return scheduleDao.getSchedulesByUserId(userId);
    }

    public void addSchedule(Schedule schedule) {
        scheduleDao.insertSchedule(schedule);
    }

    public void deleteSchedule(Long id) {
        scheduleDao.deleteSchedule(id);
    }
}
