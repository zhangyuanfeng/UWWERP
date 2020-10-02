package com.bpt.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;

/**
 * @author zyf
 *
 */
@Repository

public interface ContractInvoiceDetailRepository extends CrudRepository<ContractInvoiceDetail, Integer>, JpaSpecificationExecutor<ContractInvoiceDetail> {

	public ContractInvoiceDetail findById(Integer id);

	public ContractInvoiceDetail findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public List<ContractInvoiceDetail> findByContractCostContract(Contract type);

	public List<ContractInvoiceDetail> findByContractCost(ContractCost contractCost);

	@Query("select d.contractInvoice from ContractInvoiceDetail d where d.contractCost = ?1")
	public List<ContractInvoice> findContractInvoiceByContractCost(ContractCost contractCost);

	public List<ContractInvoiceDetail> findByContractInvoice(ContractInvoice contractInvoice);

	public ContractInvoiceDetail findByContractCostAndContractInvoice(ContractCost contractCost,
			ContractInvoice contractInvoice);

	@Transactional
	public void deleteByContractInvoice(ContractInvoice contractInvoice);
	
	@Transactional
	public void deleteByContractCost(ContractCost contractCost);

	@Query("select SUM(amount) from ContractInvoiceDetail o where o.contractInvoice = ?1")
	public BigDecimal findTotalAmountByContractInvoice(ContractInvoice contractInvoice);

	@Query("select SUM(amount) from ContractInvoiceDetail o where o.contractCost = ?1 and o.contractInvoice.invoiceStatusId = ?2")
	public BigDecimal findTotalAmountByContractCostAndInvoiceStatus(ContractCost type, Item Status);

	@Query("select distinct o.contractInvoice from ContractInvoiceDetail o  where o.contractCost.contract = ?1 ")
	public List<ContractInvoice> findContractInvoiceByContract(Contract contract);

	@Query("select distinct o.contractInvoice from ContractInvoiceDetail o  where o.contractCost.contractresource = ?1 ")
	public List<ContractInvoice> findContractInvoiceByContractresource(Contractresource contract);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t where t.contractInvoice.counterpartyId.id= :counterpartyId")
	public List<ContractInvoice> findByCounterpartyId(@Param("counterpartyId") int counterpartyId);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t where t.contractInvoice.counterpartyId.id= :counterpartyId and lower(t.contractCost.contract.contractId) like %:contractId%")
	public List<ContractInvoice> findByCounterpartyAndContract(@Param("counterpartyId") int counterpartyId,
			@Param("contractId") String contractId);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t where lower(t.contractCost.contract.contractId) like %:contractId%")
	public List<ContractInvoice> findByContract(@Param("contractId") String contractId);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t "
			+ "where lower(t.contractCost.contract.contractId) like %?1% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?2)")
	public List<ContractInvoice> findByContractAndNotStatus(String contractId, Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t "
			+ "where lower(t.contractInvoice.invoiceRef) like %?1% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?2)")
	public List<ContractInvoice> findByInvoiceAndNotStatus(String invoiceRef, Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t "
			+ "where t.contractInvoice.counterpartyId.id= ?1 " + "and t.contractInvoice.invoiceStatusId.id not in (?2)")
	public List<ContractInvoice> findByCounterpartyAndNotStatus(int counterpartyId, Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t "
			+ "where t.contractInvoice.counterpartyId.id= ?1 "
			+ "and lower(t.contractCost.contract.contractId) like %?2% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?3)")
	public List<ContractInvoice> findByCounterpartyAndContractAndNotStatus(int counterpartyId, String contractId,
			Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t "
			+ "where t.contractInvoice.counterpartyId.id= ?1 " + "and lower(t.contractInvoice.invoiceRef) like %?2% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?3)")
	public List<ContractInvoice> findByCounterpartyAndInvoiceAndNotStatus(int counterpartyId, String invoiceRef,
			Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t "
			+ "where lower(t.contractCost.contract.contractId) like %?1% "
			+ "and lower(t.contractInvoice.invoiceRef) like %?2% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?3)")
	public List<ContractInvoice> findByContractAndInvoiceAndNotStatus(String contractId, String invoiceRef,
			Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t "
			+ "where t.contractInvoice.counterpartyId.id= ?1 "
			+ "and lower(t.contractCost.contract.contractId) like %?2% "
			+ "and lower(t.contractInvoice.invoiceRef) like %?3% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?4)")
	public List<ContractInvoice> findByCounterpartyAndContractAndInvoiceAndNotStatus(int counterpartyId,
			String contractId, String invoiceRef, Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t, NoticeDebetDetail l "
			+ "where t.contractInvoice = l.contractInvoice " + "and t.contractInvoice.counterpartyId.id= ?1 "
			+ "and lower(t.contractInvoice.invoiceRef) like %?2% "
			+ "and lower(l.noticeDebet.debetNoticeRef) like %?3% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?4)")
	public List<ContractInvoice> findByCounterpartyAndInvoiceAndNoticeDebetAndNotStatus(Integer companyId,
			String invoiceRef, String noticeDebetRef, Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t, NoticeDebetDetail l "
			+ "where t.contractInvoice = l.contractInvoice " + "and t.contractInvoice.counterpartyId.id= ?1 "
			+ "and lower(l.noticeDebet.debetNoticeRef) like %?2% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?3)")
	public List<ContractInvoice> findByCounterpartyAndNoticeDebetAndNotStatus(int counterpartyId, String noticeDebetRef,
			Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t, NoticeDebetDetail l  "
			+ "where t.contractInvoice = l.contractInvoice " + "and lower(t.contractInvoice.invoiceRef) like %?1% "
			+ "and lower(l.noticeDebet.debetNoticeRef) like %?2% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?3)")
	public List<ContractInvoice> findByInvoiceAndNoticeDebetAndNotStatus(String invoiceRef, String noticeDebetRef,
			Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t, NoticeDebetDetail l "
			+ "where t.contractInvoice = l.contractInvoice " + "and lower(l.noticeDebet.debetNoticeRef) like %?1% "
			+ "and t.contractInvoice.invoiceStatusId.id not in (?2)")
	public List<ContractInvoice> findByNoticeDebetAndNotStatus(String noticeDebetRef, Set<Integer> statusIds);

	@Query("select distinct t.contractInvoice from ContractInvoiceDetail t where t.contractInvoice.counterpartyId.id= ?1 and t.contractInvoice.invoiceStatusId.id not in (?2) and  t.contractInvoice.invoiceType.id in (?3)")
	public List<ContractInvoice> findByCounterpartyAndNotStatusAndType(int counterpartyId, Set<Integer> statusIds,
			Set<Integer> TypeIds);

}
