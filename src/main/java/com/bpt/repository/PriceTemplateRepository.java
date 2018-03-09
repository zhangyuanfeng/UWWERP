package com.bpt.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Item;
import com.bpt.entity.PriceTemplate;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface PriceTemplateRepository
		extends CrudRepository<PriceTemplate, Integer>, JpaSpecificationExecutor<PriceTemplate> {

	public PriceTemplate findById(Integer id);

	public List<PriceTemplate> findAll();

	@Query("select p from PriceTemplate p  where p.templateName like :condition%")
	public Page<PriceTemplate> findByTemplateName(@Param("condition") String condition, Pageable pageable);

	@Query("select p from PriceTemplate p  where p.templateName =:condition")
	public List<PriceTemplate> findByTemplateName(@Param("condition") String condition);

	@Query("select p from PriceTemplate p  where p.templateName like :name% and p.priceType = :priceType")
	public List<PriceTemplate> findByTemplateNameAndPriceType(@Param("name") String name,
			@Param("priceType") Item priceType);

	@Query("select p from PriceTemplate p  where p.templateName =:name and p.priceType = :priceType and p.componentName =:componentName")
	public List<PriceTemplate> findByTemplateNameAndPriceTypeAndComponentName(@Param("name") String name,
			@Param("priceType") Item priceType, @Param("componentName") String componentName);
	
	@Query("select p from PriceTemplate p where p.priceType =:priceType group by p.templateName")
	public List<PriceTemplate> findByPriceType(@Param("priceType") Item priceType);
	
	
}
