package com.neusoft.NursingHome.po;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

public class BedUse {
	@TableId
	private Integer useId; // 使用记录ID
	private Integer customerId; // 客户ID
	private Date beginTime; // 开始使用时间
	private Date endTime; // 结束使用时间
	private Integer bedId; // 床位ID
	private Byte status; // 状态（0:历史 1:当前）
	
    // 新增字段，用于存储客户姓名和床位号
    @TableField(exist = false) // 表示该字段不在表中
    private String customerName; // 客户姓名

    @TableField(exist = false) // 表示该字段不在表中
    private String number; // 床位号


	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public Integer getUseId() {
		return useId;
	}

	public void setUseId(Integer useId) {
		this.useId = useId;
	}

	public Integer getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Integer customerId) {
		this.customerId = customerId;
	}

	public Date getBeginTime() {
		return beginTime;
	}

	public void setBeginTime(Date beginTime) {
		this.beginTime = beginTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public Integer getBedId() {
		return bedId;
	}

	public void setBedId(Integer bedId) {
		this.bedId = bedId;
	}

	public Byte getStatus() {
		return status;
	}

	public void setStatus(Byte status) {
		this.status = status;
	}

}
