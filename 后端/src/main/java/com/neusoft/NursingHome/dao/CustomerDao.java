package com.neusoft.NursingHome.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.*;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.NursingHome.po.Customer;

public interface CustomerDao extends BaseMapper<Customer> {
	/**
	 * 通过客户类型筛选（护理/自理） type 客户类型
	 */
	@Select("SELECT * FROM customer WHERE type = #{status} ORDER BY customer_id DESC")
    List<Customer> selectByStatus(@Param("status") int status);

	@Select("SELECT * FROM customer WHERE customer_id = #{id}")
	Customer getCustomerById(@Param("id") Integer id);
	
	
	
	@Update("UPDATE customer SET name = #{name}, age = #{age}, gender = #{gender}, id_num = #{idNum}, status = #{status},blood_type = #{bloodType}, family = #{family}, tel = #{tel},type = #{type},deadline=#{deadline}, image=#{image} WHERE customer_id = #{customerId}")
	int updateCustomer(Customer customer);
	
	
	@Update("UPDATE customer SET status = #{status} WHERE customer_id = #{customerId}")
	int updateCustomerStatus(@Param("customerId") Integer customerId,@Param("status") Integer status);
	/**
     * 根据客户 ID 设置护理级别
     * @param customerId 客户 ID
     * @param levelId 护理级别 ID
     * @return 受影响的行数
     */
    @Update("UPDATE customer SET level_id = #{levelId} WHERE customer_id = #{customerId}")
    int setLevelForCustomer(@Param("customerId") int customerId, @Param("levelId") int levelId);

	/**
	 * 通过姓名模糊查询客户 name 客户姓名
	 */
    @Select("SELECT * FROM customer WHERE status = 1 AND name LIKE CONCAT('%', #{name}, '%')")
    List<Customer> selectCustomerByName(@Param("name") String name);

	/**
	 * 通过客户类型筛选（护理/自理） type 客户类型
	 */
	List<Customer> selectByType(String type);

	/**
	 * 根据ID查询客户详情 id 客户ID
	 */
	Customer selectCustomerById(Integer id);

	/**
	 * 获取所有没有健康管家的护理老人
	 */
	List<Customer> getCustomersWithoutHealthManager();

	/**
	 * 分配健康管家 customerId 客户ID userId 护工ID
	 */
    @Update("""
            UPDATE customer
            SET user_id = #{userId}
            WHERE customer_id = #{customerId}
            """)
	int assignmentManagerToCustomer(@Param("userId") Integer userId, @Param("customerId") Integer customerId);

	/**
	 * 查询护工服务的所有客户 userId 护工ID
	 */
	List<Customer> selectByUserId(Integer userId);

	/**
	 * 将客户的护工置为空 customerId 客户ID
	 */
	int deleteUser(Integer customerId);

	/**
	 * 逻辑删除客户（更新status为0） customerId 客户ID
	 */
	@Update("UPDATE customer SET status = 0 WHERE customer_id = #{customerId}")

	int logicalDelete(@Param("customerId") Integer customerId);
	
//	添加和修改客户baseMapper已有
	 /**
     * 根据客户 ID 移除其关联的护理级别
     * @param customerId 客户的唯一标识符
     * @return 移除是否成功
     */
    int removeCustomerLevel(Integer customerId);
    /**
     * 通过老人类型和姓名模糊查询客户
     * @param name 客户姓名
     * @return 客户列表
     */
    List<Customer> searchCustomersByNameAndType(String name,String type);
    /**
     * 获取未分配的客户列表
     *
     * @return 客户列表
     */
    @Select("""
            SELECT *
            FROM customer
            WHERE user_id IS NULL
            AND status=1
            """)
    List<Customer> getAvailableCustomers();
    
    @Update("UPDATE customer SET level_id = null WHERE customer_id = #{customerId}")
    int removeLevelForCustomer(@Param("customerId") int customerId);
    /**
     * 查询护工服务的所有客户
     *
     * @param userId 护工 ID
     * @return 客户列表
     */
    @Select("""
            SELECT *
            FROM customer
            WHERE user_id = #{userId}
            """)
    List<Customer> getCustomersByUserId(@Param("userId") Integer userId);
    @Update("""
            UPDATE customer
            SET user_id = NULL
            WHERE customer_id = #{customerId}
            """)
    int removeHealthManagerFromCustomer(@Param("customerId") Integer customerId);
    
    /**
     * 根据客户 ID 查询客户姓名
     *
     * @param customerId 客户 ID
     * @return 客户姓名
     */
    @Select("SELECT * FROM customer WHERE customer_id = #{customerId}")
    Customer getCustomerNameByCustomerId(@Param("customerId") Integer customerId);
    
