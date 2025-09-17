package com.neusoft.mainservice.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.neusoft.mainservice.po.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
@Mapper
public interface UserDao extends BaseMapper<User>{


    /**
     * 按健康管家姓名模糊查询
     * @param type 用户类型（健康管家）
     * @param name 健康管家姓名（支持模糊匹配）
     * @return 匹配的健康管家列表
     */
    List<User> searchHealthManagersByName(Integer type, String name);

    /**
     * 分页查询护工（type=1，status=1）
     *
     * @param page 分页信息
     * @param name 姓名（可选）
     * @return 分页结果
     */
    @Select("""
            SELECT * 
            FROM user
            WHERE type = 1
              AND status = 1
              AND (#{name} IS NULL OR name LIKE CONCAT('%', #{name}, '%'))
            """)
    IPage<User> selectCaregiverPage(IPage<User> page, @Param("name") String name);

    /**
     * 按照姓名模糊搜索用户
     * @param name 用户姓名（支持模糊匹配）
     * @return 匹配的用户列表
     */
    List<User> searchUsersByName(String name);

//添加新用户
//更新新用户

    /**
     * 逻辑删除用户
     * @param userId 用户的唯一标识符
     */
    int deleteUser(Integer userId);
    
	 /**
     * 获取所有的健康管家列表
     * @param type 用户类型（健康管家）
     * @return 健康管家列表
     */
     //@Select("SELECT * FROM user WHERE type = #{type}")
    List<User> getAllHealthManagers(Byte type);

    /**
     * 按健康管家姓名模糊查询
     * @param type 用户类型（健康管家）
     * @param name 健康管家姓名（支持模糊匹配）
     * @return 匹配的健康管家列表
     */
    //@Select("SELECT * FROM user WHERE type = #{type} AND name LIKE CONCAT('%', #{name}, '%')")
    List<User> searchHealthManagersByName(Byte type, String name);

    /**
     * 获取可用的用户列表
     * @return 所有用户的列表
     */


    List<User> getAllUsers();


    //新加的在下面

    /**
     * 恢复被逻辑删除的用户（更新status为启用）
     * @param userId 用户ID
     * @return 影响行数
     */
    @Update("UPDATE user SET status = 1 WHERE user_id = #{userId} AND status = 0")
    int restoreUser(Integer userId);

    /**
     * 查询所有被逻辑删除的用户（status=0，假设0为删除状态）
     * @return 被删除用户列表
     */
    @Select("SELECT * FROM user WHERE status = 0")
    List<User> listDeletedUsers();


    @Select("SELECT * FROM user")
    List<User> listTotalUsers();

    /**
     * 检查账号是否已存在（包含逻辑删除用户）
     * @param account 账号
     * @return true=已存在，false=不存在
     */
    @Select("SELECT COUNT(1) FROM user WHERE account = #{account}")
    boolean existsAccount(String account);

    /**
     * 按条件查询删除的用户
     */
    @Select("SELECT * FROM user WHERE status = 0 AND name LIKE CONCAT('%', #{name}, '%')")
    List<User> selectDeletedUserByName(String name);


    /**
     * 自定义更新方法，不包含status条件，允许更新任何状态的用户
     * @param user 用户实体
     * @return 更新的记录数
     */
    @Update("UPDATE user " +
            "SET account=#{user.account}, " +
            "password=#{user.password}, " +
            "name=#{user.name}, " +
            "tel=#{user.tel}, " +
            "email=#{user.email}, " +
            "type=#{user.type} ," +
            "status=#{user.status} "+
            "WHERE user_id=#{user.userId}")
    int updateUser(@Param("user") User user);
    
    @Select("SELECT * FROM user WHERE account = #{account} AND password = #{password}")
    User findUserByAccountAndPassword(@Param("account") String account, @Param("password") String password);

    @Select("SELECT COUNT(*) FROM user WHERE account = #{account}")
    int accountExists(@Param("account") String account);
    
    @Select("SELECT * FROM user WHERE user_id=#{userId} ")
    User selectById(@Param("userId") int userId);
    
    @Select("SELECT COUNT(*) FROM user WHERE type = 1 AND status = 1")
    Long countActiveCaretakers();

}
