package com.neusoft.mainservice.dao;

import com.neusoft.mainservice.po.Schedule;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
@Mapper
public interface ScheduleDao {
    @Insert("INSERT INTO schedule (user_id, content, time) VALUES (#{userId}, #{content}, #{time})")
    int insertSchedule(Schedule schedule);

    @Select("SELECT * FROM schedule WHERE user_id = #{userId} ORDER BY time DESC")
    List<Schedule> getSchedulesByUserId(Long userId);

    @Delete("DELETE FROM schedule WHERE id = #{id}")
    int deleteSchedule(Long id);
}
