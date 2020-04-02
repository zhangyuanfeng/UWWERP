package com.bpt.repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;

/**
 * @author zyf
 *
 */
@Repository
public interface BLResourceMappingRepository extends CrudRepository<BLResourceMapping, Integer> {

	public BLResourceMapping findById(Integer id);
	
	public BLResourceMapping findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	@Query("select i.bl from BLResourceMapping i where i.contractResource = ?1")
	public List<Ladingbill> findBLByResource(Contractresource contractresource);

	@Query("select SUM(l.bl.weight) from BLResourceMapping l where l.contractResource = ?1")
	public BigDecimal getLoadTotalQty(Contractresource contractresource);

	@Query("select m.bl from BLResourceMapping m where m.contractResource =	 ?1")
	public List<Ladingbill> findBLByContractResource(Contractresource contractresource);

	public List<BLResourceMapping> findByContractResource(Contractresource contractresource);
	
	@Query("from BLResourceMapping i where i.contractResource.contract = ?1")
	public List<BLResourceMapping> findByContract(Contract contract);

	@Query("select i.bl from BLResourceMapping i where i.contractResource.contract = ?1")
	public List<Ladingbill> findBLByContract(Contract contract);
	
	
	@Query("select i.bl from BLResourceMapping i where i.contractResource.contract = ?1 and i.bl.issueDate != ?2")
	public List<Ladingbill> findDiffBLDateByContract(Contract contract, Date date);

	public BLResourceMapping findByBl(Ladingbill bl);

	@Query("select count(i.bl.id) from BLResourceMapping i where i.contractResource.contract = ?1")
	public Integer countBLByContract(Contract contract);

	@Query("select i.bl from BLResourceMapping i where i.contractResource = ?1 and lower(i.bl.blRef) = lower(?2)")
	public List<Ladingbill> findBLByContractResourceAndBLRef(Contractresource contractresource, String BLRef);
	
	@Transactional
	public void deleteByContractResource(Contractresource contractresource);
}
