package com.neusoft.mainservice.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.concurrent.TimeUnit;
@Mapper
public interface RedisDao {
//	向redis中存储数据的方法
	
	void set(String key,String value,long time,TimeUnit unit);
	
//	从redis中读取数据的方法
	
	String get(String key);

}
