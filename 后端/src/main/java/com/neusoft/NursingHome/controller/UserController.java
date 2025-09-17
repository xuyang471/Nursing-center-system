package com.neusoft.NursingHome.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.NursingHome.JWTTool;
import com.neusoft.NursingHome.dao.RedisDao;
import com.neusoft.NursingHome.po.PageResponseBean;
import com.neusoft.NursingHome.po.ResponseBean;
import com.neusoft.NursingHome.po.User;
import com.neusoft.NursingHome.service.UserService;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/user")
@CrossOrigin("*")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private RedisDao rd;
    @Value("${file.upload}")
    private String uploadDir;
    /**
     * 分页查询护工（type=1，status=1）
     *
     * @param current 当前页码
     * @param pageSize 每页大小
     * @param name 姓名（可选）
     * @return 分页结果
     */
    @GetMapping("/caregiver/page")
    public PageResponseBean<List<User>> pageCaregivers(
            @RequestParam Long current,
            @RequestParam Long pageSize,
            @RequestParam(required = false) String name) {
        return userService.pageCaregivers(current, pageSize, name);
    }



    /**
     * 按健康管家姓名模糊查询
     * @param type 用户类型（健康管家）
     * @param name 健康管家姓名（支持模糊匹配）
     * @return 包含匹配的健康管家列表的 ResponseBean
     */
    @GetMapping("/healthmanagers/search")
    public ResponseBean<List<User>> searchHealthManagersByName(
            @RequestParam Byte type,
            @RequestParam String name) {

        if (type == null || StringUtils.isBlank(name)) {
            return new ResponseBean<>(400, "用户类型和姓名不能为空");
        }
        List<User> healthManagers = userService.searchHealthManagersByName(type, name);
        return new ResponseBean<>(healthManagers);
    }

    /**
     * 获取所有的用户列表
     * @return 包含所有用户列表的 ResponseBean
     */
    @GetMapping("/all")
    public ResponseBean<List<User>> getAllUsers() {
        List<User> users = userService.listTotalUsers();
        return new ResponseBean<>(users);
    }

//    @GetMapping("/totalsize")
//    public ResponseBean<Integer> getTotalsize(@RequestParam(value = "username", defaultValue = "") String username,
//                            @RequestParam(value = "type", defaultValue = "") String type,
//                            @RequestParam(value = "status", defaultValue = "") String status) {
//        List<User> users = userService.listTotalUsers();
//
//        // 过滤搜索条件
//        List<User> filteredUsers = new ArrayList<>();
//        for (User user : users) {
//            boolean usernameMatch = username.isEmpty() || user.getName().contains(username);
//            boolean typeMatch = type.isEmpty() || user.getType().toString().equals(type);
//            boolean statusMatch = status.isEmpty() || user.getStatus().toString().equals(status);
//            if (usernameMatch && typeMatch && statusMatch) {
//                filteredUsers.add(user);
//            }
//        }
//
//        return new ResponseBean<Integer>(filteredUsers.size());
//    }


    /**
     * 按照姓名模糊搜索用户
     * @param name 用户姓名（支持模糊匹配）
     * @return 包含匹配的用户列表的 ResponseBean
     */
    @GetMapping("/searchByName")
    public ResponseBean<List<User>> searchUsersByName(@RequestParam(required = false) String name) {
        if (name == null) {
            return new ResponseBean<>(400, "姓名不能为空");
        }
        List<User> users = userService.searchUsersByName(name);
        return new ResponseBean<>(users);
    }

    /**
     * 添加新用户
     * @param user 用户对象
     * @return 添加结果的 ResponseBean
     */
