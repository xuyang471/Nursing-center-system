package com.neusoft.mainservice.controller;

import com.neusoft.mainservice.po.CustomerMealCalendar;
import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.service.CustomerMealCalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/customermealcalendar")

public class CustomerMealCalendarController {

    @Autowired
    private CustomerMealCalendarService customerMealCalendarService;

    @GetMapping("/get-meals")
    public ResponseBean<List<Map<String, Object>>> getCustomerMeals(
            @RequestParam("customerId") Integer customerId,
            @RequestParam("time") String time) {
    	List<Map<String, Object>> result= customerMealCalendarService.getCustomerMeals(customerId, time);
        return new ResponseBean<>(result);
    }

    @PostMapping("/add-meal")
    public ResponseBean<Boolean> addCustomerMeal(@RequestBody CustomerMealCalendar addMealRequest) {
    	boolean result = customerMealCalendarService.addCustomerMeal(addMealRequest.getCustomerId(),
    			addMealRequest.getCalendarId(),addMealRequest.getTime(),addMealRequest.getInfo());
        return new ResponseBean<>(result);
    }

    @DeleteMapping("/delete-meal")
    public ResponseBean<Boolean> deleteCustomerMeal(
            @RequestParam("customerId") Integer customerId,
            @RequestParam("calendarId") Integer calendarId,
            @RequestParam("date") String date) {
        boolean result = customerMealCalendarService.deleteCustomerMeal(customerId, calendarId, date);
        return new ResponseBean<>(result);
    }
}