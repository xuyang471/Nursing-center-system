package com.neusoft.NursingHome.service;

import com.neusoft.NursingHome.po.CustomerMealCalendar;
import java.util.List;
import java.util.Map;

public interface CustomerMealCalendarService {

	List<Map<String, Object>> getCustomerMeals(Integer customerId, String time);

	boolean addCustomerMeal(Integer integer, Integer calendarId, String date, String info);

	boolean deleteCustomerMeal(Integer customerId, Integer calendarId, String date);





}