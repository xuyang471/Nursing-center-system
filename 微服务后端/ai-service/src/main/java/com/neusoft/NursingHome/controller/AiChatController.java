package com.neusoft.NursingHome.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.NursingHome.po.ResponseBean;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.neusoft.NursingHome.po.OutRecord;
import com.neusoft.NursingHome.po.PageResponseBean;

import java.util.List;

import com.neusoft.NursingHome.po.CheckOutRecord;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.neusoft.NursingHome.service.MealService;
import com.neusoft.NursingHome.po.CustomerProject;
import com.neusoft.NursingHome.service.CustomerProjectService;
import com.neusoft.NursingHome.po.Customer;
import com.neusoft.NursingHome.service.CustomerService;
import com.neusoft.NursingHome.po.NursingProject;
import com.neusoft.NursingHome.service.NursingProjectService;
import com.neusoft.NursingHome.po.NursingRecord;
import com.neusoft.NursingHome.service.NursingRecordService;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin("*")
public class AiChatController {

    
    @Autowired
    private OutRecordController outRecordController;
    
    @Autowired
    private CheckOutRecordController checkOutRecordController;

    @Autowired
    private MealService mealService;

    @Autowired
    private CustomerProjectService customerProjectService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private NursingProjectService nursingProjectService;
    @Autowired
    private NursingRecordService nursingRecordService;

    private final ChatModel chatModel;
    @Autowired
    public AiChatController(ChatModel chatModel) {
        super();
        this.chatModel = chatModel;
        // TODO Auto-generated constructor stub
    }


    private final ObjectMapper objectMapper = new ObjectMapper();


    /**
     * AI聊天接口，支持ChatClient调用
     */
    @PostMapping("/chat")
    public ResponseBean<String> chat(@RequestBody Map<String, Object> request) {
        try {
            String message = (String) request.get("message");
            if (message == null || message.trim().isEmpty()) {
                return new ResponseBean<>(500, "消息不能为空");
            }
            StringBuilder prompt = new StringBuilder();
            prompt.append("【规则说明】\n");
            prompt.append("你是东软颐养中心项目的智能AI助手，熟悉本平台的所有功能和使用流程。\n");
            prompt.append("东软颐养中心项目是一个为老年人提供全面养老服务的综合平台，包含系统管理员端、护工端、客户微信小程序端。\n");
            prompt.append("【系统管理员端】集成了客户管理、床位管理、护理管理、健康管家、膳食管理、用户管理等功能。管理员可登记新入住老人、审批外出/退住、管理床位、设定护理级别、分配健康管家、安排每日膳食、维护护工信息、接收消息通知等。\n");
            prompt.append("【护工端】可查看服务对象信息，发起外出/退住申请，填写护理单，查看护理信息，接收相关消息通知，管理个人信息。\n");
            prompt.append("【客户微信小程序端】为老人及家属提供护理项目购买、膳食安排、护理记录查看、外出/退住申请、个人信息管理等功能。\n");
            prompt.append("请根据用户问题，结合上述内容详细解答系统功能、使用流程、自动审批、膳食配置等相关问题。遇到系统介绍、功能说明、使用方法等问题时，请主动介绍本平台的结构和主要功能。\n");
            prompt.append("【结束规则说明】\n\n");
            prompt.append(message);
            Prompt prop = new Prompt(prompt.toString());
            // 用chatClient直接调用AI
            String aiReply = chatModel.call(prop).getResult().getOutput().getText();
            return new ResponseBean<>(aiReply);
        } catch (Exception e) {
            return new ResponseBean<>(500, "处理失败: " + e.getMessage());
        }
    }
    

