package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;

@Repository

public interface CommodityTypicalValueRepository extends CrudRepository<CommodityTypicalValue, Integer> {

	public CommodityTypicalValue findById(Integer id);

	public List<CommodityTypicalValue> findByCommodity(Commodity type);

	public List<CommodityTypicalValue> findAll();

}
