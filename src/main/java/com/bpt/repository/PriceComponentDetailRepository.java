package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface PriceComponentDetailRepository
		extends CrudRepository<PriceComponentDetail, Integer>, JpaSpecificationExecutor<PriceComponentDetail> {

	public PriceComponentDetail findById(Integer id);

	public List<PriceComponentDetail> findByComponentType(Item priceType);

	public List<PriceComponentDetail> findAll();

	@Query("select p from PriceComponentDetail p where lower(p.componentName)= lower(:name)")
	public PriceComponentDetail findBycomponentName(@Param("name") String name);
	
	@Query("select p from PriceComponentDetail p where lower(p.componentName)= lower(:name) and p.componentType=:item)")
	public PriceComponentDetail findByComponentNameAndComponentType(@Param("name") String name,@Param("item") Item item);

	public Integer countByComponentType(Item priceType);

	public List<PriceComponentDetail> findByComponentDetail(String componentDetail);
}
