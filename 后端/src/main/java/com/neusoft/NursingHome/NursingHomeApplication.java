package com.neusoft.NursingHome;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.neusoft.NursingHome.dao")
public class  NursingHomeApplication {

	public static void main(String[] args) {
		SpringApplication.run(NursingHomeApplication.class, args);
	}

}
