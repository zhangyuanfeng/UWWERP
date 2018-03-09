package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ItemGroup;

@Repository
public interface ItemGroupLocalRepository extends CrudRepository<ItemGroup, Integer> {

	public List<ItemGroup> findAll();
	
	public List<ItemGroup> queryByGroupName(String GroupName);
	
	@Query("select t from ItemGroup t where lower(t.groupName)= lower(:groupName)")
	public ItemGroup findByGroupName(@Param("groupName") String groupName);
	
	@Query("select t from ItemGroup t where lower(t.groupName) like :condition% or lower(t.groupDesc) like :condition% ")
    public List<ItemGroup>  queryByCondition(@Param("condition")  String condition);

}
