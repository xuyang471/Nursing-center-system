package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.NursingHome.dao.BedInformationDao;
import com.neusoft.NursingHome.dao.BedUseDao;
import com.neusoft.NursingHome.dao.CustomerDao;
import com.neusoft.NursingHome.dao.MealDao;
import com.neusoft.NursingHome.dao.NursingLevelDao;
import com.neusoft.NursingHome.dao.NursingProjectDao;
import com.neusoft.NursingHome.dao.UserDao;
import com.neusoft.NursingHome.po.Customer;
import com.neusoft.NursingHome.po.PageResponseBean;
@Service
public class CustomerServiceImpl implements CustomerService {
	@Autowired
	private CustomerDao cd;
	
	@Autowired
	private NursingProjectDao nursingProjectMapper;
	
	@Autowired
	private NursingLevelDao nursingLevelMapper;
	
	@Autowired
    private UserDao userMapper;
	
	@Autowired
    private BedInformationDao bedInformationMapper;

    @Autowired
    private MealDao mealMapper;
    
    @Autowired
    private BedUseDao bedUseDao;



	@Override
	public PageResponseBean<List<Customer>> pageCustomersByName(Long current, Long pageSize, String name,Integer status) {
	    IPage<Customer> page = new Page<>(current, pageSize);
	    QueryWrapper<Customer> queryWrapper = new QueryWrapper<>();
	    queryWrapper.eq("status", status);
	    queryWrapper.orderByDesc("customer_id"); 
	    if (name != null && !name.isEmpty()) {
	        queryWrapper.like("name", name);
	    }
	    IPage<Customer> result = cd.selectPage(page, queryWrapper);
	    List<Customer> list = result.getRecords();
	    long total = result.getTotal();
	    PageResponseBean<List<Customer>> rb = new PageResponseBean<>();
	    if (total > 0) {
	        rb.setStates(200);
	        rb.setData(list);
	        rb.setTotal(total);
	    } else {
	        rb.setData(new ArrayList<>());
	        rb.setTotal(0);
	        rb.setStates(500);
	        rb.setMsg("no data");
	    }
	    return rb;
	}

	@Override
	public List<Customer> getCustomersByType(String type) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public boolean setLevelForCustomer(Customer levelCustomer) {
	    // 根据实际情况调整查询和更新逻辑
	    return cd.setLevelForCustomer(levelCustomer.getCustomerId(), levelCustomer.getLevelId()) > 0;
	}
	

	@Override
	public Customer getCustomerById(Integer id) {
		return cd.getCustomerById(id);
	}

	@Override
	public List<Customer> getCustomersWithoutHealthManager() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean assignHealthManagerToCustomer(Integer customerId, Integer userId) {
		// TODO Auto-generated method stub
		return cd.assignmentManagerToCustomer(userId, customerId) > 0;
	}

	@Override
	public List<Customer> getCustomersByUserId(Integer userId) {
		// TODO Auto-generated method stub
		return cd.getCustomersByUserId(userId);
	}

	@Override
	public boolean removeHealthManagerFromCustomer(Integer customerId) {
		// TODO Auto-generated method stub
		return cd.removeHealthManagerFromCustomer(customerId) > 0;
	}

	@Override
	public boolean logicalDeleteCustomer(Integer customerId) {

		return cd.logicalDelete(customerId) > 0;
	}

	@Override
	public int addCustomer(Customer customer) {

		cd.insertWithCheckInTime(customer);

		return customer.getCustomerId() ;
	}

	@Override
	public boolean updateCustomer(Customer customer) {
		// TODO Auto-generated method stub
		
		// 如果客户信息更新成功，更新床位使用记录
        if (cd.updateCustomer(customer) > 0 && customer.getDeadline() != null) {
            Integer bedId = bedUseDao.findBedIdByCustomerId(customer.getCustomerId());
            if (bedId != null) {
                int bedUseUpdated = bedUseDao.updateBedUseEndTime(
                        bedId,
                        customer.getCustomerId(),
                        customer.getDeadline()
                );
                return bedUseUpdated > 0;
            }
        }

        return false;
    }
	
