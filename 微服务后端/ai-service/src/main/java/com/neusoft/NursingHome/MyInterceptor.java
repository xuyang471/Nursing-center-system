package com.neusoft.NursingHome;

import java.io.PrintWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.NursingHome.dao.RedisDao;
import com.neusoft.NursingHome.po.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class MyInterceptor implements HandlerInterceptor {
	@Autowired
	private RedisDao rd;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		// TODO Auto-generated method stub
		System.out.println("访问过程经过了拦截器");
        String clientType = request.getHeader("X-Client-Type");
        if ("miniapp".equals(clientType)) {
            return true;
        }
		String sentToken=request.getHeader("token");
		System.out.println("获取到的令牌为"+sentToken);
//		如果前端不能提供令牌，则阻止前端继续访问
		if(sentToken==null) {
//			PrintWriter属于字符型输出流子类
			PrintWriter pw=response.getWriter();
			pw.print("invalid token");
			pw.close();
//			通过返回false阻止访问控制器
			return false;
		}else{
//			截取到user_name
			String userJson= com.neusoft.NursingHome.JWTTool.parseToken(sentToken);
			ObjectMapper om=new ObjectMapper();
			User user=om.readValue(userJson, User.class);
//			到redis中按照userName取出相应的令牌
			String stroedToken=rd.get(String.valueOf(user.getUserId()));
			System.out.println("redis"+stroedToken);
			if(!sentToken.equals(stroedToken)) {
				PrintWriter pw=response.getWriter();
				pw.print("guoqi");
				pw.close();
				return false;
			}
		}
		return true;
	}

}
