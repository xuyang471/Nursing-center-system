package com.neusoft.mainservice.controller;


import com.neusoft.mainservice.po.Meal;
import com.neusoft.mainservice.po.MealCalendar;
import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.service.MealCalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/mealcalendar")

public class MealCalendarController {


    @Autowired
    private MealCalendarService mealCalendarService;

    @GetMapping("/by-date-type")
    public ResponseBean<List<MealCalendar>> getMealCalendarsByDateAndType(
            @RequestParam("date") String date,
            @RequestParam("type") String type) {
        List<MealCalendar> meals = mealCalendarService.getMealsByDateAndType(date, type);
        return new ResponseBean<>(meals);
    }

    @GetMapping("/available-meals")
    public ResponseBean<List<Meal>> getAvailableMeals(
            @RequestParam("date") String date,
            @RequestParam("type") String type,
            @RequestParam(value = "mealName", required = false) String mealName) {
        List<Meal> availableMeals = mealCalendarService.getAvailableMeals(date, type, mealName);
        return new ResponseBean<>(availableMeals);
    }

    @PostMapping("/add")
    public ResponseBean addMealToCalendar(
            @RequestParam("mealId") Integer mealId,
            @RequestParam("date") String date,
            @RequestParam("type") String type) {
        boolean added = mealCalendarService.addMealToCalendar(mealId, date, type);
        if (added) {
            return new ResponseBean<>(200, "添加成功");
        } else {
            return new ResponseBean<>(500, "添加失败，餐食已存在或已达到最大数量");
        }
    }
    
    @PostMapping("/delete")
    public ResponseBean deleteMeal(
            @RequestParam Integer mealId,
            @RequestParam String date,
            @RequestParam String type) {
        boolean deleted = mealCalendarService.deleteMeal(mealId, date, type);
        if (deleted) {
            return new ResponseBean<>(200, "删除成功");
        } else {
            return new ResponseBean<>(500, "删除失败");
        }
    }
    @GetMapping("/get-meals-by-type")
    public List<HashMap<String, Object>> getMealsByType(
            @RequestParam String date,
            @RequestParam String type) {
        return mealCalendarService.getMealsByType(date, type);
    }
}