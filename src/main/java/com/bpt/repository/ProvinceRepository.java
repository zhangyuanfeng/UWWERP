package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Country;
import com.bpt.entity.Province;
@Repository
public interface ProvinceRepository extends CrudRepository<Province, Integer>,JpaSpecificationExecutor<Province>{
	
	public List<Province> findAll();
	
	public List<Province> findByCountry(Country country);
   
	@Query("select t from Province t where lower(t.name)= lower(:name)")
	public Province findByName(@Param("name") String name);
	
	public List<Province>  queryByName(String condition);
	
	@Query("select p from Province p where lower(p.name) like :condition% or lower(p.code) like :condition% or lower(p.country.name) like :condition% or lower(p.desc) like :condition%")
	public List<Province>  queryByCondition(@Param("condition") String condition);
	
	public int countByName(String name);
}
