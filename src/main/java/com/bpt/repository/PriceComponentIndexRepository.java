package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.PriceComponentIndex;
import com.bpt.entity.PriceIndex;

/**
 * @author zyf
 *
 */
@Repository

public interface PriceComponentIndexRepository extends CrudRepository<PriceComponentIndex, Integer> {

	List<PriceComponentIndex> findByPriceComponent(PriceComponentDetail deteil);

	List<PriceComponentIndex> findByPriceComponentAndPriceIndex(PriceComponentDetail priceComponent,
			PriceIndex priceIndex);
	
	
}
