package com.neusoft.NursingHome.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.NursingHome.po.Meal;

public interface MealService  {

	boolean addMeal(String mealName, MultipartFile image,BigDecimal price);


    List<Meal> getAllMeals(String mealName);
    

    int getTotalCount();
    boolean deleteMeal(Long mealId);
    
    public Meal getMealById(Long mealId);


    
}