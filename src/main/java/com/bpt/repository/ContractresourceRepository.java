package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;

/**
 * @author 周昌旭
 *
 */
@Repository
public interface ContractresourceRepository
		extends CrudRepository<Contractresource, Integer>, JpaSpecificationExecutor<Contractresource> {

	public Contractresource findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public Contractresource findById(Integer id);

	public Contractresource findByResourceRef(String resourceRef);

	public List<Contractresource> findByContract(Contract contract);
	
	public List<Contractresource> findByContractId(Integer contractid);
	
	public List<Contractresource> findByResourceRefContaining(String resourceRef);

	@Query("select c from Contractresource c where  c.contract = ?1 AND c.id not in (select i.resource.id from Insurance i) ")
	public List<Contractresource> findByContractWithoutInsurance(Contract contract);

	public List<Contractresource> findByContractCounterpartyId(Company counterpartyId);

	public List<Contractresource> findByCommodityId(Integer commodityId);

	public List<Contractresource> findByCounterpartyResourceId(Integer contractresourceId);

	@Query("select c from Contractresource c where c.counterpartyResourceId = ?1 AND c.contract.statusId in ?2 ")
	public List<Contractresource> findByCounterpartyActiveResourceId(Integer contractresourceId,
			List<ContractStatus> statusList);

	@Query("select c from Contractresource c where c.contract.roleId = ?1 AND c.commodityId = ?2 AND c.balQty >0")
	public List<Contractresource> findCounterPartyResource(Item Role, Integer commodityId);

	@Query("select c from Contractresource c where c.contract.roleId = ?1 AND c.commodityId = ?2 AND c.contract.statusId in ?3 ")
	public List<Contractresource> findActiveCounterPartyResource(Item Role, Integer commodityId,
			List<ContractStatus> statusList);

	@Query("select c from Contractresource c where  c.contract.statusId in ?1 ")
	public List<Contractresource> findActiveResource(List<ContractStatus> statusList);
	
	@Query("select c from Contractresource c where  c.contract.statusId in ?1 AND c.contract.roleId = ?2")
	public List<Contractresource> findByContractStatusAndRole(List<ContractStatus> statusList, Item role);

	@Query("select SUM(quantity) from Contractresource c where c.counterpartyResourceId = ?1")
	public BigDecimal findCounterPartyAmnout(Integer contractresourceId);

	public List<Contractresource> findAll();

	@Query("select max(c.resourceRef) from Contractresource c where c.commodityId = ?2 and c.contract = ?1 ")
	public String findforResourceRef(Contract contract, Integer commodityId);

	@Query("select max(c.resourceRef) from Contractresource c where c.resourceRef like ?2 and c.contract = ?1 ")
	public String findforResourceRefLike(Contract contract, String resourceRef);
	
	@Query("select max(c.resourceRef) from Contractresource c where c.contract = ?1 ")
	public String findforResourceRef(Contract contract);

	@Query("select c from Contractresource c where c.contract.id = :contractId AND lower(c.resourceRef) like %:resourceRef%")
	public List<Contractresource> findByContractAndResourceRef(@Param("contractId") Integer contractId,
			@Param("resourceRef") String resourceRef);

	@Query("select r from Contractresource r where r.id in ?1 ")
	public List<Contractresource> findByIds(List<Integer> ids);
}
