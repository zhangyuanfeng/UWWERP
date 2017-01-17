package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.Item;

@Repository

public interface CommodityRepository extends CrudRepository<Commodity, Integer> {

	public Commodity findById(Integer id);

	public List<Commodity> findByGroupId(Item type);
	
	public List<Commodity> findByCountryId(Integer countryId);

	public List<Commodity> findAll();

}
