package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.Item;



/**
 * 
 * @author zhangxiuzhi
 *
 */
@Repository
public interface ContractResourcePriceAmendRepository extends JpaRepository<ContractResourcePriceAmend, Integer> {
	
	@Transactional
	@Modifying
	@Query(value="delete from contractresource_price_amend where contractresource_id=?1",nativeQuery=true)
	public void deleteByResourceId(int resourceId);

	@Query(value="select * from contractresource_price_amend where contractresource_id=?1 and price_type=?2",nativeQuery=true)
	public List<ContractResourcePriceAmend> findByResourceIdType(int resourceId,int priceType);

	@Query(value="select * from contractresource_price_amend where contractresource_id=?1",nativeQuery=true)
	public List<ContractResourcePriceAmend> findByResourceId(int resourceId);
	
	public List<ContractResourcePriceAmend> findByContractResourceAmendAndPriceType(ContractresourceAmend resourceAmend, Item priceType);
}
