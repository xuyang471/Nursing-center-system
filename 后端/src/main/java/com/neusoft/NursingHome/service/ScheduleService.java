package com.neusoft.NursingHome.service;

import java.util.List;

import com.neusoft.NursingHome.po.Schedule;

public interface ScheduleService {
    public List<Schedule> getSchedules(Long userId) ;

    public void addSchedule(Schedule schedule) ;

    public void deleteSchedule(Long id) ;
}
