package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.entity.User;

@Repository
public interface PlaceRepository extends CrudRepository<Place, Integer> {

	public List<Place> findAll();
	
	public Place findById(Integer id);
	
	@Query("select t from Item t where lower(t.name)= lower(:name)")
	public Place findByName(@Param("name") String name);

	@Query("select t from Place t where lower(t.city) like :condition% or lower(t.province) like :condition% or lower(t.country) like :condition% or lower(t.desc) like :condition%")
	public List<Place> queryByCondition(@Param("condition") String condition);

	@Query("select t from Place t where lower(t.city)= lower(:city) and lower(t.province)= lower(:province) and lower(t.country)= lower(:country)")
	public List<Place> queryByCriteria(@Param("city") String city, @Param("province") String province, @Param("country")  String country);
}
