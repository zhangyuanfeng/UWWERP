package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Item;

/**
 * @author zyf
 *
 */
@Repository
public interface ContractInvoiceRepository extends CrudRepository<ContractInvoice, Integer> {

	public ContractInvoice findById(Integer id);
	
	
	public String findInvoiceRefById(Integer id);

	public List<ContractInvoice> findByInvoiceStatusId(Item status);

	@Query(value = "select i.* from contract_invoice i left join company co on co.id = i.counterparty_id "
			+ "left join contract_invoice_detail d on i.id = d.invoice_id "
			+ "left join  contract_cost cc on cc.id=d.cost_id left join contract c on c.id = cc.contract_id "
			+ "where c.contract_id like :contractId% and co.company_code = :companyCode group by i.id ", nativeQuery = true)
	public List<ContractInvoice> findByInvoiceByCompanyAndContract(@Param("companyCode") String companyCode,
			@Param("contractId") String contractId);
	

}
