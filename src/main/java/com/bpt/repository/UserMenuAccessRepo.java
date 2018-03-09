package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.User;
import com.bpt.entity.UserMenuAccess;
@Repository
public interface UserMenuAccessRepo extends CrudRepository<UserMenuAccess, Integer> {
	@Query("select t from UserMenuAccess t where t.user = :user and t.function.menuViewName = :vn and t.function.level = :level and t.accessFlag = :access")
	public List<UserMenuAccess> findByUserAndFunctionAndAccessFlag(@Param("user")User user, @Param("vn") String vn, @Param("level") Integer level, @Param("access")Integer access);
	
	@Query("select t from UserMenuAccess t where t.user = :user and t.function.menuViewName = :vn and t.accessFlag = :access")
	public List<UserMenuAccess> findByUserAndFunctionAndAccessFlag(@Param("user")User user, @Param("vn") String vn, @Param("access")Integer access);
}
