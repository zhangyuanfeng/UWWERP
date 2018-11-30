package com.bpt.repositorySHARE;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.CommodityTypicalValue;

@Repository

public interface CommodityMarketValueRepository extends CrudRepository<CommodityMarketValue, Integer>, JpaSpecificationExecutor<CommodityTypicalValue> {

	public CommodityMarketValue findById(Integer id);
	
	public List<CommodityMarketValue> findByCommodityId(Integer commodity);

	public List<CommodityMarketValue> findAll();
	
}
