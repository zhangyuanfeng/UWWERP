package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.bpt.entity.User;
import com.bpt.entity.UserMenuAccess;

public interface UserMenuAccessRepository extends CrudRepository<UserMenuAccess, Integer> {
	public List<UserMenuAccess> findAll();
	
	public List<UserMenuAccess> findByUser(User user);
}