	@Override
	public boolean updateCustomerStatus(Integer customerId,Integer status) {
		// TODO Auto-generated method stub
		return cd.updateCustomerStatus(customerId,status) > 0;
	}

	@Override
	public boolean removeCustomerLevel(Integer customerId) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public List<Customer> searchCustomersByNameAndType(String name, String type) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Customer> searchCustomersByNameWithoutUserId(String name) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public PageResponseBean<List<Customer>> pageCustomersByStatus(Long current, Long pageSize, int status,int type) {
	    IPage<Customer> page = new Page<>(current, pageSize);
	    QueryWrapper<Customer> queryWrapper = new QueryWrapper<>();
	    queryWrapper.eq("status", status);
	    if(type==0||type==1) {
	    queryWrapper.eq("type", type);
	    }
	    queryWrapper.orderByDesc("customer_id"); 
	    IPage<Customer> result = cd.selectPage(page, queryWrapper);
	    List<Customer> list = result.getRecords();
	    long total = result.getTotal();
	    PageResponseBean<List<Customer>> rb = new PageResponseBean<>();
	    if (total > 0) {
	    	rb.setStates(200);;
	        rb.setData(list);
	        rb.setTotal(total);
	    } else {
	        rb.setData(new ArrayList<>());
	        rb.setTotal(0);
	        rb.setStates(500);
	        rb.setMsg("no data");
	    }
	    return rb;
	}
	
	
	@Override
	public List<Customer> selectByStatus(int status) {
		// TODO Auto-generated method stub
		return cd.selectByStatus(1);
	}
	
	public PageResponseBean<List<Customer>> pageCustomersByType(Long current, Long pageSize, String name,Integer userId) {
	    // 初始化分页对象
	    IPage<Customer> page = new Page<>(current, pageSize);
	    
	    // 创建查询条件构造器
	    QueryWrapper<Customer> queryWrapper = new QueryWrapper<>();
	    
	    // 添加固定条件，例如 status = 1（可以根据实际需求调整）
        queryWrapper.in("status", 1, 2); // 固定条件：status = 1 或 status = 2
	    queryWrapper.orderByDesc("customer_id"); 
	    
	    // 如果 name 不为空，则添加模糊查询条件
	    if (name != null && !name.isEmpty()) {
	        queryWrapper.like("name", name);
	    }
	 // 如果 name 不为空，则添加模糊查询条件
	    if (userId != null) {
	        queryWrapper.like("user_Id", userId);
	    }
	    

	        queryWrapper.eq("type", 0);
	    
	    // 执行分页查询
	    IPage<Customer> result = cd.selectPage(page, queryWrapper);
	    
	    // 获取查询结果和总记录数
	    List<Customer> list = result.getRecords();
	    long total = result.getTotal();
	    
	    // 创建响应对象
	    PageResponseBean<List<Customer>> rb = new PageResponseBean<>();
	    
	    // 判断查询结果是否为空
	    if (total > 0) {
	        rb.setStates(200); // 设置成功状态码
	        rb.setData(list);  // 设置查询结果
	        rb.setTotal(total); // 设置总记录数
	    } else {
	        rb.setData(new ArrayList<>()); // 设置空数据列表
	        rb.setTotal(0); // 设置总记录数为0
	        rb.setStates(500); // 设置失败状态码
	        rb.setMsg("no data"); // 设置失败消息
	    }
	    
	    return rb;
	}
	public PageResponseBean<List<Customer>> pageCustomersByUserId(Long current, Long pageSize, String name,Integer userId) {
	    // 初始化分页对象
	    IPage<Customer> page = new Page<>(current, pageSize);
	    
	    // 创建查询条件构造器
	    QueryWrapper<Customer> queryWrapper = new QueryWrapper<>();
	    
	    // 添加固定条件，例如 status = 1（可以根据实际需求调整）
	    queryWrapper.eq("status", 1);
	    
	    queryWrapper.eq("user_id", userId);
	    queryWrapper.orderByDesc("customer_id"); 
	    
	    // 如果 name 不为空，则添加模糊查询条件
	    if (name != null && !name.isEmpty()) {
	        queryWrapper.like("name", name);
	    }
	    

	        queryWrapper.eq("type", 0);
	    
	    // 执行分页查询
	    IPage<Customer> result = cd.selectPage(page, queryWrapper);
	    
	    // 获取查询结果和总记录数
	    List<Customer> list = result.getRecords();
	    long total = result.getTotal();
	    
	    // 创建响应对象
	    PageResponseBean<List<Customer>> rb = new PageResponseBean<>();
	    
	    // 判断查询结果是否为空
	    if (total > 0) {
	        rb.setStates(200); // 设置成功状态码
	        rb.setData(list);  // 设置查询结果
	        rb.setTotal(total); // 设置总记录数
	    } else {
	        rb.setData(new ArrayList<>()); // 设置空数据列表
	        rb.setTotal(0); // 设置总记录数为0
	        rb.setStates(500); // 设置失败状态码
	        rb.setMsg("no data"); // 设置失败消息
	    }
	    
	    return rb;
	}
	@Override
	public boolean removeLevelForCustomer(int customerId) {
	    // 根据实际情况调整查询和更新逻辑
	    return cd.removeLevelForCustomer(customerId) > 0;
	}
	/**
     * 获取未分配的客户列表
     *
     * @return 客户列表
     */
    public List<Customer> getAvailableCustomers() {
        return cd.getAvailableCustomers();
    }
    
