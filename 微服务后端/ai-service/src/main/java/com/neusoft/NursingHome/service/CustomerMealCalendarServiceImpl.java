package com.neusoft.NursingHome.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.neusoft.NursingHome.dao.CustomerMealCalendarDao;
import com.neusoft.NursingHome.dao.MealCalendarDao;
import com.neusoft.NursingHome.dao.MealDao;

@Service
public class CustomerMealCalendarServiceImpl implements CustomerMealCalendarService {

    @Autowired
    private CustomerMealCalendarDao customerMealCalendarDao;

    @Autowired
    private MealCalendarDao mealCalendarDao;

    @Autowired
    private MealDao mealDao;

    @Override
    public List<Map<String, Object>> getCustomerMeals(Integer customerId, String time) {
        // 1. 根据 customerId 和 time 查询 CustomerMealCalendar 表，获取 calendarId 列表和对应的 info
        List<Map<String, Object>> customerMealCalendars = customerMealCalendarDao.findCustomerMealCalendarsByCustomerIdAndTime(customerId, time);

        if (customerMealCalendars.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 提取 calendarId 列表
        List<Integer> calendarIds = customerMealCalendars.stream()
                .map(calendar -> (Integer) calendar.get("calendar_id"))
                .collect(Collectors.toList());

        // 3. 根据 calendarId 列表查询 MealCalendar 表，获取 mealId 和 type
        List<Map<String, Object>> mealCalendars = mealCalendarDao.findByCalendarIdIn(calendarIds);

        if (mealCalendars.isEmpty()) {
            return new ArrayList<>();
        }

        // 4. 提取 mealId 列表，查询 Meal 表获取 mealName 和 price
        List<Integer> mealIds = mealCalendars.stream()
                .map(calendar -> (Integer) calendar.get("meal_id"))
                .distinct()
                .collect(Collectors.toList());

        List<Map<String, Object>> meals = mealDao.findByIdIn(mealIds);

        // 5. 将结果组装成需要的格式，并关联 info 和 time
        Map<Integer, String> calendarIdToInfo = new HashMap<>();
        Map<Integer, String> calendarIdToTime = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> customerMealCalendar : customerMealCalendars) {
            Integer calendarId = (Integer) customerMealCalendar.get("calendar_id");
            String info = (String) customerMealCalendar.get("info");
            Object timeObj = customerMealCalendar.get("time");
            String timeStr;
            if (timeObj instanceof Date) {
                timeStr = sdf.format((Date) timeObj);
            } else {
                timeStr = String.valueOf(timeObj);
            }
            calendarIdToInfo.put(calendarId, info);
            calendarIdToTime.put(calendarId, timeStr);
        }

        Map<Integer, Map<String, Object>> mealMap = new HashMap<>();
        for (Map<String, Object> meal : meals) {
            Integer mealId = (Integer) meal.get("meal_id");
            mealMap.put(mealId, meal);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> mealCalendar : mealCalendars) {
            Integer mealId = (Integer) mealCalendar.get("meal_id");
            Map<String, Object> mealInfo = mealMap.get(mealId);
            Integer calendarId = (Integer) mealCalendar.get("calendar_id");
            String info = calendarIdToInfo.get(calendarId);
            String timea = calendarIdToTime.get(calendarId);

            if (mealInfo != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("mealId", mealId);
                item.put("mealName", mealInfo.get("meal_name"));
                item.put("price", mealInfo.get("price"));
                item.put("type", mealCalendar.get("type"));
                item.put("time", timea);
                item.put("info", info); // 添加 info 字段
                item.put("calendarId", calendarId); // 添加 calendarId 字段
                result.add(item);
            }
        }

        return result;
    }

    @Override
    public boolean addCustomerMeal(Integer customerId, Integer calendarId, String date, String info) {
        // 直接保存到 CustomerMealCalendar 表
        return customerMealCalendarDao.save(calendarId, customerId, date, info);
    }

    @Override
    public boolean deleteCustomerMeal(Integer customerId, Integer calendarId, String date) {
        // 根据 customerId、calendarId 和 date 删除记录
        return customerMealCalendarDao.deleteByCustomerIdAndCalendarIdAndDate(customerId, calendarId, date);
    }
}