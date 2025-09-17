package com.neusoft.NursingHome.controller;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.neusoft.NursingHome.dao.RedisDao;
@CrossOrigin("*")
@RequestMapping("/redis")
@RestController
public class RedisController {
	
	@Autowired
	private RedisDao rd;
	
	@PostMapping("/save")
	public String save(String key,String val) {
//		rd.set(key, val);
		rd.set(key, val,16*60*60,TimeUnit.SECONDS);
		return "ok";
	}
	@GetMapping("/read")
	public String read(String key) {
		return rd.get(key);
	}
	

}