//    @PostMapping("/add")
//    public ResponseBean<Boolean> addUser(@RequestBody User user) {
//        boolean result = userService.addUser(user);
//        return result ? new ResponseBean<>(result):new ResponseBean<>(500, "添加失败");
//    }
    @PostMapping(value = "/add")
    public ResponseBean<Boolean> addUser(
            @RequestParam String account,
            @RequestParam String password,
            @RequestParam String name,
            @RequestParam String tel,
            @RequestParam String email,
            @RequestParam Byte type,
            @RequestParam Byte status,
            @RequestParam MultipartFile avatar
    ) {
        try {
            // 创建 User 对象并手动设置属性
            User user = new User();
            user.setAccount(account);
            user.setPassword(password);
            user.setName(name);
            user.setTel(tel);
            user.setEmail(email);
            user.setType(type);
            user.setStatus(status);

            // 处理头像文件上传（如果有）
            if (avatar != null && !avatar.isEmpty()) {
                // 验证文件类型
                String contentType = avatar.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    return new ResponseBean<>(400, "请上传图片文件");
                }

                String fileName = saveAvatar(avatar);
                user.setImage("/upload/"+fileName); // 设置头像文件名
            }

            // 添加用户到数据库
            boolean success = userService.addUser(user);

            // 返回结果
            return success ?
                    new ResponseBean<>(true) :
                    new ResponseBean<>(500, "添加用户失败");

        } catch (IOException e) {
            return new ResponseBean<>(500, "上传头像失败，请稍后重试");
        } catch (Exception e) {
            return new ResponseBean<>(500, "服务器内部错误");
        }
    }

    // 保存头像文件的方法
    private String saveAvatar(MultipartFile file) throws IOException {
        // 生成唯一文件名（UUID + 原始文件名）
        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            originalName = "avatar.png";
        }

        // 安全处理文件名（防止路径注入）
        originalName = originalName.substring(originalName.lastIndexOf("/") + 1);
        originalName = originalName.substring(originalName.lastIndexOf("\\") + 1);

        String fileName = UUID.randomUUID().toString() + "_" + originalName;

        // 构建保存路径（从配置中获取上传目录）
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(fileName);

        // 保存文件
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        // 返回文件名（不包含完整路径）
        return fileName;
    }



    /**
     * 更新用户信息
     * @param user 更新后的用户对象
     * @return 更新结果的 ResponseBean
     */
    @PutMapping("/update")
    public ResponseBean<Boolean> updateUser(@RequestBody User user) {

        if (user.getUserId() == null) {
            return new ResponseBean<>(400, "用户ID不能为空");
        }
        boolean result = userService.updateUser(user);
        return result ? new ResponseBean<>(result):new ResponseBean<>(500, "添加失败");
    }

    /**
     * 逻辑删除用户
     * @param userId 用户的唯一标识符
     * @return 删除结果的 ResponseBean
     */
    @DeleteMapping("/delete/{userId}")
    public ResponseBean<Boolean> deleteUser(@PathVariable Integer userId) {

        if (userId == null) {
            return new ResponseBean<>(400, "用户ID不能为空");
        }

        boolean result = userService.deleteUser(userId);
        return result ? new ResponseBean<>(result):new ResponseBean<>(500, "删除失败");
    }


    /**
     * 恢复被逻辑删除的用户
     */
    @PutMapping("/restore/{userId}")
    public ResponseBean<Boolean> restoreUser(@PathVariable Integer userId) {
        if (userId == null) {
            return new ResponseBean<>(400, "用户ID不能为空");
        }
        boolean result = userService.restoreUser(userId);
        return result ? new ResponseBean<>(result) : new ResponseBean<>(500, "恢复失败");
    }

    /**
     * 获取所有被逻辑删除的用户
     */
    @GetMapping("/getdeletedall")
    public ResponseBean<List<User>> listDeletedUsers() {
        List<User> deletedUsers = userService.listDeletedUsers();
        return new ResponseBean<>(deletedUsers);
    }

    /**
     * 检查账号是否已存在（包含已删除用户）
     */
    @GetMapping("/checkaccount/{account}")
    public ResponseBean<Boolean> existsAccount(@PathVariable String account) {
        if (StringUtils.isBlank(account)) {
            return new ResponseBean<>(400, "账号不能为空");
        }
        boolean exists = userService.existsAccount(account);
        return new ResponseBean<>(exists);
    }

    /**
     * 在被删除用户中按姓名模糊搜索
     */
    @GetMapping("/deleted/search")
    public ResponseBean<List<User>> selectDeletedUserByName(@RequestParam String name) {
        if (StringUtils.isBlank(name)) {
            return new ResponseBean<>(400, "搜索关键词不能为空");
        }
        List<User> users = userService.selectDeletedUserByName(name);
        return new ResponseBean<>(users);
    }


    @GetMapping("/list")
    public PageResponseBean<List<User>> getUserList(@RequestParam("current") int current,
                                                    @RequestParam("pageSize") int pageSize,
                                                    @RequestParam(value = "username", defaultValue = "") String username,
                                                    @RequestParam(value = "type", defaultValue = "") String type,
                                                    @RequestParam(value = "status", defaultValue = "") String status) {
        List<User> users = userService.listTotalUsers();

        // 过滤搜索条件
        List<User> filteredUsers = new ArrayList<>();
        for (User user : users) {
            boolean usernameMatch = username.isEmpty() || user.getName().contains(username);
            boolean typeMatch = type.isEmpty() || user.getType().toString().equals(type);
            boolean statusMatch = status.isEmpty() || user.getStatus().toString().equals(status);
            if (usernameMatch && typeMatch && statusMatch) {
                filteredUsers.add(user);
            }
        }

        // 分页处理
        int startIndex = (current - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, filteredUsers.size());


        PageResponseBean<List<User>> pageResponseBean = new PageResponseBean<>(filteredUsers.subList(startIndex, endIndex));
        pageResponseBean.setTotal(filteredUsers.size());
        return pageResponseBean;
    }

    @PostMapping("/login")
    public ResponseBean<?> login(@RequestBody User data) {
        try {
            User user = userService.login(data.getAccount(), data.getPassword());
            if (user != null) {
                // 创建一个包含 userId 和 type 的响应对象
                Map<String, Object> response = new HashMap<>();
                response.put("userId", user.getUserId()); // 假设 User 类中有 getUserId() 方法
                response.put("type", user.getType());     // 假设 User 类中有 getType() 方法

//			把登录者对象转为json
                ObjectMapper om=new ObjectMapper();
                String userJson=om.writeValueAsString(user);
                System.out.println("生成令牌前的json"+userJson);
//			把用户json传递给JWTTool的createToken方法
                String token=JWTTool.createToken(userJson);
                System.out.println(token);
//			把令牌存入redis中一份
                rd.set(String.valueOf(user.getUserId()), token, 16*60*60, TimeUnit.SECONDS);
//			同时传递给前端一份
                response.put("token",token );
                return new ResponseBean<>(response);
            } else {
                return new ResponseBean<>(500, "Invalid account or password");
            }
        } catch (Exception e) {
            if (e.getMessage().equals("Account does not exist")) {
                return new ResponseBean<>(501, "账号不存在");
            } else if (e.getMessage().equals("Incorrect password")) {
                return new ResponseBean<>(502, "密码错误");
            } else if (e.getMessage().equals("用户已被停用")) {
                return new ResponseBean<>(503, "用户已被停用");
            } else {
                return new ResponseBean<>(500, "Login failed");
            }
        }
    }
    @GetMapping("/careStaff")
    public ResponseBean<User> getCareStaff(@RequestParam int userId) {
        User user = userService.getUserById(userId);
        if (user != null) {
            return new ResponseBean<>(user);
        } else {
            return new ResponseBean<>(500, "用户不存在");
        }
    }
}