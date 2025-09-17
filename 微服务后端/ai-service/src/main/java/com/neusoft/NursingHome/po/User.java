package com.neusoft.NursingHome.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;

public class User {
	@TableId(
			value = "user_id",  // 数据库字段名
			type = IdType.AUTO  // 自增策略
	)
    private Integer userId;       // 用户ID
    private String account;       // 登录账号
    private String password;      // 密码
    private String name;          // 姓名
    private String tel;           // 联系电话
    private String email;         // 邮箱
    private Byte type;            // 用户类型（0:管理员 1:护工）

	@TableLogic(value = "1", delval = "0")
    private Byte status;          // 状态（0:禁用 1:启用）

    private String image;

	public Integer getUserId() {
		return userId;
	}
	public void setUserId(Integer userId) {
		this.userId = userId;
	}
	public String getAccount() {
		return account;
	}
	public void setAccount(String account) {
		this.account = account;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getTel() {
		return tel;
	}
	public void setTel(String tel) {
		this.tel = tel;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public Byte getType() {
		return type;
	}
	public void setType(Byte type) {
		this.type = type;
	}
	public Byte getStatus() {
		return status;
	}
	public void setStatus(Byte status) {
		this.status = status;
	}
	public String getImage() { return image; }
	public void setImage(String image) { this.image = image; }
    

}
