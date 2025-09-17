package com.neusoft.mainservice.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import java.util.Date;

public class CheckOutRecord {
	@TableId(type = IdType.AUTO) // 实际数据库主键列名
	private Integer checkoutId; // 退住ID
	private Integer customerId; // 客户ID
	private Integer checkoutType; // 退住类型（0:正常退住 1:死亡退住）
	private Integer status; // 状态（0:已提交 1:审核通过 2:审核不通过）
	private Date checkTime; // 审核时间
	private Integer userId; // 操作人员ID
	private String checkoutReason;// 退住原因
	private Date checkoutTime; // 退住时间
	private String checkReason; // 审核备注
    // 新增字段，用于存储 Customer 表的 name
    @TableField(exist = false) // 表示该字段不是数据库表中的字段
    private String name;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}

	public Integer getCheckoutId() {
		return checkoutId;
	}

	public void setCheckoutId(Integer checkoutId) {
		this.checkoutId = checkoutId;
	}

	public Integer getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Integer customerId) {
		this.customerId = customerId;
	}

	

	public Integer getCheckoutType() {
		return checkoutType;
	}

	public void setCheckoutType(Integer checkoutType) {
		this.checkoutType = checkoutType;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Date getCheckTime() {
		return checkTime;
	}

	public void setCheckTime(Date checkTime) {
		this.checkTime = checkTime;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getCheckoutReason() {
		return checkoutReason;
	}

	public void setCheckoutReason(String checkoutReason) {
		this.checkoutReason = checkoutReason;
	}

	public Date getCheckoutTime() {
		return checkoutTime;
	}

	public void setCheckoutTime(Date checkoutTime) {
		this.checkoutTime = checkoutTime;
	}

	public String getCheckReason() {
		return checkReason;
	}

	public void setCheckReason(String checkReason) {
		this.checkReason = checkReason;
	}

}
