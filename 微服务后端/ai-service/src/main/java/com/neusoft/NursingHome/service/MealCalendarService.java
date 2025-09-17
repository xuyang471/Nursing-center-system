package com.neusoft.NursingHome.service;

import java.util.HashMap;
import java.util.List;

import com.neusoft.NursingHome.po.Meal;
import com.neusoft.NursingHome.po.MealCalendar;

public interface MealCalendarService {

	 public List<MealCalendar> getMealsByDateAndType(String date, String type);

	 List<Meal> getAvailableMeals(String date, String type, String mealName);

	    public boolean addMealToCalendar(Integer mealId, String date, String type) ;
	    
	    public boolean deleteMeal(Integer mealId, String date, String type);
	    
	    List<HashMap<String, Object>> getMealsByType(String date, String type);

	        
}