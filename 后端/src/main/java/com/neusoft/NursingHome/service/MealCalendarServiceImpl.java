package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.neusoft.NursingHome.dao.MealCalendarDao;
import com.neusoft.NursingHome.dao.MealDao;
import com.neusoft.NursingHome.po.Meal;
import com.neusoft.NursingHome.po.MealCalendar;
@Service
public class MealCalendarServiceImpl implements MealCalendarService {
	@Autowired
	private MealCalendarDao mcd;
	
	@Autowired
	private MealDao mealDao;

	 public List<MealCalendar> getMealsByDateAndType(String date, String type) {
	        return mcd.getMealsByDateAndType(date, type);
	    }

	 public List<Meal> getAvailableMeals(String date, String type, String mealName) {
		    return mcd.getAvailableMeals(date, type, mealName);
		}

	    public boolean addMealToCalendar(Integer mealId, String date, String type) {
	        // 检查该餐食是否已经在该日期和类型中存在
	        List<MealCalendar> existingMeals = mcd.getMealsByDateAndType(date, type);
	        if (existingMeals.size() >= 12) {
	            return false; // 已达到最大数量
	        }

	        for (MealCalendar meal : existingMeals) {
	            if (meal.getMealId().equals(mealId)) {
	                return false; // 餐食已存在
	            }
	        }

	        int result = mcd.insertMealCalendar(mealId, date, type);
	        return result > 0;
	    }
	    
	    public boolean deleteMeal(Integer mealId, String date, String type) {
	        return mcd.deleteMeal(mealId, date, type) > 0;
	    }
	    


	    public List<HashMap<String, Object>> getMealsByType(String date, String type) {
	        // 1. 根据 date 和 type 查询 MealCalendar 表，获取 mealId 和 calendarId 列表
	        List<MealCalendar> mealCalendars = mcd.getMealsByDateAndType(date, type);

	        if (mealCalendars.isEmpty()) {
	            return new ArrayList<>();
	        }

	        // 2. 提取 mealId 和对应的 calendarId，并建立 mealId 到 calendarId 的映射
	        Map<Integer, Integer> mealCalendarMap = new HashMap<>();
	        List<Integer> mealIds = new ArrayList<>();

	        for (MealCalendar calendar : mealCalendars) {
	            Integer mealId = (Integer) calendar.getMealId();
	            Integer calendarId = calendar.getCalendarId(); // 假设这里可以获取 calendarId

	            // 如果 mealId 尚未被处理，则保存对应的 calendarId
	            if (!mealCalendarMap.containsKey(mealId)) {
	                mealCalendarMap.put(mealId, calendarId);
	                mealIds.add(mealId);
	            }
	        }

	        // 3. 查询 Meal 表获取 mealName 和 price
	        List<Map<String, Object>> meals = mealDao.findByIdIn(mealIds);

	        // 4. 将结果组装成 HashMap 列表，并包含 calendarId
	        List<HashMap<String, Object>> responses = new ArrayList<>();
	        for (Map<String, Object> meal : meals) {
	            HashMap<String, Object> mealMap = new HashMap<>();
	            Integer mealId = (Integer) meal.get("meal_id");

	            mealMap.put("mealId", mealId);
	            mealMap.put("mealName", meal.get("meal_name"));
	            mealMap.put("price", meal.get("price"));
				mealMap.put("image",meal.get("image"));

	            // 添加对应的 calendarId
	            if (mealCalendarMap.containsKey(mealId)) {
	                mealMap.put("calendarId", mealCalendarMap.get(mealId));
	            }

	            responses.add(mealMap);
	        }

	        return responses;
	    }
}
