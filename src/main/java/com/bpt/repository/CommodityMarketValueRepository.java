package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;

@Repository

public interface CommodityMarketValueRepository extends CrudRepository<CommodityMarketValue, Integer>, JpaSpecificationExecutor<CommodityTypicalValue> {

	public CommodityMarketValue findById(Integer id);
	
	public CommodityMarketValue findByCommodity(Commodity commodity);

	public List<CommodityMarketValue> findAll();
	
}
