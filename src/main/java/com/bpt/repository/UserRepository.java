package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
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

public interface UserRepository extends CrudRepository<User, Integer>, JpaSpecificationExecutor<User> {

	public User findById(Integer id);
	
	@Query("select t from User t where lower(t.userid)= lower(:userid)")
    public User findByUserid(@Param("userid") String userid);

	public User findByUseridAndPassword(String email, String password);

	public List<User> findAll();
	
	public List<User> findByBackup(Integer backup);

	@Query("select count(t.id) from User t where lower(t.userid)= lower(:userid)")
	public int countByUserid(@Param("userid") String userid);
	
	//查找处于活动中的用户
	public List<User> findByIsActived(Boolean isActive);
	
}
