package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;

/**
 * @author zyf
 *
 */
@Repository

public interface BillLadingRepository extends CrudRepository<Ladingbill, Integer> {

	public Ladingbill findById(Integer id);

	public Ladingbill findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	@Query("select i.bl from BLResourceMapping i where i.contractResource = ?1")
	public List<Ladingbill> findByResource(Contractresource contractresource);
	
	@Query("select i.bl from BLResourceMapping i where i.contractResource.contract = ?1")
	public List<Ladingbill> findByContract(Contract contract);

	@Query("select SUM(l.bl.weight) from BLResourceMapping l where l.contractResource = ?1")
	public BigDecimal getLoadTotalQty(Contractresource contractresource);

	@Query("select i.bl from BLResourceMapping i where i.contractResource = ?1 and i.bl.blRef = ?2 ")
	public Ladingbill findByResourceAndBlRef(Contractresource contractresource, String blRef);

	@Query("select i.bl from BLResourceMapping i where i.contractResource.counterpartyResourceId = ?1 and i.bl.blRef = ?2 ")
	public Ladingbill findByResourceCounterpartyResourceAndBlRef(Integer contractresourceId, String blRef);
}
