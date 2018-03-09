package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Place;
import com.bpt.entity.Port;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface PortRepository extends CrudRepository<Port, Integer> {

	public Port findById(Integer id);
	
	@Query("select t from Port t where lower(t.name)= lower(:name)")
	public Port findByName(@Param("name") String name);

	public List<Port> findAll();
	
	public List<Port> findByPlace(Place place);
	
	@Query("select t from Port t where lower(t.name) like :condition% or lower(t.desc) like :condition%")
	public List<Port> queryByCondition(@Param("condition") String condition);

	public int countByPlace(Place place);
}
