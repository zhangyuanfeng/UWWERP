package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ControlGroup;
import com.bpt.entity.User;
import com.bpt.entity.UserControlGroupMap;
@Repository
public interface UserControlGroupMapRepository extends CrudRepository<UserControlGroupMap, Integer> {
	@Query("select t from UserControlGroupMap t where t.user = :u and t.controlGroup = :v")
	public List<UserControlGroupMap> findByUserAndControlGroup(@Param("u")User user, @Param("v")ControlGroup cg);
}
