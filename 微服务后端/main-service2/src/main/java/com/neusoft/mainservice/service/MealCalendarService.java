package com.neusoft.mainservice.service;

import com.neusoft.mainservice.po.Meal;
import com.neusoft.mainservice.po.MealCalendar;

import java.util.HashMap;
import java.util.List;



public interface MealCalendarService {

	 public List<MealCalendar> getMealsByDateAndType(String date, String type);

	 List<Meal> getAvailableMeals(String date, String type, String mealName);

	    public boolean addMealToCalendar(Integer mealId, String date, String type) ;
	    
	    public boolean deleteMeal(Integer mealId, String date, String type);
	    
	    List<HashMap<String, Object>> getMealsByType(String date, String type);

	        
}