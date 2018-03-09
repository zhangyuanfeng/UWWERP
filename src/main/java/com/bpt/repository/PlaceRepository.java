package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;

@Repository
public interface PlaceRepository extends CrudRepository<Place, Integer>, JpaSpecificationExecutor<Place>{

	public List<Place> findAll();
	
	public Place findById(Integer id);
	
	@Query("select t from Place t where lower(t.name)= lower(:name)")
	public Place findByName(@Param("name") String name);

	@Query("select t from Place t where lower(t.city.name) like :condition% or lower(t.province.name) like :condition% or lower(t.country.name) like :condition% or lower(t.name) like :condition% or lower(t.desc) like :condition%")
	public List<Place> queryByCondition(@Param("condition") String condition);
	
	public int countByCountry(Country country);
	public int countByProvince(Province province);
	public int countByCity(City city);
	
	public int countByName(String name);
}
