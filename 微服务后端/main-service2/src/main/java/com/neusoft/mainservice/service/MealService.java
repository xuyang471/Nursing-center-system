package com.neusoft.mainservice.service;

import com.neusoft.mainservice.po.Meal;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;


public interface MealService  {

	boolean addMeal(String mealName, MultipartFile image,BigDecimal price);


    List<Meal> getAllMeals(String mealName);
    

    int getTotalCount();
    boolean deleteMeal(Long mealId);
    
    public Meal getMealById(Long mealId);


    
}