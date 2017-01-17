package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.City;
import com.bpt.entity.Province;

@Repository
public interface CityRepository extends CrudRepository<City, Integer>, JpaSpecificationExecutor<City>{

	public List<City> findAll();

	public List<City> findByProvince(Province province);

	@Query("select t from City t where lower(t.name)= lower(:name)")
    public City findByName(@Param("name") String name);
    
    @Query("select c from City c where lower(c.name) like :condition% or lower(c.code) like :condition% or lower(c.province.name) like :condition% or lower(c.province.country.name) like :condition% or lower(c.desc) like :condition%")
    public List<City> queryByCondition(@Param("condition")  String condition);
    
    public int countByName(String name);
}
