package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Ship;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface ShipRepository extends CrudRepository<Ship, Integer> {

	public Ship findById(Integer id);

	@Query("select t from Ship t where lower(t.name)= lower(:name)")
	public Ship findByName(@Param("name") String name);

	public List<Ship> findAll();

	@Query("from Ship s, Item t, Company c where s.shipTypeId=t.id and s.ownerId=c.id and (lower(s.name) like :condition% or lower(t.name) like :condition% or lower(c.companyName) like :condition%)")
	public List<Object[]> queryByCondition(@Param("condition") String condition);

	@Query("from Ship s, Item t, Company c where s.shipTypeId=t.id and s.ownerId=c.id)")
	public List<Object[]> findList();
}
