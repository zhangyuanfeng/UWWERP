package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.User;
import com.bpt.entity.UserMenuAccess;
import com.bpt.repository.UserMenuAccessRepo;

@Service
public class UserMenuAccessService {
	@Autowired
	private UserMenuAccessRepo umaRepo;
	
	public boolean isAllowed(User user, String viewName, Integer level){
		List<UserMenuAccess>result = umaRepo.findByUserAndFunctionAndAccessFlag(user,viewName,level,1);
		if (result == null || result.size() == 0){
			return false;
		}else{
			return true;
		}
			
	}
	
	public boolean isAllowed(User user, String viewName){
		List<UserMenuAccess>result = umaRepo.findByUserAndFunctionAndAccessFlag(user,viewName,1);
		if (result == null || result.size() == 0){
			return false;
		}else{
			return true;
		}
			
	}
}
