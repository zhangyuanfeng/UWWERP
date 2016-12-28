package com.bpt.repository;

import java.util.List;


import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceComponent;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface ResourceComponentRepository extends CrudRepository<ResourceComponent, Integer> {

	public ResourceComponent findById(Integer id);
	
	public List<ResourceComponent> findByContractresourceAndEvent(Contractresource contractresource,ContractShipmentEvent event);
	
	public ResourceComponent findByContractresourceAndEventAndPriceComponent(Contractresource contractresource,ContractShipmentEvent event, PriceComponent priceComponent);

	public List<ResourceComponent> findAll();
	
	@Transactional 
	public void deleteByContractresource(Contractresource contractid);

	@Query("select distinct r.priceComponent FROM ResourceComponent r WHERE r.contractresource=?1 AND NOT EXISTS (select c FROM CommodityTypicalValue c WHERE c.priceComponent = r.priceComponent AND c.commodity=?2)")
	public List<PriceComponent> QueryDistinctCompontByContractresource(Contractresource contractresource,Commodity commodity);
}
