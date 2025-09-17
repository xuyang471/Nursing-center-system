package com.neusoft.NursingHome.dao;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

import com.neusoft.NursingHome.po.Schedule;

public interface ScheduleDao {
    @Insert("INSERT INTO schedule (user_id, content, time) VALUES (#{userId}, #{content}, #{time})")
    int insertSchedule(Schedule schedule);

    @Select("SELECT * FROM schedule WHERE user_id = #{userId} ORDER BY time DESC")
    List<Schedule> getSchedulesByUserId(Long userId);

    @Delete("DELETE FROM schedule WHERE id = #{id}")
    int deleteSchedule(Long id);
}
