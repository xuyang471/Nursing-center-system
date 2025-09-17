package com.neusoft.NursingHome.controller;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.neusoft.NursingHome.po.Meal;
import com.neusoft.NursingHome.po.MealCalendar;
import com.neusoft.NursingHome.po.ResponseBean;
import com.neusoft.NursingHome.service.MealCalendarService;

@RestController
@RequestMapping("/mealcalendar")
@CrossOrigin("*")
public class MealCalendarController {


    @Autowired
    private MealCalendarService mealCalendarService;

    @GetMapping("/by-date-type")
    public ResponseBean<List<MealCalendar>> getMealsByDateAndType(
            @RequestParam String date,
            @RequestParam String type) {
        List<MealCalendar> meals = mealCalendarService.getMealsByDateAndType(date, type);
        return new ResponseBean<>(meals);
    }

    @GetMapping("/available-meals")
    public ResponseBean<List<Meal>> getAvailableMeals(
            @RequestParam String date,
            @RequestParam String type,
            @RequestParam(required = false) String mealName) {
        List<Meal> availableMeals = mealCalendarService.getAvailableMeals(date, type, mealName);
        return new ResponseBean<>(availableMeals);
    }

    @PostMapping("/add")
    public ResponseBean addMealToCalendar(
            @RequestParam Integer mealId,
            @RequestParam String date,
            @RequestParam String type) {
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