    public Customer getCustomerNameByCustomerId(Integer customerId) {
        return cd.getCustomerNameByCustomerId(customerId);
    }
    public Customer queryCustomerByIdNum(String idNum) {
        return cd.queryCustomerByIdNum(idNum);
    }
    
    public Customer getCustomerByBedId(Integer bedId) {
        return cd.getCustomerByBedId(bedId);
    }
    
public Map<String, Object> getHomeStats() {
        Map<String, Object> stats = new HashMap<>();

        // 客户统计 (状态为1、2、3的总和)
        Long customerCount = cd.countActiveCustomers();
        stats.put("customerCount", customerCount);

        // 护理项目统计 (del=0)
        Long nursingProjectCount = nursingProjectMapper.countActiveNursingProjects();
        stats.put("nursingProjectCount", nursingProjectCount);

        // 护工统计 (type=1 且 status=1)
        Long caretakerCount = userMapper.countActiveCaretakers();
        stats.put("caretakerCount", caretakerCount);

        // 床位总数
        Long bedCount = bedInformationMapper.countAllBeds();
        stats.put("bedCount", bedCount);

        // 菜品总数 (status=1)
        Long dishCount = mealMapper.countActiveMeals();
        stats.put("dishCount", dishCount);

        return stats;
    }

public Map<String, Object> getPie() {
        // 获取按 levelId 分组的客户数量
        List<Map<String, Object>> customerCountByLevel = cd.countCustomersByLevelId();

        // 获取所有护理级别
        List<Map<String, Object>> nursingLevelCounts = new ArrayList<>();

        for (Map<String, Object> entry : customerCountByLevel) {
            Integer levelId = (Integer) entry.get("level_id");
            Long count = (Long) entry.get("count");

            String levelName;
            if (levelId == null) {
                levelName = "自理组";
            } else {
                levelName = nursingLevelMapper.getLevel(levelId).getLevelName();
                if (levelName == null) {
                    levelName = "未知级别";
                }
            }

            nursingLevelCounts.add(Map.of("name", levelName, "value", count));
        }



        Map<String, Object> stats = new HashMap<>();
        stats.put("nursingLevelCounts", nursingLevelCounts);

        return stats;
    }

public Map<String, Object> getElderlyStats() {
    // 获取按月份分组的护理老人和自理老人数量
    List<Map<String, Object>> elderlyStatsByMonth = cd.countElderlyByMonth();

    // 将结果转换为适合前端展示的格式
    List<String> months = new ArrayList<>();
    List<Integer> careElderlyData = new ArrayList<>();
    List<Integer> selfElderlyData = new ArrayList<>();

    for (Map<String, Object> entry : elderlyStatsByMonth) {
        String month = (String) entry.get("month");
        Integer careElderlyCount = ((Number) entry.get("careElderlyCount")).intValue();
        Integer selfElderlyCount = ((Number) entry.get("selfElderlyCount")).intValue();

        months.add(month);
        careElderlyData.add(careElderlyCount);
        selfElderlyData.add(selfElderlyCount);
    }

    // 确保月份顺序正确（从早到晚）
    Map<String, Integer> careElderlyMap = new LinkedHashMap<>();
    Map<String, Integer> selfElderlyMap = new LinkedHashMap<>();

    for (Map<String, Object> entry : elderlyStatsByMonth) {
        String month = (String) entry.get("month");
        Integer careElderlyCount = ((Number) entry.get("careElderlyCount")).intValue();
        Integer selfElderlyCount = ((Number) entry.get("selfElderlyCount")).intValue();

        careElderlyMap.put(month, careElderlyCount);
        selfElderlyMap.put(month, selfElderlyCount);
    }

    // 按月份排序
    List<String> sortedMonths = months.stream().sorted().collect(Collectors.toList());
    List<Integer> sortedCareElderlyData = new ArrayList<>();
    List<Integer> sortedSelfElderlyData = new ArrayList<>();

    for (String month : sortedMonths) {
        sortedCareElderlyData.add(careElderlyMap.get(month));
        sortedSelfElderlyData.add(selfElderlyMap.get(month));
    }

    Map<String, Object> stats = new HashMap<>();
    stats.put("months", sortedMonths);
    stats.put("careElderlyData", sortedCareElderlyData);
    stats.put("selfElderlyData", sortedSelfElderlyData);

    return stats;
}

@Override
public Map<String, Object> getCustomerAgeDistribution() {
    List<Map<String, Object>> raw = cd.getCustomerAgeDistribution();
    // 组装前端雷达图需要的数据格式
    List<String> ageRanges = new ArrayList<>();
    List<Integer> counts = new ArrayList<>();
    for (Map<String, Object> entry : raw) {
        ageRanges.add((String) entry.get("ageRange"));
        counts.add(((Number) entry.get("count")).intValue());
    }
    Map<String, Object> result = new HashMap<>();
    result.put("ageRanges", ageRanges);
    result.put("counts", counts);
    return result;
}

@Override
public List<Map<String, Object>> getCaretakerCustomerCounts() {
    return cd.getCaretakerCustomerCounts();
}

@Override
public Map<String, Object> getCustomerStayDurationDistribution() {
    List<Map<String, Object>> raw = cd.getCustomerStayDurationDistribution();
    List<String> stayRanges = new ArrayList<>();
    List<Integer> counts = new ArrayList<>();
    for (Map<String, Object> entry : raw) {
        stayRanges.add((String) entry.get("stayRange"));
        counts.add(((Number) entry.get("count")).intValue());
    }
    Map<String, Object> result = new HashMap<>();
    result.put("stayRanges", stayRanges);
    result.put("counts", counts);
    return result;
}

    @Override
    public boolean updateStatusAndRemoveUser(Integer customerId, Integer status) {
        return cd.updateStatusAndRemoveUser(customerId, status) > 0;
    }

    @Override
    public Customer findByTelAndPassword(String tel, String password) {
        return cd.findByTelAndPassword(tel, password);
    }

    @Override
    public boolean updatePassword(Integer customerId, String password) {
        return cd.updatePassword(customerId, password) > 0;
    }


}
