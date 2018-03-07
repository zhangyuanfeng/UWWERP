package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ControlGroup;
import com.bpt.entity.User;
import com.bpt.entity.UserControlGroupMap;
import com.bpt.repository.UserControlGroupMapRepository;

@Service
public class UserControlGroupMapService {

	@Autowired
	private UserControlGroupMapRepository ucgmRepo;

	public boolean isEnabled(User user, ControlGroup cg){
		List<UserControlGroupMap> ret = ucgmRepo.findByUserAndControlGroup(user,cg);
		
		if(ret!=null && ret.size()>0){
			return true;
		}
		else{
			return false;
		}
	}
}
