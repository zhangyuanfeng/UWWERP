package com.bpt.repository;

import java.util.List;

import javax.persistence.QueryHint;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.Item;

@Repository
@CacheConfig(cacheNames = "local")
public interface CommodityRepository extends JpaRepository<Commodity, Integer>, JpaSpecificationExecutor<Commodity> {
	
	@Cacheable
	@QueryHints({ @QueryHint(name = "org.hibernate.cacheable", value ="true") })
	public Commodity findById(Integer id);
	
	@Query("select t from Commodity t where lower(t.name)= lower(:name)")
	public Commodity findByName(@Param("name") String name);
	
	@Query("select distinct t.description from Commodity t")
	public List<String> findAllCommodityGroup();

	public List<Commodity> findByGroup(Item type);
	
	public List<Commodity> findByCountryId(Integer countryId);

	public List<Commodity> findAll();

}
