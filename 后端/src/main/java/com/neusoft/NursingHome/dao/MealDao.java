package com.neusoft.NursingHome.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.neusoft.NursingHome.po.Meal;

public interface MealDao {



    @Select({
        "<script>",
        "SELECT * FROM meal WHERE status=1",
        "<if test='mealName != null and mealName != \"\"'>",
        "AND meal_name LIKE CONCAT('%', #{mealName}, '%')",
        "</if>",
        "</script>"
    })
    List<Meal> getAllMeals(@Param("mealName") String mealName);
    
    @Insert("INSERT INTO meal(meal_name, image, price) VALUES(#{meal.mealName}, #{meal.image}, #{meal.price})")
    int insertMeal(@Param("meal") Meal meal);
    
    @Select("SELECT * FROM meal")
    List<Meal> selectAllMeals();
    

    @Select("SELECT COUNT(*) FROM meal where status=1")
    int getTotalCount();
    
    @Select("SELECT * FROM meal WHERE meal_id = #{mealId}")
    Meal getMealById(Long mealId);

    @Update("UPDATE meal SET status = 0 WHERE meal_id = #{mealId}")
    int deleteMeal(Long mealId);
    
    
    @Select("<script>" +
            "SELECT * FROM meal WHERE meal_id IN " +
            "<foreach item='mealId' collection='mealIds' open='(' separator=',' close=')'>" +
            "#{mealId}" +
            "</foreach>" +
            "</script>")
    List<Map<String, Object>> findByIdIn(@Param("mealIds") List<Integer> mealIds);
    
    @Select("SELECT COUNT(*) FROM meal WHERE status = 1")
    Long countActiveMeals();


}
