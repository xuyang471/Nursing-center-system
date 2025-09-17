package com.neusoft.mainservice.controller;

import com.neusoft.mainservice.po.Customer;
import com.neusoft.mainservice.po.PageResponseBean;
import com.neusoft.mainservice.po.ResponseBean;
import com.neusoft.mainservice.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/customer")

public class CustomerController {
	
	@Value("${file.upload}")
    private String uploadDir;

    @Autowired
    private CustomerService customerService;

    /**
     * 查询所有的客户
     * @return 包含客户列表的 ResponseBean
     */
    @GetMapping("/all")
    public PageResponseBean<List<Customer>> getAllCustomers(@RequestParam("current") Long current,@RequestParam("pageSize") Long pageSize,@RequestParam("status") int status,
    		@RequestParam(name = "type", required = false) Integer type ) {
    	 Integer typeValue = (type != null) ? type : 2;
        PageResponseBean<List<Customer>> pageResponseBean = customerService.pageCustomersByStatus(current, pageSize, status,type);
        return pageResponseBean;
    }
    
    
    /**
     * 根据客户 ID 查询客户姓名
     *
     * @param customerId 客户 ID
     * @return 客户姓名
     */
    @GetMapping("/name")
    public ResponseBean<Customer> getCustomerNameById(@RequestParam("customerId") Integer customerId) {
        Customer customer = customerService.getCustomerNameByCustomerId(customerId);
        return new ResponseBean<Customer>(customer);
}

    /**
     * 通过姓名模糊查询客户
     * @param name 客户姓名
     * @return 包含客户列表的 ResponseBean
     */
    @GetMapping("/search")
    public PageResponseBean<List<Customer>> searchCustomers(
        @RequestParam("current") Long current,
        @RequestParam("pageSize") Long pageSize,
        @RequestParam(value = "name", required = false) String name,
        @RequestParam("status") Integer status
    ) {
        return customerService.pageCustomersByName(current, pageSize, name,status);
    }