    @Select("SELECT customer_id FROM customer WHERE id_num = #{idNum}")
Customer queryCustomerByIdNum(String idNum);
    
    @Select("SELECT c.* FROM customer c where c.bed_id = #{bedId}")
    Customer getCustomerByBedId(@Param("bedId") Integer bedId);
    
    @Select("SELECT COUNT(*) FROM customer WHERE status IN (1, 2, 3)")
    Long countActiveCustomers();
    
    @Select("SELECT level_id, COUNT(*) AS count FROM customer WHERE status IN (1, 2,3) GROUP BY level_id")
    List<Map<String, Object>> countCustomersByLevelId();
    
    @Select("""
            SELECT 
                DATE_FORMAT(check_in_time, '%Y-%m') AS month,
                SUM(CASE WHEN type = 0 THEN 1 ELSE 0 END) AS careElderlyCount,
                SUM(CASE WHEN type = 1 THEN 1 ELSE 0 END) AS selfElderlyCount
            FROM customer
            WHERE status IN (1, 2, 3)
            GROUP BY DATE_FORMAT(check_in_time, '%Y-%m')
            ORDER BY month
        """)
        List<Map<String, Object>> countElderlyByMonth();
    

 // 新增的 DAO 层方法
 @Update("UPDATE customer SET bed_id = #{bedId} WHERE customer_id = #{id}")
 Integer updateBedIdForCustomer(@Param("id") Integer id, @Param("bedId") Integer bedId);
	@Options(useGeneratedKeys = true, keyProperty = "customerId")
	@Insert("INSERT INTO customer (name, age, gender, id_num, blood_type, family, tel, building, bed_id, check_in_time, deadline, level_id, user_id, status, type, image) VALUES (#{name}, #{age}, #{gender}, #{idNum}, #{bloodType}, #{family}, #{tel}, #{building}, #{bedId}, #{checkInTime}, #{deadline}, #{levelId}, #{userId}, #{status}, #{type}, #{image})")
	int insertWithCheckInTime(Customer customer);

	/**
	 * 查询客户年龄分布，返回每个年龄段的人数
	 */
	@Select("""
        SELECT
            CASE
                WHEN age BETWEEN 0 AND 20 THEN '0-20'
                WHEN age BETWEEN 21 AND 40 THEN '21-40'
                WHEN age BETWEEN 41 AND 60 THEN '41-60'
                WHEN age BETWEEN 61 AND 80 THEN '61-80'
                ELSE '81+'
            END AS ageRange,
            COUNT(*) AS count
        FROM customer
        WHERE status IN (1,2,3)
        GROUP BY ageRange
        ORDER BY ageRange
    """)
	List<Map<String, Object>> getCustomerAgeDistribution();

	/**
	 * 查询每个护工服务的客户人数及护工姓名
	 */
	@Select("""
        SELECT u.user_id, u.name as caretakerName, COUNT(c.customer_id) as customerCount
        FROM user u
        LEFT JOIN customer c ON u.user_id = c.user_id AND c.status IN (1,2,3)
        WHERE u.type = 1 AND u.status = 1
        GROUP BY u.user_id, u.name
        ORDER BY customerCount DESC
    """)
	List<Map<String, Object>> getCaretakerCustomerCounts();

	@Select("""
        SELECT
            CASE
                WHEN TIMESTAMPDIFF(MONTH, check_in_time, NOW()) < 3 THEN '0-3个月'
                WHEN TIMESTAMPDIFF(MONTH, check_in_time, NOW()) < 6 THEN '3-6个月'
                WHEN TIMESTAMPDIFF(MONTH, check_in_time, NOW()) < 12 THEN '6-12个月'
                ELSE '1年以上'
            END AS stayRange,
            COUNT(*) AS count
        FROM customer
        WHERE status IN (1,2,3)
        GROUP BY stayRange
        ORDER BY
          MIN(TIMESTAMPDIFF(MONTH, check_in_time, NOW()))
    """)
    List<Map<String, Object>> getCustomerStayDurationDistribution();

    @Update("UPDATE customer SET status = #{status}, user_id = NULL WHERE customer_id = #{customerId}")
    int updateStatusAndRemoveUser(@Param("customerId") Integer customerId, @Param("status") Integer status);

    @Select("SELECT * FROM customer WHERE tel = #{tel} AND password = #{password} LIMIT 1")
    Customer findByTelAndPassword(@Param("tel") String tel, @Param("password") String password);

    @Update("UPDATE customer SET password = #{password} WHERE customer_id = #{customerId}")
    int updatePassword(@Param("customerId") Integer customerId, @Param("password") String password);
}
