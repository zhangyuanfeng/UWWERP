package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Item;

/**
 * @author zyf
 *
 */
@Repository

public interface ContractPaymentDetailRepository extends CrudRepository<ContractPaymentDetail, Integer> {

	public ContractPaymentDetail findById(Integer id);

	public List<ContractPaymentDetail> findByPaymentId(Integer PaymentId);
	
//	@Query("SELECT DISTINCT(p) FROM ContractPaymentDetail pd, ContractInvoiceDetail p WHERE pd.contractInvoice = p.contractInvoice AND pd.paymentId = ?1")
//	public List<ContractInvoiceDetail> findInvoiceDetailByPaymentId(Integer PaymentId);

	@Transactional
	public void deleteByPaymentId(Integer payment);

	@Query("select SUM(amount) from ContractPaymentDetail o where o.paymentId = ?1")
	public BigDecimal findTotalAmountByPaymentId(Integer payment_id);

	@Query("select SUM(o.amount) from ContractPaymentDetail o, ContractInvoiceDetail t , ContractPayment p where o.contractInvoice = t.contractInvoice and t.contractCost = ?1 and o.paymentId = p.id and p.paymentStatus = ?2")
	public BigDecimal findTotalAmountByContractCostAndPaymentStatus(ContractCost type, Item Status);

	@Query("select p from ContractPayment p where p.id in (select distinct o.paymentId from ContractPaymentDetail o, ContractInvoiceDetail t where o.contractInvoice = t.contractInvoice and t.contractCost.contract = ?1 )")
	public List<ContractPayment> findContractPaymentByContract(Contract contract);

	public ContractPaymentDetail findByContractInvoiceAndPaymentId(ContractInvoice contractInvoice,
			Integer contractPayment);

	@Query("select SUM(o.amount) from ContractPaymentDetail o, ContractPayment p where o.contractInvoice = ?1 and o.paymentId = p.id and p.paymentStatus in ?2 ")
	public BigDecimal findTotalAmountByContractInvoice(ContractInvoice contractInvoice, List<Item> status);

	public List<ContractPaymentDetail> findByContractInvoice(ContractInvoice contractInvoice);

	@Query("select p from ContractPayment p where p.id in (select d.paymentId from ContractPaymentDetail d where d.contractInvoice = ?1)")
	public List<ContractPayment> findPaymentByContractInvoice(ContractInvoice contractInvoice);

	@Query("select p from ContractPayment p where p.id in (select d.paymentId from ContractPaymentDetail d where d.contractInvoice = ?1) AND p.paymentStatus != ?2")
	public List<ContractPayment> findActivePaymentByContractInvoice(ContractInvoice contractInvoice, Item status);

	@Query("select p from ContractPayment p where p.id in ( select distinct o.paymentId from ContractPaymentDetail o, ContractInvoiceDetail t where o.contractInvoice = t.contractInvoice and t.contractCost = ?1 )")
	public List<ContractPayment> findPaymentByContractCost(ContractCost cost);

	@Query(value = "SELECT sum(contract_payment_detail.amount) AS amount " + "FROM contract_payment_detail "
			+ "LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id "
			+ "LEFT JOIN ( SELECT DISTINCT contract_cost.contract_id,contract_invoice_detail.invoice_id "
			+ "FROM contract_invoice_detail LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id "
			+ ") invoiceResource ON invoiceResource.invoice_id = contract_payment_detail.contract_invoice_id "
			+ "WHERE contract_payment.payment_status = 38  AND invoiceResource.contract_id = ?1", nativeQuery = true)
	public BigDecimal findSettleAmountByContract(Integer contractId);

	@Query("select SUM(t.contractCost.amount) from ContractPaymentDetail o, ContractInvoiceDetail t , ContractPayment p where o.contractInvoice = t.contractInvoice and t.contractCost.contract = ?1 and o.paymentId = p.id and p.paymentTerm = ?2 and p.paymentStatus = ?3")
	public BigDecimal findTotalTRAmountByContract(Contract contract, Item paymentTerm, Item status);

	@Query("SELECT DISTINCT(p) FROM ContractPaymentDetail pd, ContractPayment p WHERE pd.paymentId = p.id AND pd.contractInvoice = ?1 order by p.createTime desc")
	public List<ContractPayment> findPaymentByInvoiceAndPaymentStatus(ContractInvoice contractInvoice);

}