    /**
     * 通过客户类型筛选（护理/自理）

     * @return 包含客户列表的 ResponseBean
     */
    @GetMapping("/type")
    public PageResponseBean<List<Customer>> getCustomersByType(@RequestParam("current") Long current,
            @RequestParam("pageSize") Long pageSize,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "userId", required = false) Integer userId
            ) {
        return customerService.pageCustomersByType(current,pageSize,name,userId);
    }
    
    @GetMapping("/{customerId}")
    public ResponseBean<Customer> getCustomerById(@PathVariable("customerId") Integer customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        return new ResponseBean<>(customer);
    }

    /**
     * 获取客户年龄分布
     */
    @GetMapping("/age-distribution")
    public ResponseBean<Map<String, Object>> getCustomerAgeDistribution() {
        Map<String, Object> data = customerService.getCustomerAgeDistribution();
        return new ResponseBean<>(data);
    }

    /**
     * 获取所有没有健康管家的护理老人
     * @return 包含客户列表的 ResponseBean
     */
    @GetMapping("/withoutManager")
    public ResponseBean<List<Customer>> getCustomersWithoutHealthManager() {
        List<Customer> customers = customerService.getCustomersWithoutHealthManager();
        return new ResponseBean<>(customers);
    }

    /**
     * 分配健康管家
     * @param customerId 客户 ID
     * @param userId 健康管家 ID
     * @return 操作结果的 ResponseBean
     */
    @PostMapping("/assignManager")
    public ResponseBean<Boolean> assignHealthManagerToCustomer(
            @RequestParam("customerId") Integer customerId,
            @RequestParam(value = "userId", required = false) Integer userId) {
        // 兼容 userId 为空字符串或 null
        if (userId == null) {
            // 解绑健康管家
            boolean result = customerService.assignHealthManagerToCustomer(customerId, null);
            return new ResponseBean<>(result);
        }
        boolean result = customerService.assignHealthManagerToCustomer(customerId, userId);
        return new ResponseBean<>(result);
    }

    /**
     * 查询护工服务的所有客户
     * @param userId 护工 ID
     * @return 包含客户列表的 ResponseBean
     */
    @GetMapping("/userId")
    public ResponseBean<List<Customer>> getCustomersByUserId(@RequestParam("userId") Integer userId) {
        List<Customer> customers = customerService.getCustomersByUserId(userId);
        return new ResponseBean<>(customers);
    }

    /**
     * 将客户的护工置为空
     * @param customerId 客户 ID
     * @return 操作结果的 ResponseBean
     */
    @PostMapping("/removeManager")
    public ResponseBean<Boolean> removeHealthManagerFromCustomer(@RequestParam("customerId") Integer customerId) {
        boolean result = customerService.removeHealthManagerFromCustomer(customerId);
        return new ResponseBean<>(result);
    }

    /**
     * 逻辑删除客户
     * @param customerId 客户 ID
     * @return 删除结果的 ResponseBean
     */
    @PostMapping("/delete")
    public ResponseBean<Boolean> logicalDeleteCustomer(@RequestParam("customerId") Integer customerId) {
        boolean result = customerService.logicalDeleteCustomer(customerId);
        return new ResponseBean<>(result);
    }

    /**
     * 添加客户
     * @param customer 客户对象
     * @return 添加结果的 ResponseBean
     */
    @PostMapping("/add")
    public ResponseBean<Boolean> addCustomer(
            @ModelAttribute Customer customer,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar,
            @RequestParam(value = "checkInTime", required = false) String checkInTimeStr,
            @RequestParam(value = "deadline", required = false) String deadlineStr
    ) {
        System.out.println("addCustomer invoked!!!");
        // 手动设置日期字段
        try {
            if (checkInTimeStr != null && !checkInTimeStr.isEmpty()) {
                customer.setCheckInTime(java.sql.Timestamp.valueOf(checkInTimeStr + " 00:00:00"));
            }
            if (deadlineStr != null && !deadlineStr.isEmpty()) {
                customer.setDeadline(java.sql.Date.valueOf(deadlineStr));
            }
        } catch (Exception e) {
            return new ResponseBean<>(500, "日期格式错误: " + e.getMessage());
        }
        if (avatar != null && !avatar.isEmpty()) {
            String uniqueFileName = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
            // 保证目录存在
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            // 拼接相对路径
            String relativePath = "/upload/" + uniqueFileName;
            String imageUrl = uploadDir + File.separator + uniqueFileName;
            try {
                avatar.transferTo(new File(imageUrl));
                customer.setImage(relativePath);
            } catch (IOException e) {
                e.printStackTrace();
                return new ResponseBean<>(500, "文件上传失败: " + e.getMessage());
            }
        }
        int result = customerService.addCustomer(customer);
        if (result > 0) {
            return new ResponseBean<>(true);
        } else {
            return new ResponseBean<>(500, "添加失败");
        }
    }

    /**
     * 更新客户信息
     * @param customer 更新后的客户对象
     * @return 更新结果的 ResponseBean
     */
    @PutMapping("/update")
    public ResponseBean<Boolean> updateCustomer(@RequestBody Customer customer) {
        boolean result = customerService.updateCustomer(customer);
        return new ResponseBean<>(result);
    }
    @PutMapping("/updatestatus")
    public ResponseBean<Boolean> updateCustomerStatus(@RequestParam("customerId") Integer customerId,@RequestParam("status") Integer status) {
        boolean result = customerService.updateCustomerStatus(customerId,status);
        return new ResponseBean<>(result);
    }
    @PutMapping("/updatestatusAndRemoveUser")
    public ResponseBean<Boolean> updateStatusAndRemoveUser(@RequestParam("customerId") Integer customerId, @RequestParam("status") Integer status) {
        boolean result = customerService.updateStatusAndRemoveUser(customerId, status);
        return new ResponseBean<>(result);
    }
    @PostMapping("/setLevel")
    public ResponseBean<Boolean> setLevelForCustomer(@RequestBody Customer levelCustomer) {
        boolean result = customerService.setLevelForCustomer(levelCustomer);
        return new ResponseBean<>(result);
    }
    /**
     * 根据客户 ID 移除其关联的护理级别
     * @param customerId 客户的唯一标识符
     * @return 移除结果的 ResponseBean
     */
    @DeleteMapping("/level/{customerId}")
    public ResponseBean<Boolean> removeCustomerLevel(@PathVariable("customerId") Integer customerId) {
        boolean result = customerService.removeCustomerLevel(customerId);
        return new ResponseBean<>(result);
    }
    @GetMapping("/searchByNameAndType")
    public ResponseBean<List<Customer>> searchCustomersByNameAndType(
            @RequestParam("name") String name,
            @RequestParam("type") String type) {
        List<Customer> customers = customerService.searchCustomersByNameAndType(name, type);
        return new ResponseBean<>(customers);
    }
    /**
     * 获取未分配的客户列表
     *
     * @return 客户列表
     */
    @GetMapping("/available")
    public ResponseBean<List<Customer>> getAvailableCustomers() {
        List<Customer> customers = customerService.getAvailableCustomers();
        return new ResponseBean<>(customers);
    }
    /**
     * 移除客户护理级别
     * @param levelCustomer 包含客户 ID 的对象
     * @return 移除结果的 ResponseBean
     */
    @PutMapping("/removeLevel")
    public ResponseBean<Boolean> removeLevelForCustomer(@RequestBody Customer levelCustomer) {
        boolean result = customerService.removeLevelForCustomer(levelCustomer.getCustomerId());
        return new ResponseBean<>(result);
    }
    
    @GetMapping("/nursing")
    public PageResponseBean<List<Customer>> getCustomersByUserId(
            @RequestParam("current") Long current,
            @RequestParam("pageSize") Long pageSize,
            @RequestParam("name") String name,
            @RequestParam("userId") Integer userId) {
        return customerService.pageCustomersByUserId(current, pageSize, name, userId);
    }
    
    @PostMapping("/query-by-idNum")
    public ResponseBean<Customer> queryCustomerByIdNum(@RequestBody Map<String, String> request) {
        String idNum = request.get("idNum");
        Customer customer = customerService.queryCustomerByIdNum(idNum);
        return new ResponseBean<>(customer);
    }
    
    @GetMapping("/by-bedId/{bedId}")
    public ResponseBean<Customer> getCustomerByBedId(@PathVariable Integer bedId) {
        Customer customer = customerService.getCustomerByBedId(bedId);
        return new ResponseBean<>(customer);
    }
    
    @GetMapping("/count")
    public Map<String, Object> getHomeStats() {
        return customerService.getHomeStats();
    }
    
    @GetMapping("/pie")
    public Map<String, Object> getPie() {
        return customerService.getPie();
    }
    
    @GetMapping("/tiao")
    public Map<String, Object> getElderlyStats() {
        return customerService.getElderlyStats();
    }

    /**
     * 获取各护工服务客户人数
     */
    @GetMapping("/caretaker-customer-counts")
    public ResponseBean<List<Map<String, Object>>> getCaretakerCustomerCounts() {
        List<Map<String, Object>> data = customerService.getCaretakerCustomerCounts();
        return new ResponseBean<>(data);
    }

    /**
     * 获取客户入住时长分布
     */
    @GetMapping("/stay-duration-distribution")
    public ResponseBean<Map<String, Object>> getCustomerStayDurationDistribution() {
        Map<String, Object> data = customerService.getCustomerStayDurationDistribution();
        return new ResponseBean<>(data);
    }

    @PostMapping("/login")
    public ResponseBean<Customer> customerLogin(@RequestBody Map<String, String> map) {
        String tel = map.get("tel");
        String password = map.get("password");
        Customer customer = customerService.findByTelAndPassword(tel, password);
        if (customer != null) {
            return new ResponseBean<>(customer);
        } else {
            return new ResponseBean<>(401, "账号或密码错误");
        }
    }

    /**
     * 修改客户密码
     */
    @PostMapping("/updatePassword")
    public ResponseBean<Boolean> updatePassword(@RequestBody Map<String, Object> map) {
        Integer customerId = (Integer) map.get("customerId");
        String password = (String) map.get("password");
        boolean result = customerService.updatePassword(customerId, password);
        if (result) {
            return new ResponseBean<>(true);
        } else {
            return new ResponseBean<>(500, "修改失败");
        }
    }
}