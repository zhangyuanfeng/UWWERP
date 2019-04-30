package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ResourcePriceQp;

/**
 * @author zyf
 *
 */
@Repository

public interface ResourcePriceQpRepository extends CrudRepository<ResourcePriceQp, Integer> {

	public ResourcePriceQp findById(Integer id);

	public ResourcePriceQp findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public ResourcePriceQp findByContractResourcePriceAndPriceIndexName(ContractResourcePrice contractResourcePrice,
			String priceIndexName);

	public List<ResourcePriceQp> findByContractResourcePrice(ContractResourcePrice contractid);
	
	@Query(value = "select qp from ResourcePriceQp qp where qp.contractResourcePrice.contractResource = ?1")
	
	public List<ResourcePriceQp> findListByContractResource(Contractresource resource);
	
	@Query(value = "select qp from ResourcePriceQp qp where qp.qpstartDay is null OR qp.qpendDay > CURRENT_DATE")
	public List<ResourcePriceQp> findAllQPWithoutTime();

	public List<ResourcePriceQp> findAll();

	@Transactional
	public void deleteByContractResourcePrice(ContractResourcePrice contractid);

	@Modifying
	@Transactional
	@Query(value = "delete from resource_price_qp where contractresource_price_id in (select id from contractresource_price where contractresource_id = ?1)", nativeQuery = true)
	public void deleteByContractResource(Integer contractid);

	@Query(value = "select max(qp.endDay) from ResourcePriceQp qp where qp.contractResourcePrice.contractResource = ?1")
	public Date findByContractResource(Contractresource resource);

	@Query(value = "select * from resource_price_qp where resource_price_qp.contractresource_price_id=?1", nativeQuery = true)
	public List<ResourcePriceQp> findByPriceId(ContractResourcePrice contractid);
}
