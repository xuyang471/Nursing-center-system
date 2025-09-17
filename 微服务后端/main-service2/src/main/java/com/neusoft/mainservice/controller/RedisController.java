package com.neusoft.mainservice.controller;

import com.neusoft.mainservice.dao.RedisDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;


@CrossOrigin("*")
@RequestMapping("/redis")
@RestController
public class RedisController {
	
	@Autowired
	private RedisDao rd;
	
	@PostMapping("/save")
	public String save(@RequestParam("key") String key,@RequestParam("val") String val) {
//		rd.set(key, val);
		rd.set(key, val,16*60*60,TimeUnit.SECONDS);
		return "ok";
	}
	@GetMapping("/read")
	public String read(@RequestParam("key") String key) {
		return rd.get(key);
	}
	

}
