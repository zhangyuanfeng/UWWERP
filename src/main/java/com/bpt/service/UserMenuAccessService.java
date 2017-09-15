package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.FunctionMenuDef;
import com.bpt.entity.User;
import com.bpt.entity.UserMenuAccess;
import com.bpt.repository.UserMenuAccessRepository;

@Service
public class UserMenuAccessService {
	@Autowired
	private UserMenuAccessRepository userMenuAccessRepository;

	public List<UserMenuAccess> findAll() {
		return userMenuAccessRepository.findAll();
	}
	
	public List<UserMenuAccess> findByUser(User user) {
		return userMenuAccessRepository.findByUser(user);
	}
	
	public UserMenuAccess save(UserMenuAccess userMenuAccess) {
		return userMenuAccessRepository.save(userMenuAccess);
	}
}
