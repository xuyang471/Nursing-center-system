package com.neusoft.NursingHome.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class NursingAnalysisTool implements CustomToolExecutor {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public String getToolName() {
        return "nursing_analysis";
    }
    
    @Override
    public String getToolDescription() {
        return "提供护理院业务分析，包括床位使用情况、护理等级分布、餐食分析、入住统计、客户健康分析等";
    }
    
    @Override
    public String getSchema() {
        return """
            {
                "type": "object",
                "properties": {
                    "type": {
                        "type": "string",
                        "enum": ["bed_usage", "nursing_level", "meal_analysis", "occupancy_stats", "customer_health", "comprehensive"],
                        "description": "分析类型：床位使用、护理等级、餐食分析、入住统计、客户健康、综合分析"
                    }
                },
                "required": ["type"]
            }
            """;
    }
    
    @Override
    public String execute(String input) {
        try {
            JsonNode request = objectMapper.readTree(input);
            String analysisType = request.get("type").asText();
            
            switch (analysisType) {
                case "bed_usage":
                    return analyzeBedUsage();
                case "nursing_level":
                    return analyzeNursingLevel();
                case "meal_analysis":
                    return analyzeMeals();
                case "occupancy_stats":
                    return analyzeOccupancy();
                case "customer_health":
                    return analyzeCustomerHealth();
                case "comprehensive":
                    return analyzeComprehensive();
                default:
                    return createErrorResponse("不支持的分析类型: " + analysisType);
            }
            
        } catch (Exception e) {
            return createErrorResponse("分析执行失败: " + e.getMessage());
        }
    }
    
    private String analyzeBedUsage() {
        try {
            ObjectNode analysis = objectMapper.createObjectNode();
            analysis.put("analysisType", "bed_usage");
            
            // 总床位数
            String totalBedsSql = "SELECT COUNT(*) as total FROM bedinformation";
            int totalBeds = jdbcTemplate.queryForObject(totalBedsSql, Integer.class);
            analysis.put("totalBeds", totalBeds);
            
            // 已使用床位数（状态为2表示有人）
            String usedBedsSql = "SELECT COUNT(*) as used FROM bedinformation WHERE status = 2";
            int usedBeds = jdbcTemplate.queryForObject(usedBedsSql, Integer.class);
            analysis.put("usedBeds", usedBeds);
            
            // 空闲床位数（状态为0表示空闲）
            String emptyBedsSql = "SELECT COUNT(*) as empty FROM bedinformation WHERE status = 0";
            int emptyBeds = jdbcTemplate.queryForObject(emptyBedsSql, Integer.class);
            analysis.put("emptyBeds", emptyBeds);
            
            // 外出床位数（状态为1表示外出）
            String outBedsSql = "SELECT COUNT(*) as out FROM bedinformation WHERE status = 1";
            int outBeds = jdbcTemplate.queryForObject(outBedsSql, Integer.class);
            analysis.put("outBeds", outBeds);
            
            // 使用率
            double usageRate = totalBeds > 0 ? (double) usedBeds / totalBeds * 100 : 0;
            analysis.put("usageRate", Math.round(usageRate * 100.0) / 100.0);
            
            // 按楼层统计
            String floorStatsSql = "SELECT floor, COUNT(*) as count, " +
                    "SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as used, " +
                    "SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as empty, " +
                    "SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as out " +
                    "FROM bedinformation GROUP BY floor";
            List<Map<String, Object>> floorStats = jdbcTemplate.queryForList(floorStatsSql);
            ArrayNode floorArray = objectMapper.createArrayNode();
            for (Map<String, Object> floor : floorStats) {
                ObjectNode floorNode = objectMapper.createObjectNode();
                floorNode.put("floor", floor.get("floor").toString());
                floorNode.put("total", Integer.parseInt(floor.get("count").toString()));
                floorNode.put("used", Integer.parseInt(floor.get("used").toString()));
                floorNode.put("empty", Integer.parseInt(floor.get("empty").toString()));
                floorNode.put("out", Integer.parseInt(floor.get("out").toString()));
                floorArray.add(floorNode);
            }
            analysis.set("floorStats", floorArray);
            
            return objectMapper.writeValueAsString(analysis);
            
        } catch (Exception e) {
            return createErrorResponse("床位使用分析失败: " + e.getMessage());
        }
    }
    
    private String analyzeNursingLevel() {
        try {
            ObjectNode analysis = objectMapper.createObjectNode();
            analysis.put("analysisType", "nursing_level");
            
            // 护理等级分布
            String levelStatsSql = "SELECT nl.level_name, COUNT(c.customer_id) as count " +
                    "FROM nursinglevel nl " +
                    "LEFT JOIN customer c ON nl.level_id = c.level_id AND c.status = 1 " +
                    "WHERE nl.status = 1 " +
                    "GROUP BY nl.level_id, nl.level_name " +
                    "ORDER BY nl.level_id";
            List<Map<String, Object>> levelStats = jdbcTemplate.queryForList(levelStatsSql);
            
            ArrayNode levelArray = objectMapper.createArrayNode();
            int totalCustomers = 0;
            for (Map<String, Object> level : levelStats) {
                ObjectNode levelNode = objectMapper.createObjectNode();
                levelNode.put("levelName", level.get("level_name").toString());
                int count = Integer.parseInt(level.get("count").toString());
                levelNode.put("count", count);
                totalCustomers += count;
                levelArray.add(levelNode);
            }
            analysis.set("levelDistribution", levelArray);
            analysis.put("totalCustomers", totalCustomers);
            
            // 未分配护理等级的客户
            String unassignedSql = "SELECT COUNT(*) as count FROM customer WHERE level_id IS NULL AND status = 1";
            int unassignedCount = jdbcTemplate.queryForObject(unassignedSql, Integer.class);
            analysis.put("unassignedCustomers", unassignedCount);
            
            return objectMapper.writeValueAsString(analysis);
            
        } catch (Exception e) {
            return createErrorResponse("护理等级分析失败: " + e.getMessage());
        }
    }
    
    private String analyzeMeals() {
        try {
            ObjectNode analysis = objectMapper.createObjectNode();
            analysis.put("analysisType", "meal_analysis");
            
            // 餐食统计
            String mealStatsSql = "SELECT meal_name, price, status FROM meal ORDER BY meal_id";
            List<Map<String, Object>> mealStats = jdbcTemplate.queryForList(mealStatsSql);
            
            ArrayNode mealArray = objectMapper.createArrayNode();
            int activeMeals = 0;
            double totalValue = 0;
            
            for (Map<String, Object> meal : mealStats) {
                ObjectNode mealNode = objectMapper.createObjectNode();
                mealNode.put("mealName", meal.get("meal_name").toString());
                mealNode.put("price", meal.get("price").toString());
                mealNode.put("status", meal.get("status").toString());
                
                if (Integer.parseInt(meal.get("status").toString()) == 1) {
                    activeMeals++;
                    totalValue += Double.parseDouble(meal.get("price").toString());
                }
                
                mealArray.add(mealNode);
            }
            
            analysis.set("meals", mealArray);
            analysis.put("activeMeals", activeMeals);
            analysis.put("totalMealValue", Math.round(totalValue * 100.0) / 100.0);
            
            // 餐食日历统计
            String calendarStatsSql = "SELECT mc.type, COUNT(*) as count " +
                    "FROM mealcalendar mc " +
                    "JOIN meal m ON mc.meal_id = m.meal_id " +
                    "WHERE m.status = 1 " +
                    "GROUP BY mc.type";
            List<Map<String, Object>> calendarStats = jdbcTemplate.queryForList(calendarStatsSql);
            
            ArrayNode calendarArray = objectMapper.createArrayNode();
            for (Map<String, Object> calendar : calendarStats) {
                ObjectNode calendarNode = objectMapper.createObjectNode();
                calendarNode.put("mealType", calendar.get("type").toString());
                calendarNode.put("count", Integer.parseInt(calendar.get("count").toString()));
                calendarArray.add(calendarNode);
            }
            analysis.set("mealCalendar", calendarArray);
            
            return objectMapper.writeValueAsString(analysis);
            
        } catch (Exception e) {
            return createErrorResponse("餐食分析失败: " + e.getMessage());
        }
    }
    
    private String analyzeOccupancy() {
        try {
            ObjectNode analysis = objectMapper.createObjectNode();
            analysis.put("analysisType", "occupancy_stats");
            
            // 入住统计
            String occupancySql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as active, " +
                    "SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as checked_out " +
                    "FROM customer";
            Map<String, Object> occupancyStats = jdbcTemplate.queryForMap(occupancySql);
            
            analysis.put("totalCustomers", Integer.parseInt(occupancyStats.get("total").toString()));
            analysis.put("activeCustomers", Integer.parseInt(occupancyStats.get("active").toString()));
            analysis.put("checkedOutCustomers", Integer.parseInt(occupancyStats.get("checked_out").toString()));
            
            // 年龄分布
            String ageStatsSql = "SELECT " +
                    "CASE " +
                    "  WHEN age < 60 THEN '60岁以下' " +
                    "  WHEN age BETWEEN 60 AND 70 THEN '60-70岁' " +
                    "  WHEN age BETWEEN 71 AND 80 THEN '71-80岁' " +
                    "  WHEN age BETWEEN 81 AND 90 THEN '81-90岁' " +
                    "  ELSE '90岁以上' " +
                    "END as age_group, " +
                    "COUNT(*) as count " +
                    "FROM customer WHERE status = 1 GROUP BY age_group";
            List<Map<String, Object>> ageStats = jdbcTemplate.queryForList(ageStatsSql);
            
            ArrayNode ageArray = objectMapper.createArrayNode();
            for (Map<String, Object> age : ageStats) {
                ObjectNode ageNode = objectMapper.createObjectNode();
                ageNode.put("ageGroup", age.get("age_group").toString());
                ageNode.put("count", Integer.parseInt(age.get("count").toString()));
                ageArray.add(ageNode);
            }
            analysis.set("ageDistribution", ageArray);
            
            // 性别分布
            String genderStatsSql = "SELECT gender, COUNT(*) as count FROM customer WHERE status = 1 GROUP BY gender";
            List<Map<String, Object>> genderStats = jdbcTemplate.queryForList(genderStatsSql);
            
            ArrayNode genderArray = objectMapper.createArrayNode();
            for (Map<String, Object> gender : genderStats) {
                ObjectNode genderNode = objectMapper.createObjectNode();
                genderNode.put("gender", gender.get("gender").toString());
                genderNode.put("count", Integer.parseInt(gender.get("count").toString()));
                genderArray.add(genderNode);
            }
            analysis.set("genderDistribution", genderArray);
            
            return objectMapper.writeValueAsString(analysis);
            
        } catch (Exception e) {
            return createErrorResponse("入住统计分析失败: " + e.getMessage());
        }
    }
    
    private String analyzeCustomerHealth() {
        try {
            ObjectNode analysis = objectMapper.createObjectNode();
            analysis.put("analysisType", "customer_health");
            
            // 血型分布
            String bloodTypeSql = "SELECT blood_type, COUNT(*) as count FROM customer WHERE status = 1 AND blood_type IS NOT NULL GROUP BY blood_type";
            List<Map<String, Object>> bloodTypeStats = jdbcTemplate.queryForList(bloodTypeSql);
            
            ArrayNode bloodTypeArray = objectMapper.createArrayNode();
            for (Map<String, Object> bloodType : bloodTypeStats) {
                ObjectNode bloodTypeNode = objectMapper.createObjectNode();
                bloodTypeNode.put("bloodType", bloodType.get("blood_type").toString());
                bloodTypeNode.put("count", Integer.parseInt(bloodType.get("count").toString()));
                bloodTypeArray.add(bloodTypeNode);
            }
            analysis.set("bloodTypeDistribution", bloodTypeArray);
            
            // 客户类型分布
            String typeStatsSql = "SELECT " +
                    "CASE WHEN type = 0 THEN '护理老人' WHEN type = 1 THEN '自理老人' ELSE '未分类' END as customer_type, " +
                    "COUNT(*) as count " +
                    "FROM customer WHERE status = 1 GROUP BY type";
            List<Map<String, Object>> typeStats = jdbcTemplate.queryForList(typeStatsSql);
            
            ArrayNode typeArray = objectMapper.createArrayNode();
            for (Map<String, Object> type : typeStats) {
                ObjectNode typeNode = objectMapper.createObjectNode();
                typeNode.put("customerType", type.get("customer_type").toString());
                typeNode.put("count", Integer.parseInt(type.get("count").toString()));
                typeArray.add(typeNode);
            }
            analysis.set("customerTypeDistribution", typeArray);
            
            // 平均年龄
            String avgAgeSql = "SELECT AVG(age) as avg_age FROM customer WHERE status = 1 AND age IS NOT NULL";
            Double avgAge = jdbcTemplate.queryForObject(avgAgeSql, Double.class);
            analysis.put("averageAge", avgAge != null ? Math.round(avgAge * 100.0) / 100.0 : 0);
            
            return objectMapper.writeValueAsString(analysis);
            
        } catch (Exception e) {
            return createErrorResponse("客户健康分析失败: " + e.getMessage());
        }
    }
    
    private String analyzeComprehensive() {
        try {
            ObjectNode analysis = objectMapper.createObjectNode();
            analysis.put("analysisType", "comprehensive");
            
            // 综合统计
            String comprehensiveSql = "SELECT " +
                    "(SELECT COUNT(*) FROM customer WHERE status = 1) as active_customers, " +
                    "(SELECT COUNT(*) FROM bedinformation WHERE status = 2) as occupied_beds, " +
                    "(SELECT COUNT(*) FROM bedinformation) as total_beds, " +
                    "(SELECT COUNT(*) FROM user WHERE status = 1) as active_staff, " +
                    "(SELECT COUNT(*) FROM nursinglevel WHERE status = 1) as active_levels, " +
                    "(SELECT COUNT(*) FROM meal WHERE status = 1) as active_meals";
            Map<String, Object> comprehensiveStats = jdbcTemplate.queryForMap(comprehensiveSql);
            
            analysis.put("activeCustomers", Integer.parseInt(comprehensiveStats.get("active_customers").toString()));
            analysis.put("occupiedBeds", Integer.parseInt(comprehensiveStats.get("occupied_beds").toString()));
            analysis.put("totalBeds", Integer.parseInt(comprehensiveStats.get("total_beds").toString()));
            analysis.put("activeStaff", Integer.parseInt(comprehensiveStats.get("active_staff").toString()));
            analysis.put("activeLevels", Integer.parseInt(comprehensiveStats.get("active_levels").toString()));
            analysis.put("activeMeals", Integer.parseInt(comprehensiveStats.get("active_meals").toString()));
            
            // 计算使用率
            int totalBeds = Integer.parseInt(comprehensiveStats.get("total_beds").toString());
            int occupiedBeds = Integer.parseInt(comprehensiveStats.get("occupied_beds").toString());
            double occupancyRate = totalBeds > 0 ? (double) occupiedBeds / totalBeds * 100 : 0;
            analysis.put("occupancyRate", Math.round(occupancyRate * 100.0) / 100.0);
            
            return objectMapper.writeValueAsString(analysis);
            
        } catch (Exception e) {
            return createErrorResponse("综合分析失败: " + e.getMessage());
        }
    }
    
    private String createErrorResponse(String message) {
        try {
            ObjectNode response = objectMapper.createObjectNode();
            response.put("success", false);
            response.put("message", message);
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            return "{\"success\": false, \"message\": \"响应构建失败\"}";
        }
    }
} 