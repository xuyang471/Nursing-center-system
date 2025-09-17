package com.neusoft.NursingHome.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.NursingHome.dao.UserDao;
import com.neusoft.NursingHome.po.PageResponseBean;
import com.neusoft.NursingHome.po.User;
@Service
public class UserServiceImpl implements UserService {
	@Autowired
	private UserDao userDao;

	/**
     * 分页查询护工（type=1，status=1）
     *
     * @param current 当前页码
     * @param pageSize 每页大小
     * @param name 姓名（可选）
     * @return 分页结果
     */
    public PageResponseBean<List<User>> pageCaregivers(Long current, Long pageSize, String name) {
        IPage<User> page = new Page<>(current, pageSize);
        IPage<User> result = userDao.selectCaregiverPage(page, name);

        List<User> list = result.getRecords();
        long total = result.getTotal();
        PageResponseBean<List<User>> responseBean = new PageResponseBean<>();

        if (total > 0) {
            responseBean.setStates(200);
            responseBean.setData(list);
            responseBean.setTotal(total);
        } else {
            responseBean.setData(new ArrayList<>());
            responseBean.setTotal(0);
            responseBean.setStates(500);
            responseBean.setMsg("No data");
        }

        return responseBean;
    }

	@Override
	public List<User> searchHealthManagersByName(Integer type, String name) {
		// TODO Auto-generated method stub
		return null;
	}

	
	@Override
	public List<User> getAllHealthManagers(Byte type) {
		// TODO Auto-generated method stub
		QueryWrapper<User> wrapper = new QueryWrapper<>();
		wrapper.eq("type", type); // 查询指定类型的用户（如护工）
		return userDao.selectList(wrapper);
	}

	@Override
	public List<User> searchHealthManagersByName(Byte type, String name) {
		// TODO Auto-generated method stub
		QueryWrapper<User> wrapper = new QueryWrapper<>();
		wrapper.eq("type", type)  // 等于指定 type
				.like("name", name);  // 模糊匹配 name
		return userDao.selectList(wrapper);
	}

	@Override
	public List<User> getAllUsers() {//可用用户
		// TODO Auto-generated method stub
		return userDao.selectList(null);

	}

	@Override
	public List<User> searchUsersByName(String name) {
		// TODO Auto-generated method stub
		QueryWrapper<User> wrapper = new QueryWrapper<>();
		wrapper.like("name", name);
		return userDao.selectList(wrapper);
	}

	@Override
	public boolean addUser(User user) {
		// TODO Auto-generated method stub
		int rows = userDao.insert(user);
		return rows > 0;
	}

	@Override
	public boolean updateUser(User user) {
		// TODO Auto-generated method stub
		int rows = userDao.updateUser(user);
		return rows > 0;
	}

	@Override
	public boolean deleteUser(Integer userId) {
		// TODO Auto-generated method stub
		int rows = userDao.deleteById(userId);
		return rows > 0;
	}


	@Override
	public boolean restoreUser(Integer userId) {
		int rows = userDao.restoreUser(userId);
		return rows > 0;
	}

	@Override
	public List<User> listDeletedUsers() {
		return userDao.listDeletedUsers();
	}

	@Override
	public List<User> listTotalUsers() {
		return userDao.listTotalUsers();
	}

	@Override
	public boolean existsAccount(String account) {
		return userDao.existsAccount(account);
	}

	@Override
	public List<User> selectDeletedUserByName(String name) {
		return userDao.selectDeletedUserByName(name);
	}
	public User login(String account, String password) throws Exception {
        User user = userDao.findUserByAccountAndPassword(account, password);
        if (user == null) {
            if (userDao.accountExists(account)==0) {
                throw new Exception("Account does not exist");
            } else {
            	if (user.getStatus() == 0) {
                    throw new Exception("用户已被停用");
                }
                throw new Exception("Incorrect password");
            }
        }
        return user;
    }
	
    public User getUserById(int userId) {
        return userDao.selectById(userId);
    }
	

}
