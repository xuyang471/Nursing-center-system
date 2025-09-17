package com.neusoft.NursingHome;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Component
public class InterceptorReg implements WebMvcConfigurer {
	@Autowired
	private HandlerInterceptor mi;
// 注册拦截器的方法
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		// TODO Auto-generated method stub
		
//		List<String> path=new ArrayList<>();
//		path.add("/user/login");
//		path.add("/meal/image");
//		path.add("/messages/*");
//		path.add("/upload/**");
//		path.add("/customer/login");
//		path.add("/api/ai/*");
//		path.add("file:///D:/nuesoft/nursing/back/test_mcp.html");
////		设定不拦截哪些映射路径
//		registry.addInterceptor(mi).excludePathPatterns(path);
//		WebMvcConfigurer.super.addInterceptors(registry);
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// 映射 /upload/** 到本地 upload 目录（请根据实际路径修改）
		registry.addResourceHandler("/upload/**")
				.addResourceLocations("file:D:/nuesoft/nursing/back/upload");
	}
}
