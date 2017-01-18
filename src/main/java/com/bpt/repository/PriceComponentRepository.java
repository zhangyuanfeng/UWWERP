package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponent;

@Repository
public interface PriceComponentRepository extends CrudRepository<PriceComponent, Integer> {

	public PriceComponent findById(Integer id);
	
	public PriceComponent findByComponentCode(String componentCode);
	
	@Query("select t from PriceComponent t where lower(t.componentCode)= lower(:criteria) or lower(t.componentName)= lower(:criteria)")
    public PriceComponent findByCriteria(@Param("criteria") String criteria);
	
	public List<PriceComponent> findByComponentType(Item type);

	public List<PriceComponent> findAll();
}
