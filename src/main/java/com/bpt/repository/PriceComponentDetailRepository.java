package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface PriceComponentDetailRepository extends CrudRepository<PriceComponentDetail, Integer> {

	public PriceComponentDetail findById(Integer id);
	
	public PriceComponentDetail findByComponentName(String componentName);
	
	public List<PriceComponentDetail> findByPriceType(Item priceType);
		
	public List<PriceComponentDetail> findAll();

}
