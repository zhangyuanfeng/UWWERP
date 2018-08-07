package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.FunctionMenuDef;
import com.bpt.entity.User;
import com.bpt.entity.UserMenuAccess;
import com.bpt.repository.FunctionMenuDefRepo;
import com.bpt.repository.UserMenuAccessRepo;
import com.bpt.repository.UserMenuAccessRepository;

@Service
public class UserMenuAccessService {
	@Autowired
	private UserMenuAccessRepository userMenuAccessRepository;
	@Autowired
	private UserMenuAccessRepo umaRepo;
	@Autowired
	private FunctionMenuDefRepo fmRepo;

	public List<UserMenuAccess> findAll() {
		return userMenuAccessRepository.findAll();
	}

	public List<UserMenuAccess> findByUser(User user) {
		return userMenuAccessRepository.findByUser(user);
	}

	public UserMenuAccess save(UserMenuAccess userMenuAccess) {
		return userMenuAccessRepository.save(userMenuAccess);
	}

	public boolean isAllowed(User user, String viewName, Integer level) {
		List<FunctionMenuDef> menuList = fmRepo.findByMenuViewName(viewName);
		if(menuList==null || menuList.size() == 0){
			return true;
		}
		
		List<UserMenuAccess> result = umaRepo.findByUserAndFunctionAndAccessFlag(user, viewName, level, 1);
		if (result == null || result.size() == 0) {
			return false;
		} else {
			return true;
		}

	}

	public boolean isAllowed(User user, String viewName) {
		List<UserMenuAccess> result = umaRepo.findByUserAndFunctionAndAccessFlag(user, viewName, 1);
		if (result == null || result.size() == 0) {
			return false;
		} else {
			return true;
		}

	}

	public void grantBasicAccess(User user) {

		List<FunctionMenuDef> basicList = fmRepo.findByBasic(1);
		for (FunctionMenuDef function : basicList) {
			UserMenuAccess access = new UserMenuAccess();
			access.setUser(user);
			access.setFunction(function);
			access.setAccessFlag(1);
			umaRepo.save(access);
		}
	}
}
