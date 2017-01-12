package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;

@Repository
public interface ItemRepository extends CrudRepository<Item, Integer> {

	public List<Item> findAll();
	
	public List<Item> findByItemGroup(ItemGroup gourpid);
	
	public Item findById(Integer id);

	public Item findByName(String name);
	
	public List<Item> queryByName(String condition);
	
	@Query("select t from Item t where t.name like :condition% or t.description like :condition% or t.itemGroup.groupName like :condition%")
	public List<Item> queryByCondition(@Param("condition")  String condition);
}
