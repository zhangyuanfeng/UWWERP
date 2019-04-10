package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;

/**
 * @author zyf
 *
 */
@Repository
public interface ContractInvoiceRepository extends CrudRepository<ContractInvoice, Integer> {
	
	@Query("SELECT c FROM ContractInvoice c WHERE c.id in (:ids)")
	public List<ContractInvoice> findAll(@Param("ids") List<Integer> id);
	
	public ContractInvoice findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public ContractInvoice findById(Integer id);
	
	public List<ContractInvoice> findByInvoiceRef(String id);
	
	public String findInvoiceRefById(Integer id);

	public List<ContractInvoice> findByInvoiceStatusId(Item status);
	
	public List<ContractInvoice> findByContract(Contract contract);

	@Query(value = "select i.* from contract_invoice i left join company co on co.id = i.counterparty_id "
			+ "left join contract_invoice_detail d on i.id = d.invoice_id "
			+ "left join  contract_cost cc on cc.id=d.cost_id left join contract c on c.id = cc.contract_id "
			+ "where c.contract_id like :contractId% and co.company_code = :companyCode group by i.id ", nativeQuery = true)
	public List<ContractInvoice> findByInvoiceByCompanyAndContract(@Param("companyCode") String companyCode,
			@Param("contractId") String contractId);
	
	@Query(value = "select distinct d.contractInvoice from ContractInvoiceDetail d, Contract c where d.contractCost.contract=c and lower(c.contractId) like %:contractId%")
	public List<ContractInvoice> findByInvoiceByContract(@Param("contractId") String contractId);
	
	@Query(value = "select distinct d.contractInvoice from ContractInvoiceDetail d, Contractresource c where d.contractCost.contractresource =c and lower(c.resourceRef) like %:resourceRef%")
	public List<ContractInvoice> findByInvoiceByresourceRef(@Param("resourceRef") String resourceRef);

	@Query(value = "select i from ContractInvoice i where lower(i.counterpartyId.companyCode)= :companyCode")
	public List<ContractInvoice> findByInvoiceByCompany(@Param("companyCode") String companyCode);
	
	@Query("select count(distinct d.contractInvoice.id) from ContractInvoiceDetail d where d.contractCost.contractresource= ?1 ")
	public Integer findforInvoiceRef(Contractresource resource);
	
	@Query("select count(distinct d.contractInvoice.id) from ContractInvoiceDetail d where d.contractCost.contract= ?1 ")
	public Integer findforInvoiceRef(Contract contract);
	
	@Query("select count(d.id) from ContractInvoice d where DATE_FORMAT(d.createTime, '%Y-%m-%d')=DATE_FORMAT(NOW(), '%Y-%m-%d')")
	public Integer findforInvoiceRef();
}
