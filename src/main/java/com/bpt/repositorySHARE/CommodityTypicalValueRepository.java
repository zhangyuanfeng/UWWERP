package com.bpt.repositorySHARE;

import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceIndex;

@Repository

public interface CommodityTypicalValueRepository extends CrudRepository<CommodityTypicalValue, Integer>, JpaSpecificationExecutor<CommodityTypicalValue> {

	public CommodityTypicalValue findById(Integer id);
	
	public CommodityTypicalValue findByCommodityIdAndPriceComponent(Integer commodity, PriceIndex priceComponentId);
	
	@Query("select t from CommodityTypicalValue t where t.commodityId= :commodityId and t.priceComponent.id = :priceComponentId")
	public CommodityTypicalValue findByTypicalValue(@Param("commodityId") Integer commodityId, @Param("priceComponentId") Integer priceComponentId);

	@Query("select t from CommodityTypicalValue t where t.commodityId= :commodity order by t.priceComponent.componentType.id,t.sort")
	public List<CommodityTypicalValue> findByCommodityId(@Param("commodity") Integer commodity);
	
	public List<CommodityTypicalValue> findByPriceComponent(PriceIndex priceComponent);

	public List<CommodityTypicalValue> findAll();
	
}
