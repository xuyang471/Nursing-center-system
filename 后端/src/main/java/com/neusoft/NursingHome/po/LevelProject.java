package com.neusoft.NursingHome.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

public class LevelProject {
	@TableId(type = IdType.AUTO) // 实际数据库主键列名
    private Integer id;           // 关联ID
    private Integer levelId;      // 护理等级ID
    private Integer projectId;    // 护理项目ID
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public Integer getLevelId() {
		return levelId;
	}
	public void setLevelId(Integer levelId) {
		this.levelId = levelId;
	}
	public Integer getProjectId() {
		return projectId;
	}
	public void setProjectId(Integer projectId) {
		this.projectId = projectId;
	}
    

}
