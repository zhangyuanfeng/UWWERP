package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.City;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Province;

/**
 * @author zyf
 *
 */
@Repository

public interface BillLadingRepository extends CrudRepository<Ladingbill, Integer> {

	public Ladingbill findById(Integer id);
	
	@Query("select i.bl from BLResourceMapping i where i.contractResource = ?1")
	public List<Ladingbill> findByResource(Contractresource contractresource);

	@Query("select SUM(l.weight) from Ladingbill l where l.resource = ?1")
	public Double getLoadTotalQty(Contractresource contractresource);
	
	@Query("select i.bl from BLResourceMapping i where i.contractResource = ?1 and i.bl.blRef = ?2 ")
	public Ladingbill findByResourceAndBlRef(Contractresource contractresource,String blRef);
	
	@Query("select i.bl from BLResourceMapping i where i.contractResource.counterpartyResource = ?1 and i.bl.blRef = ?2 ")
	public Ladingbill findByResourceCounterpartyResourceAndBlRef(Contractresource contractresource,String blRef);
}
