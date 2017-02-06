package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.PriceComponentDetail;
@Repository
public interface PriceComponentDetialRepository extends CrudRepository<PriceComponentDetail, Integer>,JpaSpecificationExecutor<PriceComponentDetail>{
	
	public PriceComponentDetail findById(Integer id);
	
	public List<PriceComponentDetail>  findAll();
	
	@Query("select p from PriceComponentDetail p where lower(p.componentName)= lower(:name)")
	public PriceComponentDetail findBycomponentName(@Param("name") String name );

}
