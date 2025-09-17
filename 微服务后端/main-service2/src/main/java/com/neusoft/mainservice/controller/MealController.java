package com.neusoft.mainservice.controller;


import com.neusoft.mainservice.po.Meal;
import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.service.MealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/meal")

public class MealController {

    @Autowired
    private MealService mealService;
	@Value("${file.upload}")
    private String uploadDir;


    /**
     * 添加新的食物
     * @param meal 食物对象
     * @return 添加结果的 ResponseBean
     */
	@PostMapping("/add")
    public ResponseBean addMeal(
            @RequestParam("mealName") String mealName,
            @RequestParam("image") MultipartFile image,
            @RequestParam("price") BigDecimal price) {
        boolean addedMeal = mealService.addMeal(mealName, image, price);
        if (addedMeal) {
            return new ResponseBean<>(addedMeal);
        } else {
            return new ResponseBean<>(500, "添加失败");
        }
    }
    
    @GetMapping
    public ResponseBean<List<Meal>> getAllMeals(@RequestParam(value = "mealName", required = false) String mealName) {
        List<Meal> meals = mealService.getAllMeals(mealName);
        return new ResponseBean<>(meals);
    }
    
    
    @GetMapping("/image/{fileName}")
    public ResponseEntity<byte[]> getImage(@PathVariable String fileName) {
        String filePath = uploadDir + fileName;
        File file = new File(filePath);

        if (!file.exists()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        try (InputStream inputStream = new FileInputStream(file)) {
            byte[] fileContent = new byte[(int) file.length()];
            inputStream.read(fileContent);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(getMediaType(fileName));
            headers.setContentLength(fileContent.length);

            return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private static org.springframework.http.MediaType getMediaType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1);
        switch (extension.toLowerCase()) {
            case "png":
                return org.springframework.http.MediaType.IMAGE_PNG;
            case "jpg":
            case "jpeg":
                return org.springframework.http.MediaType.IMAGE_JPEG;
            case "gif":
                return org.springframework.http.MediaType.IMAGE_GIF;
            default:
                return org.springframework.http.MediaType.APPLICATION_OCTET_STREAM;
        }
    }
    

    @GetMapping("/count")
    public ResponseBean<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", mealService.getTotalCount());
        return new ResponseBean<>(stats);
    }
    @DeleteMapping("/delete/{mealId}")
    public ResponseBean deleteMeal(@PathVariable Long mealId) {
        boolean deleted = mealService.deleteMeal(mealId);
        if (deleted) {
            return new ResponseBean<>(200, "删除成功");
        } else {
            return new ResponseBean<>(500, "删除失败");
        }
    }
    
    @GetMapping("/{mealId}")
    public ResponseBean<Meal> getMealById(@PathVariable Long mealId) {
        Meal meal = mealService.getMealById(mealId);
        return new ResponseBean<>(meal);
    }
}