package com.bpt.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLPool;
import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;

@Repository
public interface BLPoolRepository extends CrudRepository<BLPool, Integer> {

	@SuppressWarnings("unchecked")
	public BLPool save(BLPool bLPool);

	public List<BLPool> findAll();

	@Query("SELECT p.ladingbill FROM BLPool p,  BLResourceMapping m WHERE m.bl= p.ladingbill AND m.contractResource = ?1 AND p.status = ?2")
	public List<Ladingbill> findBLFromBLPoolByResourceAndStatus(Contractresource resource, Item status);

	@Query("SELECT p.ladingbill FROM BLPool p, BLResourceMapping m, Contract c WHERE m.bl= p.ladingbill AND m.contractResource.contract = c AND c.counterpartyId = ?1 AND p.status = ?2")
	public List<Ladingbill> findBLFromBLPoolByCounterpartyAndStatus(Company counterparty, Item status);

	public List<BLPool> findByLadingbill(Ladingbill bl);

	@Transactional
	public void deleteByLadingbill(Ladingbill bl);
	
}
