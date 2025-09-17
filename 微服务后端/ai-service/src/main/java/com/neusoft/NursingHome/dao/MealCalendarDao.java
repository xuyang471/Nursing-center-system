package com.neusoft.NursingHome.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.NursingHome.po.Meal;
import com.neusoft.NursingHome.po.MealCalendar;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;
@Mapper
public interface MealCalendarDao extends BaseMapper<MealCalendar> {
	
	@Select("SELECT * FROM mealcalendar WHERE date = #{date} AND type = #{type}")
    List<MealCalendar> getMealsByDateAndType(@Param("date") String date, @Param("type") String type);

	@Select("""
		    SELECT * 
		    FROM meal 
		    WHERE status = 1 
		      AND meal_id NOT IN (
		        SELECT meal_id 
		        FROM mealcalendar 
		        WHERE date = #{date} 
		          AND type = #{type}
		      )
		      AND (#{mealName} IS NULL OR meal_name LIKE CONCAT('%', #{mealName}, '%'))
		    """)
		List<Meal> getAvailableMeals(@Param("date") String date, @Param("type") String type, @Param("mealName") String mealName);

    @Insert("INSERT INTO mealcalendar(meal_id, date, type) VALUES(#{mealId}, #{date}, #{type})")
    int insertMealCalendar(@Param("mealId") Integer mealId, @Param("date") String date, @Param("type") String type);
    
    @Delete("DELETE FROM mealcalendar WHERE meal_id = #{mealId} AND date = #{date} AND type = #{type}")
    int deleteMeal(@Param("mealId") Integer mealId, @Param("date") String date, @Param("type") String type);

    @Select("<script>" +
            "SELECT * FROM mealcalendar WHERE calendar_id IN " +
            "<foreach item='calendarId' collection='calendarIds' open='(' separator=',' close=')'>" +
            "#{calendarId}" +
            "</foreach>" +
            "</script>")
    List<Map<String, Object>> findByCalendarIdIn(@Param("calendarIds") List<Integer> calendarIds);
}
