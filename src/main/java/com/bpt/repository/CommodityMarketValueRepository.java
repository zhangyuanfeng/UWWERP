package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.CommodityTypicalValue;

@Repository

public interface CommodityMarketValueRepository extends JpaRepository<CommodityMarketValue, Integer>, JpaSpecificationExecutor<CommodityTypicalValue> {

	public CommodityMarketValue findById(Integer id);
	
	public List<CommodityMarketValue> findByCommodityId(Integer commodity);

	public List<CommodityMarketValue> findAll();
	
	public List<CommodityMarketValue> findByMainQP(String mainQP);
}
