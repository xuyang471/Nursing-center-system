package com.neusoft.NursingHome.po;

import java.util.Date;

public class MealCalendar {
    private Integer calendarId;
    private Integer mealId;
    private String date;
    private String type;


	// Getters and Setters
    public Integer getCalendarId() {
        return calendarId;
    }

    public void setCalendarId(Integer calendarId) {
        this.calendarId = calendarId;
    }

    public Integer getMealId() {
        return mealId;
    }

    public void setMealId(Integer mealId) {
        this.mealId = mealId;
    }

    public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}