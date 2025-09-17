package com.neusoft.NursingHome.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.NursingHome.po.CustomerMealCalendar;

public interface CustomerMealCalendarDao extends BaseMapper<CustomerMealCalendar>{

	@Insert("INSERT INTO customermealcalendar (calendar_id, customer_id, time, info) VALUES (#{calendarId}, #{customerId}, #{date}, #{info})")
    boolean save(@Param("calendarId") Integer calendarId, @Param("customerId") Integer customerId, @Param("date") String date, @Param("info") String info);

    @Delete("DELETE FROM customermealcalendar WHERE customer_id = #{customerId} AND calendar_id = #{calendarId} AND time = #{date}")
    boolean deleteByCustomerIdAndCalendarIdAndDate(@Param("customerId") Integer customerId, @Param("calendarId") Integer calendarId, @Param("date") String date);

    @Select("SELECT * FROM customermealcalendar WHERE customer_id = #{customerId} AND time = #{time}")
    List<Map<String, Object>> findCustomerMealCalendarsByCustomerIdAndTime(@Param("customerId") Integer customerId, @Param("time") String time);



}
