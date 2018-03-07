package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.UserLogin;
import com.bpt.repository.UserLoginRepository;

@Service
@Transactional
public class UserLoginService {

	@Autowired
	private UserLoginRepository userloginRepository;

	public UserLogin save(UserLogin userLogin){
		return userloginRepository.save(userLogin);
	}



}
