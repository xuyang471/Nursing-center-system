package com.neusoft.mainservice.service;

import com.neusoft.mainservice.po.Schedule;

import java.util.List;

public interface ScheduleService {
    public List<Schedule> getSchedules(Long userId) ;

    public void addSchedule(Schedule schedule) ;

    public void deleteSchedule(Long id) ;
}
