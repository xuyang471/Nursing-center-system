package com.neusoft.NursingHome.daoimpl;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

import com.neusoft.NursingHome.dao.RedisDao;



//Dao层专用注解
@Repository
@Primary  // 标记为首选 Bean
public class RedisDaoImpl implements RedisDao {
	@Autowired
	private RedisTemplate redisTemplate;

	@Override
	public void set(String key, String value,long time,TimeUnit unit) {
		// TODO Auto-generated method stub
		ValueOperations vo=redisTemplate.opsForValue();
		vo.set(key, value,time,unit);
	}

	@Override
	public String get(String key) {
		// TODO Auto-generated method stub
		ValueOperations vo=redisTemplate.opsForValue();
		String val=(String)vo.get(key);
		return val;
	}
 
}
