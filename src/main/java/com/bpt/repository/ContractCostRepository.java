package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;

@Repository

public interface ContractCostRepository extends CrudRepository<ContractCost, Integer> {

	public ContractCost findById(Integer id);
	
	public ContractCost findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);
	
	@Query("select t from ContractCost t "
			+ "where t.contractresource = ?1 and t.costType = ?2 "
			+ "and lower(t.quantityPeriodName) like %?3% and lower(t.parameterPeriodName) like %?4% "
			+ "and t.status != ?5")
	public List<ContractCost> findByContractresourceAndCostTypeAndQuantityPeriodAndParameterPeriod(
			Contractresource contractResource, Item costType, String quantityPeriodName, String parameterPeriodName, Item status);
	
	public String findContractContractIdById(Integer id);

	public List<ContractCost> findByContractresource(Contractresource contractresource);
	
	public List<ContractCost> findByContractresourceAndCostType(Contractresource contractresource, Item costType);

	public List<ContractCost> findByContractresourceAndCostTypeAndStatus(Contractresource contractresource, Item costType, Item status);
	
	public List<ContractCost> findByContractresourceAndCostTypeAndStatusAndCostStage(Contractresource contractresource, Item costType, Item status, Item costStage);

	public List<ContractCost> findByContract(Contract contract);
	

	public List<ContractCost> findByContractAndStatusNot(Contract contract, Item status);

	public List<ContractCost> findByContractContractId(String contractId);

	public List<ContractCost> findByCompanyCompanyCodeAndContractContractId(String company, String contractId);

	public List<ContractCost> findByCompanyCompanyCode(String company);

	public List<ContractCost> findByCompanyId(Integer companyId);

	@Query("select t from ContractCost t where t.company.id= :companyId and lower(t.contract.contractId) like %:contractId%")
	public List<ContractCost> findByCompanyAndContract(@Param("companyId") int companyId,
			@Param("contractId") String contractId);

	@Query("select t from ContractCost t where t.contract= :contract and t.costType.itemGroup=:costTypeGroup order by t.status.id asc")
	public List<ContractCost> findByContractAndCostTypeItemGroup(@Param("contract") Contract contract,
			@Param("costTypeGroup") ItemGroup costTypeGroup);

	@Query("select t from ContractCost t where lower(t.contract.contractId) like %:contractId%")
	public List<ContractCost> findByContractId(@Param("contractId") String contractId);

	public List<ContractCost> findByCostTypeItemGroup(ItemGroup costTypeGroup);

	public List<ContractCost> findByStatus(Item status);

	public List<ContractCost> findAll();

	@Query("select t from ContractCost t where t.company.id= :companyId and lower(t.contract.contractId) like %:contractId% and t.status.id= :statusId")
	public List<ContractCost> findByCompanyAndContractAndStatus(@Param("companyId") int companyId,
			@Param("contractId") String contractId, @Param("statusId") int statusId);
	
	@Query("select t from ContractCost t where t.company.id= :companyId and lower(t.contract.contractId) like %:contractId% and t.status.id in :statusIds")
	public List<ContractCost> findByCompanyAndContractAndStatuses(@Param("companyId") int companyId,
			@Param("contractId") String contractId, @Param("statusIds") Set<Integer> statusId);

	@Query("select t from ContractCost t where lower(t.contract.contractId) like %:contractId% and t.status.id= :statusId")
	public List<ContractCost> findByContractIdAndStatus(@Param("contractId") String contractId,
			@Param("statusId") int statusId);
	
	@Query("select t from ContractCost t where lower(t.contract.contractId) like %:contractId% and t.status.id in :statusIds")
	public List<ContractCost> findByContractIdAndStatuses(@Param("contractId") String contractId,
			@Param("statusIds") Set<Integer> statusId);
	
	@Query("select t from ContractCost t where t.company.id= :companyId and t.status.id in :statusIds")
	public List<ContractCost> findByCompanyIdAndStatuses(@Param("companyId") Integer companyId,  @Param("statusIds") Set<Integer> statusId);

	public List<ContractCost> findByCompanyIdAndStatus(Integer companyId, Item Status);

	public List<ContractCost> findByBl(Ladingbill ladingBill);

	public List<ContractCost> findByContractresourceAndBl(Contractresource contractresource, Ladingbill ladingBill);

	@Query("select t.contractCost from ContractInvoiceDetail t where t.contractInvoice = ?1")
	public List<ContractCost> findByInvoice(ContractInvoice invoice);
	
	public List<ContractCost> findByContractresourceAndBlAndCostType(Contractresource contractresource, Ladingbill ladingBill,Item costType);
	
	@Query("select t.contractCost from ContractInvoiceDetail t, ContractPaymentDetail p where t.contractInvoice = p.contractInvoice and p.paymentId = ?1")
	public List<ContractCost> findByPayment(Integer paymentId);
	
	@Query(value =  "select sum(amount) from (select contractresource_id,cost_type,amount from contract_cost "+
			"LEFT JOIN item on item.id = cost_type "+
			"LEFT JOIN item_group on item.group_id = item_group.id "+
			"where item_group.id = 20 and cost_status in (129,347) "+
			"group by contractresource_id,cost_type order by contract_cost.create_time desc) cost "+
			"where contractresource_id = ?1", nativeQuery = true)
	public BigDecimal findTotalOtherCostByResource(Integer resourceId);
	
	@Transactional
	public void deleteByContractresource(Contractresource contractresource);
}
