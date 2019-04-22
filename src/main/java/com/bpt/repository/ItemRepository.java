package com.bpt.repository;

import java.util.List;

import javax.persistence.QueryHint;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;

@Repository
@CacheConfig(cacheNames = "local")
public interface ItemRepository extends JpaRepository<Item, Integer> , JpaSpecificationExecutor<Item> {

	public List<Item> findAll();
	
	public List<Item> findByItemGroupOrderBySortDesc(ItemGroup gourpid);
	
	@Cacheable
	@QueryHints({ @QueryHint(name = "org.hibernate.cacheable", value ="true") })
	public Item findById(Integer id);

	@Query("select t from Item t where lower(t.name) like :name")
	public List<Item> findByName(@Param("name") String name);
	
	public List<Item> queryByName(String condition);
	
	@Query("select t from Item t where lower(t.name) like :condition% or lower(t.description) like :condition% or lower(t.itemGroup.groupName) like :condition%")
	public List<Item> queryByCondition(@Param("condition")  String condition);
	
	@Query("select t from Item t where t.itemGroup.id= :itemGroupId and (lower(t.name) like :condition% or lower(t.description) like :condition%)")
	public List<Item> queryByGroupAndCondition(@Param("itemGroupId") Integer itemGroupId, @Param("condition") String condition);


	 @Query("select t from Item t where t.itemGroup.id= :itemGroupId")
	 public List<Item> findByGroup(@Param("itemGroupId")  Integer itemGroupId); 
	 
	 public Item findByItemGroupAndName(ItemGroup gourpid, String name) ;
	 
	 public Item findByItemGroupAndDescription(ItemGroup gourpid, String name) ;
	
	 @Query("select t from Item t where t.itemGroup = ?1 and t.name in ?2")
	 public List<Item> findByItemGroupAndNames(ItemGroup gourpid, String ... name) ;

	 @Query("select t from Item t where lower(t.name) =:commodityName")
	 public Item findByCommodityName(@Param("commodityName") String name);
	
	 @Query("select t from Item t where lower(t.name) like :name and t.itemGroup.id= :groupId")
	 public Item findByItemName(@Param("name") String name,@Param("groupId") Integer groupId);	
}
