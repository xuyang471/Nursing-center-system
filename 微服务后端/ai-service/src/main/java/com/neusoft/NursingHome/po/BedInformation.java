package com.neusoft.NursingHome.po;

import com.baomidou.mybatisplus.annotation.TableId;

public class BedInformation {
	@TableId
    private Integer bedId;        // 床位ID
    private Byte status;          // 状态（0:空闲 1:外出 2：有人）
    private String floor;         // 楼层
    private String room;          // 房间号
    private String number;        // 床位号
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
	public String getFloor() {
		return floor;
	}
	public void setFloor(String floor) {
		this.floor = floor;
	}
	public String getRoom() {
		return room;
	}
	public void setRoom(String room) {
		this.room = room;
	}
	public String getNumber() {
		return number;
	}
	public void setNumber(String number) {
		this.number = number;
	}

}
