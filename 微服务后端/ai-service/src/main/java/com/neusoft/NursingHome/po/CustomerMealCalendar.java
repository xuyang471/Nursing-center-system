package com.neusoft.NursingHome.po;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableId;

public class CustomerMealCalendar {
	@TableId
    private Integer id;           // 记录ID
    private Integer customerId;   // 客户ID
    private String info;          // 特殊需求
    private String time;            // 实际用餐时间
    private Integer calendarId;   // 餐食日历ID
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public Integer getCustomerId() {
		return customerId;
	}
	public void setCustomerId(Integer customerId) {
		this.customerId = customerId;
	}
	public String getInfo() {
		return info;
	}
	public void setInfo(String info) {
		this.info = info;
	}
	

	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public Integer getCalendarId() {
		return calendarId;
	}
	public void setCalendarId(Integer calendarId) {
		this.calendarId = calendarId;
	}
    
    

}
