package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;

/**
 * @author zyf
 *
 */
@Repository

public interface BLResourceMappingRepository extends CrudRepository<BLResourceMapping, Integer> {

	public BLResourceMapping findById(Integer id);
	
	@Query("select i.bl from BLResourceMapping i where i.contractResource = ?1")
	public List<Ladingbill> findBLByResource(Contractresource contractresource);

	@Query("select SUM(l.bl.weight) from BLResourceMapping l where l.contractResource = ?1")
	public Double getLoadTotalQty(Contractresource contractresource);
	
}
