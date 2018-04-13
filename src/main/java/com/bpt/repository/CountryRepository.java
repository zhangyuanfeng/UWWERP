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

import com.bpt.entity.Country;

@Repository
public interface CountryRepository extends JpaRepository<Country, Integer>, JpaSpecificationExecutor<Country> {

	List<Country> findAll();
	
	Country findById(Integer id);

	List<Country> queryByName(String name);

	@Query("select t from Country t where lower(t.name)= lower(:name)")
	public Country findByName(@Param("name") String name);

	@Query("select c from Country c where lower(c.name) like :condition% or lower(c.code) like :condition% or lower(c.desc) like :condition% ")
	public List<Country> queryByCondition(@Param("condition") String condition);

	public int countByName(String name);
}
