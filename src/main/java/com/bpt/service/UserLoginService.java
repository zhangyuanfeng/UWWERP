package com.bpt.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.activiti.engine.IdentityService;
import org.activiti.engine.impl.persistence.entity.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.User;
import com.bpt.entity.UserLogin;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.UserLoginRepository;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.repository.UserRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.vaadin.server.VaadinSession;

@Service
@Transactional
public class UserLoginService {

	@Autowired
	private UserLoginRepository userloginRepository;

	public UserLogin save(UserLogin userLogin){
		return userloginRepository.save(userLogin);
	}



}
