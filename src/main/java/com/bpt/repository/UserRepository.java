package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface UserRepository extends CrudRepository<User, Integer> {

	public User findById(Integer id);

	public User findByUseridAndPassword(String email, String password);

	public List<User> findAll();

}
