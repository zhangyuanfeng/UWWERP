package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.User;
import com.bpt.entity.UserLogin;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface UserLoginRepository extends CrudRepository<UserLogin, Integer>, JpaSpecificationExecutor<User> {

	public UserLogin findById(UserLogin id);
	
	public List<UserLogin> findAll();
	
}
