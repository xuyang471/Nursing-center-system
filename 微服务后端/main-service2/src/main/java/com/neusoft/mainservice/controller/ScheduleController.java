package com.neusoft.mainservice.controller;

import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.po.Schedule;
import com.neusoft.mainservice.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/schedule")

public class ScheduleController {
    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/list")
    public ResponseBean<List<Schedule>> getSchedules(@RequestParam("userId") Long userId) {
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
    public ResponseBean<String> deleteSchedule(@RequestParam("id") Long id) {
        scheduleService.deleteSchedule(id);
        return new ResponseBean<>("Schedule deleted successfully");
    }
}
