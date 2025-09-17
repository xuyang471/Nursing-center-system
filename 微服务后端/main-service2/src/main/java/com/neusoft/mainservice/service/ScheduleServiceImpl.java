package com.neusoft.mainservice.service;

import com.neusoft.mainservice.dao.ScheduleDao;
import com.neusoft.mainservice.po.Schedule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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