    // 管理员功能接口
    @PostMapping("/auto-waichu-approve")
    public ResponseBean<Object> autoWaichuApprove() {
        PageResponseBean<List<OutRecord>> page = outRecordController.pageOutRecordsByStatus(1L, 1000L, 0, null);
        List<OutRecord> records = page.getData();
        if (records == null || records.isEmpty()) {
            return new ResponseBean<>("暂无待审批的外出申请");
        }
        StringBuilder prompt = new StringBuilder();
        prompt.append("【规则说明】\n");
        prompt.append("1. userId为空不影响审批判断。具体的详细分析中不要体现这一点\n");
        prompt.append("2. 外出时长等于planTime-outTime，其中planTime为计划回院时间，注意是回院时间，所以一定要晚于外出时间，这是非常正常的现象。如果回院时间早于外出时间才不能正常。outTime是外出时间，请你一定要理解。\n");
        prompt.append("3. 请判断外出理由outReason是否合理，是否是胡乱编写的，是否是正常理由，不要有胡乱打字的嫌疑。\n");
        prompt.append("4. 请判断people是否存在值，无人陪同的不允许外出。\n");
        prompt.append("5. 请判断tel是否存在值，没有预留联系电话的不允许外出。\n");
        prompt.append("请对以下外出审批记录进行逐条分析，判断是否可以通过，并给出建议（建议同意/建议拒绝）和详细理由。如果其他你觉得不合理的也可以写上，不局限于我给你的建议。详细理由写的时候要写中文名称，不要写字段的英文。返回JSON数组，每条包含outId、suggestion、reason、approve（true/false）。严格只返回JSON数组，不要输出任何解释、说明、总结、注释或其它内容。\n");
        for (OutRecord r : records) {
            prompt.append("外出记录：");
            prompt.append("outId:").append(r.getOutId()).append(", ");
            prompt.append("name:").append(r.getName()).append(", ");
            prompt.append("customerId:").append(r.getCustomerId()).append(", ");
            prompt.append("userId:").append(r.getUserId()).append(", ");
            prompt.append("outTime:").append(r.getOutTime()).append(", ");
            prompt.append("planTime:").append(r.getPlanTime()).append(", ");
            prompt.append("people:").append(r.getPeople()).append(", ");
            prompt.append("relationship:").append(r.getRelationship()).append(", ");
            prompt.append("outReason:").append(r.getOutReason()).append(", ");
            prompt.append("tel:").append(r.getTel()).append(", ");
            prompt.append("status:").append(r.getStatus()).append("\n");
        }
        Prompt chatPrompt = new Prompt(prompt.toString());
        ChatResponse response = chatModel.call(chatPrompt);
        String aiResult = response.getResult().getOutput().getText();
        String jsonArrayStr = aiResult;
        int start = aiResult.indexOf('[');
        int end = aiResult.lastIndexOf(']');
        if (start != -1 && end != -1 && end > start) {
            jsonArrayStr = aiResult.substring(start, end + 1);
        }
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        try {
            result = objectMapper.readValue(jsonArrayStr, objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
        } catch (Exception e) {
            return new ResponseBean<>(500, "AI分析结果解析失败: " + aiResult);
        }
        for (Map<String, Object> item : result) {
            Object outId = item.get("outId");
            if (outId != null) {
                OutRecord r = records.stream().filter(x -> x.getOutId().toString().equals(outId.toString())).findFirst().orElse(null);
                if (r != null) {
                    item.put("name", r.getName());
                    item.put("customerId", r.getCustomerId());
                    item.put("userId", r.getUserId());
                    item.put("outTime", r.getOutTime());
                    item.put("planTime", r.getPlanTime());
                    item.put("people", r.getPeople());
                    item.put("relationship", r.getRelationship());
                    item.put("outReason", r.getOutReason());
                    item.put("tel", r.getTel());
                    item.put("status", r.getStatus());
                }
            }
        }
        String model = response.getMetadata().getModel();
        Integer token = response.getMetadata().getUsage() != null ? response.getMetadata().getUsage().getTotalTokens() : null;
        System.out.println("AI模型: " + model);
        System.out.println("Token消耗: " + token);
        return new ResponseBean<>(result);
    }

    @PostMapping("/auto-tuizhu-approve")
    public ResponseBean<Object> autoTuizhuApprove() {
        PageResponseBean<List<CheckOutRecord>> page = checkOutRecordController.pageCheckOutRecordsByStatus(1L, 1000L, 0, null);
        List<CheckOutRecord> records = page.getData();
        if (records == null || records.isEmpty()) {
            return new ResponseBean<>("暂无待审批的退住申请");
        }
        StringBuilder prompt = new StringBuilder();
        prompt.append("【规则说明】\n");
        prompt.append("1. userId为空不影响审批判断，在详细理由中请不要体现这一点。\n");
        prompt.append("2. 请判断退住理由checkoutReason是否合理，是否是胡乱编写的，是否是正常理由，不要有胡乱打字的嫌疑。\n");
        prompt.append("3. 其它规则交由AI判断。\n");
        prompt.append("请对以下退住审批记录进行逐条分析，判断是否可以通过，并给出建议（建议同意/建议拒绝）、理由和详细分析过程（reasonDetail）。如果其他你觉得不合理的也可以写上，不局限于我给你的建议。详细理由写的时候要写中文名称，不要写字段的英文。返回JSON数组，每条包含checkoutId、suggestion、reason、reasonDetail、approve（true/false）。严格只返回JSON数组，不要输出任何解释、说明、总结、注释或其它内容。\n");
        for (CheckOutRecord r : records) {
            prompt.append("退住记录：");
            prompt.append("checkoutId:").append(r.getCheckoutId()).append(", ");
            prompt.append("name:").append(r.getName()).append(", ");
            prompt.append("customerId:").append(r.getCustomerId()).append(", ");
            prompt.append("userId:").append(r.getUserId()).append(", ");
            prompt.append("checkoutTime:").append(r.getCheckoutTime()).append(", ");
            prompt.append("checkoutType:").append(r.getCheckoutType()).append(", ");
            prompt.append("checkoutReason:").append(r.getCheckoutReason()).append(", ");
            prompt.append("status:").append(r.getStatus()).append("\n");
        }
        Prompt chatPrompt = new Prompt(prompt.toString());
        ChatResponse response = chatModel.call(chatPrompt);
        String aiResult = response.getResult().getOutput().getText();
        String jsonArrayStr = aiResult;
        int start = aiResult.indexOf('[');
        int end = aiResult.lastIndexOf(']');
        if (start != -1 && end != -1 && end > start) {
            jsonArrayStr = aiResult.substring(start, end + 1);
        }
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        try {
            result = objectMapper.readValue(jsonArrayStr, objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
        } catch (Exception e) {
            return new ResponseBean<>(500, "AI分析结果解析失败: " + aiResult);
        }
        for (Map<String, Object> item : result) {
            Object checkoutId = item.get("checkoutId");
            if (checkoutId != null) {
                CheckOutRecord r = records.stream().filter(x -> x.getCheckoutId().toString().equals(checkoutId.toString())).findFirst().orElse(null);
                if (r != null) {
                    item.put("name", r.getName());
                    item.put("customerId", r.getCustomerId());
                    item.put("userId", r.getUserId());
                    item.put("checkoutTime", r.getCheckoutTime());
                    item.put("checkoutType", r.getCheckoutType());
                    item.put("checkoutReason", r.getCheckoutReason());
                    item.put("status", r.getStatus());
                }
            }
        }
        String model = response.getMetadata().getModel();
        Integer token = response.getMetadata().getUsage() != null ? response.getMetadata().getUsage().getTotalTokens() : null;
        System.out.println("AI模型: " + model);
        System.out.println("Token消耗: " + token);
        return new ResponseBean<>(result);
    }
    @PostMapping("/auto-meal-calendar")
    public ResponseBean<String> autoMealCalendar() {
        // TODO: 实现自动安排明天膳食日历逻辑
        return new ResponseBean<>("【占位】自动安排明天膳食日历功能，待实现");
    }
    // 护工功能接口
    @PostMapping("/auto-today-nursing")
    public ResponseBean<Object> autoTodayNursing(@RequestBody Map<String, Object> request) {
        Integer userId = (Integer) request.get("userId");
        if (userId == null) {
            return new ResponseBean<>(500, "缺少userId参数");
        }
        // 1. 查该护工服务的所有status=1客户
        PageResponseBean<List<Customer>> customerPage = customerService.pageCustomersByType(1L, 9999L, null, userId);
        List<Customer> customers = customerPage.getData();
        if (customers == null || customers.isEmpty()) {
            return new ResponseBean<>("该护工暂无在院客户");
        }
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是东软颐养中心护理排班AI助手。请根据如下规则为每位客户自动生成今日护理任务卡片：\n");
        prompt.append("1. 只为status=1的客户排班。\n");
        prompt.append("2. customer_project表记录客户购买的护理项目，包括customer_id、project_id、buy_time、deadline、cycle、num、remaining、status。\n");
        prompt.append("3. nursingproject表查项目详情（projectName、cycle、num）。\n");
        prompt.append("4. nursing_record表统计护理记录条数，条数即已完成次数。\n");
        prompt.append("5. 你的目标是：在购买周期内，合理分布护理任务，确保每个项目在周期内完成所有护理次数，且护理间隔尽量均匀，不能集中在一天完成。今日未完成的护理优先安排。\n");
        prompt.append("6. 只返回JSON数组，每条为一条护理任务，包含：customerName（客户姓名）、projectName（项目名称）、planTime（今日建议执行时间，24小时制）。如果今日应执行多次护理，请为每一次都生成一条任务，分配不同时间。不要输出任何解释、说明、注释。\n");
        prompt.append("请根据下列数据生成今日护理任务卡片：\n");
        for (Customer customer : customers) {
            if (customer.getStatus() != 1) continue;
            // 2. 查客户所有护理项目
            PageResponseBean<List<com.neusoft.NursingHome.po.CustomerProject>> projectPage = customerProjectService.getCustomerProjectsByPage(1L, 9999L, customer.getCustomerId(), null);
            List<com.neusoft.NursingHome.po.CustomerProject> projects = projectPage.getData();
            if (projects == null || projects.isEmpty()) continue;
            for (com.neusoft.NursingHome.po.CustomerProject cp : projects) {
                // 3. 查项目详情
                com.neusoft.NursingHome.po.NursingProject project = nursingProjectService.getNursingProjectById(cp.getProjectId());
                // 4. 查护理记录
                List<com.neusoft.NursingHome.po.NursingRecord> records = nursingRecordService.getNursingRecordsByCustomerAndProject(cp.getCustomerId(), cp.getProjectId());
                int done = records != null ? records.size() : 0;
                int total = project != null ? project.getNum() : 0;
                int remaining = total - done;
                prompt.append(String.format("客户：%s，项目：%s，购买时间：%s，到期时间：%s，周期：%d天，频次：%d次，已完成：%d，剩余：%d，护理记录：",
                    customer.getName(), project != null ? project.getProjectName() : "-", cp.getBuyTime(), cp.getDeadline(), project != null ? project.getCycle() : 0, total, done, remaining));
                for (com.neusoft.NursingHome.po.NursingRecord nr : records) {
                    prompt.append(String.format("[时间：%s]", nr.getTime()));
                }
                prompt.append("\n");
            }
        }
        Prompt chatPrompt = new Prompt(prompt.toString());
        ChatResponse response = chatModel.call(chatPrompt);
        String aiResult = response.getResult().getOutput().getText();
        int start = aiResult.indexOf('[');
        int end = aiResult.lastIndexOf(']');
        String jsonStr = (start != -1 && end != -1 && end > start) ? aiResult.substring(start, end + 1) : aiResult;
        List<java.util.Map<String, Object>> result;
        try {
            result = objectMapper.readValue(jsonStr, objectMapper.getTypeFactory().constructCollectionType(List.class, java.util.Map.class));
        } catch (Exception e) {
            return new ResponseBean<>(500, "AI结果解析失败: " + aiResult);
        }
        return new ResponseBean<>(result);
    }
    @PostMapping("/recommend-tomorrow-nursing")
    public ResponseBean<String> recommendTomorrowNursing() {
        // TODO: 实现推荐明日护理安排逻辑
        return new ResponseBean<>("【占位】推荐明日护理安排功能，待实现");
    }

    /**
     * AI自动膳食配置接口（优化：AI需根据菜名判断餐次，返回mealId，附带模型和token信息）
     */
    @PostMapping("/auto-meal-plan")
    public ResponseBean<Object> autoMealPlan(@RequestParam("date") String date) {
        // 1. 查询所有可用膳食
        List<com.neusoft.NursingHome.po.Meal> allMeals = mealService.getAllMeals(null);
        List<com.neusoft.NursingHome.po.Meal> availableMeals = allMeals.stream().filter(m -> m.getStatus() == 1).toList();
        if (availableMeals.size() < 3) {
            return new ResponseBean<>(500, "可用膳食数量不足");
        }
        // 2. 构造AI提示，要求AI根据菜名判断适合的餐次，不能出现不合理搭配，每餐最多12个
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是专业营养师，请根据下列膳食名称，结合中国饮食习惯和常识，合理分配早餐、午餐、晚餐的推荐菜品。\n");
        prompt.append("分配规则,你要仔细研读，分配错误会有惩罚，你选餐时主要根据的字段就是mealName也就是膳食名称\n");
        prompt.append("1. 你需要根据mealName也就是膳食名称，按照你的认知，选择是早餐还是午餐还是晚餐推荐吃的呢？一定注意不能选错，例如：油闷大虾就不可以当早餐吃\n");
        prompt.append("2. 早餐应以清淡、易消化、主食、蛋类、豆制品、粥类、包子、鸡蛋、豆浆等为主，不能出现重油重辣或大虾、牛排、五花肉等重菜。\n");
        prompt.append("3. 午餐、晚餐可适当搭配肉类、鱼虾、蔬菜等，午餐可丰富些，晚餐要避免油腻和难消化。注意必须要有主食：例如米饭、馒头等\n");
        prompt.append("4. 早餐、午餐、晚餐的设置不超过12个膳食。如果种类不够，少于12个也是可以的，但是请不要为了凑数而瞎选\n");
        prompt.append("5. 只返回JSON对象：{\"breakfast\":[\"菜名1\",...],\"lunch\":[...],\"dinner\":[...]}，不要有任何注释、说明、总结。\n");
        prompt.append("可选膳食列表：\n");
        for (com.neusoft.NursingHome.po.Meal m : availableMeals) {
            prompt.append(m.getMealName()).append(";");
        }
        Prompt chatPrompt = new Prompt(prompt.toString());
        ChatResponse response = chatModel.call(chatPrompt);
        String aiResult = response.getResult().getOutput().getText();
        // 只截取JSON部分
        int start = aiResult.indexOf('{');
        int end = aiResult.lastIndexOf('}');
        String jsonStr = (start != -1 && end != -1 && end > start) ? aiResult.substring(start, end + 1) : aiResult;
        Map<String, List<String>> plan;
        try {
            plan = objectMapper.readValue(jsonStr, objectMapper.getTypeFactory().constructMapType(Map.class, String.class, List.class));
        } catch (Exception e) {
            return new ResponseBean<>(500, "AI结果解析失败: " + aiResult);
        }
        // 3. 用mealName匹配mealId，组装返回
        Map<String, List<Map<String, Object>>> result = new java.util.HashMap<>();
        for (String key : List.of("breakfast", "lunch", "dinner")) {
            List<String> names = plan.getOrDefault(key, List.of());
            List<Map<String, Object>> mealList = new java.util.ArrayList<>();
            for (String name : names) {
                com.neusoft.NursingHome.po.Meal found = availableMeals.stream().filter(m -> m.getMealName().equals(name)).findFirst().orElse(null);
                if (found != null) {
                    Map<String, Object> mealMap = new java.util.HashMap<>();
                    mealMap.put("mealId", found.getMealId());
                    mealMap.put("mealName", found.getMealName());
                    mealList.add(mealMap);
                }
            }
            result.put(key, mealList);
        }
        // 4. 附加模型和token信息
        String model = response.getMetadata().getModel();
        Integer token = response.getMetadata().getUsage() != null ? response.getMetadata().getUsage().getTotalTokens() : null;
        Map<String, Object> resp = new java.util.HashMap<>();
        resp.put("plan", result);
        resp.put("model", model);
        resp.put("token", token);
        return new ResponseBean<>(resp);
    }
} 