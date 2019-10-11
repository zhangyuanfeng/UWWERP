package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface LCResourceRepository extends CrudRepository<LcResourceMapping, Integer> {

	public LcResourceMapping findById(Integer id);

	public List<LcResourceMapping> findByLetterofcredit(Letterofcredit lc);

	public List<LcResourceMapping> findByResource(Contractresource resource);

	@Query("select distinct c.letterofcredit from LcResourceMapping c where c.resource = ?1 ")
	public List<Letterofcredit> findLCByResource(Contractresource resource);

	@Transactional
	public void deleteByLetterofcredit(Letterofcredit lc);
	
	@Transactional
	public void deleteByResource(Contractresource resource);

	@Query("select distinct c.letterofcredit from LcResourceMapping c where c.resource.contract = ?1 ")
	public List<Letterofcredit> findLCByContract(Contract contract);

	@Query("select distinct c.letterofcredit from LcResourceMapping c where c.resource.contract = ?1 AND c.letterofcredit.status in ?2  ORDER BY c.letterofcredit.requestDate ")
	public List<Letterofcredit> findIssuedLCByContractOrderByRequestDate(Contract contract, List<Item> status);
	
	@Query("select distinct c.letterofcredit from LcResourceMapping c where c.resource.contract = ?1 AND c.letterofcredit.status in ?2  ORDER BY c.letterofcredit.lcDate ")
	public List<Letterofcredit> findIssuedLCByContractOrderByLcDate(Contract contract, List<Item> status);
	
	@Query("select distinct c.letterofcredit from LcResourceMapping c where c.resource = ?1 AND c.letterofcredit.status in ?2  ORDER BY c.letterofcredit.lcDate ")
	public List<Letterofcredit> findIssuedLCByContractResource(Contractresource resource, List<Item> status);

	@Query("select SUM(amount*qunatity) from LcResourceMapping o where o.letterofcredit = ?1")
	public BigDecimal findTotalAmountByLC(Letterofcredit lc);

	@Query("select SUM(amount*qunatity) from LcResourceMapping o where o.letterofcredit = ?1 AND o.resource.contract = ?2")
	public BigDecimal findTotalAmountByLCAndContract(Letterofcredit lc, Contract contract);

	@Query("select SUM(qunatity) from LcResourceMapping o where o.letterofcredit.status not in ?1 AND o.resource = ?2")
	public BigDecimal findTotalAmountByLCAndResource(List<Item> lcstatus, Contractresource resource);

	@Query("select SUM(qunatity) from LcResourceMapping o where o.letterofcredit.status not in ?1 AND o.resource = ?2 AND o.letterofcredit != ?3")
	public BigDecimal findTotalAmountByLCAndResourceAndLC(List<Item> lcstatus, Contractresource resource,
			Letterofcredit lc);

	@Query("select o from LcResourceMapping o where o.letterofcredit.lcReference like ?1 and o.resource.counterpartyResourceId is not null")
	public List<LcResourceMapping> findByExportLc(String lcRef);

	@Query("select o from LcResourceMapping o where o.letterofcredit.lcReference like ?1 and o.resource.counterpartyResourceId is null")
	public List<LcResourceMapping> findByImportLc(String lcRef);
	
	@Query("select o from LcResourceMapping o where o.letterofcredit.lcReference like ?1 and o.resource.counterpartyResourceId is null and o.letterofcredit.status not in ?2")
	public List<LcResourceMapping> findByImportLc(String lcRef,List<Item> lcstatus);

	@Query("select o from LcResourceMapping o where o.resource.counterpartyResourceId in (select id from Contractresource c where c.resourceRef like ?1) ")
	public List<LcResourceMapping> findByResourceRef(String resourceRef);

	@Query("select count(c.letterofcredit) from LcResourceMapping c where c.resource.contract = ?1 AND c.letterofcredit.status = ?2  ")
	public Integer countLCByContractAndLCStatus(Contract contract, Item status);

}
