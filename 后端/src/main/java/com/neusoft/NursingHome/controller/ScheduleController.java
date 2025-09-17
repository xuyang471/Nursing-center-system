package com.neusoft.NursingHome.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.neusoft.NursingHome.po.ResponseBean;
import com.neusoft.NursingHome.po.Schedule;
import com.neusoft.NursingHome.service.ScheduleService;

@RestController
@RequestMapping("/schedule")
@CrossOrigin("*")
public class ScheduleController {
    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/list")
    public ResponseBean<List<Schedule>> getSchedules(@RequestParam Long userId) {
        List<Schedule> schedules = scheduleService.getSchedules(userId);
        return new ResponseBean<>(schedules);
    }

    @PostMapping("/add")
    public ResponseBean<String> addSchedule(@RequestBody Schedule schedule) {
        scheduleService.addSchedule(schedule);
        return new ResponseBean<>("Schedule added successfully");
    }
    // 批量添加
    @PostMapping("/batchAdd")
    public ResponseBean<String> batchAddSchedule(@RequestBody List<Schedule> schedules) {
        for (Schedule s : schedules) {
            scheduleService.addSchedule(s);
        }
        return new ResponseBean<>("Batch add success");
    }

    @DeleteMapping("/delete")
    public ResponseBean<String> deleteSchedule(@RequestParam Long id) {
        scheduleService.deleteSchedule(id);
        return new ResponseBean<>("Schedule deleted successfully");
    }
}
