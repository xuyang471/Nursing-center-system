package com.neusoft.NursingHome.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.neusoft.NursingHome.po.CustomerMealCalendar;
import com.neusoft.NursingHome.po.ResponseBean;
import com.neusoft.NursingHome.service.CustomerMealCalendarService;

@RestController
@RequestMapping("/customermealcalendar")
@CrossOrigin("*")
public class CustomerMealCalendarController {

    @Autowired
    private CustomerMealCalendarService customerMealCalendarService;

    @GetMapping("/get-meals")
    public ResponseBean<List<Map<String, Object>>> getCustomerMeals(
            @RequestParam Integer customerId,
            @RequestParam String time) {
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
            @RequestParam Integer customerId,
            @RequestParam Integer calendarId,
            @RequestParam String date) {
        boolean result = customerMealCalendarService.deleteCustomerMeal(customerId, calendarId, date);
        return new ResponseBean<>(result);
    }
}