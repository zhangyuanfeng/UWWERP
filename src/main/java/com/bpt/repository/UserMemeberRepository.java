package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;

@Repository
public interface UserMemeberRepository extends CrudRepository<UserMemeber, Integer>, JpaSpecificationExecutor<UserMemeber> {

	public UserMemeber findById(Integer id);
	
	public List<UserMemeber> findAll();
	
	public List<UserMemeber> findByUser(User user);
	
	public void deleteByUser(User user);
}
