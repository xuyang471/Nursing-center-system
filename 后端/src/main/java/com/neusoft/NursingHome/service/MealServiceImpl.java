package com.neusoft.NursingHome.service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.neusoft.NursingHome.dao.MealDao;
import com.neusoft.NursingHome.po.Meal;



@Service
public class MealServiceImpl implements MealService {
	
	@Value("${file.upload}")
    private String uploadDir;

	@Autowired
	private MealDao mealDao;

    public boolean addMeal(String mealName, MultipartFile image,BigDecimal price) {
        Meal meal = new Meal();
        meal.setMealName(mealName);
        meal.setPrice(price);
        meal.setStatus(1);

        // 只取原始文件名最后一段，防止带路径
        String originalName = image.getOriginalFilename();
        if (originalName != null && originalName.contains("/")) {
            originalName = originalName.substring(originalName.lastIndexOf("/") + 1);
        }
        if (originalName != null && originalName.contains("\\")) {
            originalName = originalName.substring(originalName.lastIndexOf("\\") + 1);
        }
        String uniqueFileName = UUID.randomUUID() + "_" + originalName;
        // 确保 uploadDir 以 / 结尾
        String dir = uploadDir.endsWith("/") ? uploadDir : uploadDir + "/";
        String imagePath = dir + uniqueFileName;

        try {
            image.transferTo(new File(imagePath));
            meal.setImage(uniqueFileName); // 只存文件名
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        return mealDao.insertMeal(meal)>0;
    }

	@Override
	public List<Meal> getAllMeals(String mealName){
		return mealDao.getAllMeals(mealName);
	}
	

    public int getTotalCount() {
        return mealDao.getTotalCount();
    }
    
    public boolean deleteMeal(Long mealId) {
        try {
            // 1. 查询菜品信息（用于删除图片）
            Meal meal = mealDao.getMealById(mealId);
            if (meal == null) {
                return false;
            }
            
            // 2. 删除数据库记录
            int rowsAffected = mealDao.deleteMeal(mealId);
            if (rowsAffected == 0) {
                return false;
            }
            
            
            return true;
        } catch (Exception e) {
            // 记录日志
            return false;
        }
    }
    
    public Meal getMealById(Long mealId) {
        return mealDao.getMealById(mealId);
    }

	
	

}
