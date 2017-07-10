package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.ResourcePriceQpAmend;

/**
 * 
 * @author zhangxiuzhi
 *
 */
@Repository

public interface ResourcePriceQpAmendRepository extends JpaRepository<ResourcePriceQpAmend, Integer>{

	@Query(value = "select * from resource_price_qp_amend where contractresource_price_id=?1",nativeQuery=true)
	public List<ResourcePriceQpAmend> findByPriceId(int priceId); 
	
	@Modifying
	@Transactional
	@Query(value = "delete from resource_price_qp_amend where contractresource_price_id in (select id from contractresource_price_amend where contractresource_id = ?1)", nativeQuery = true)
	public void deleteByResourceId(int resourceId);
}
