package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.TrustReceipt;

@Repository
public interface TrustReceiptRepository extends CrudRepository<TrustReceipt, Integer> {

	public List<TrustReceipt> findAll();

	public List<TrustReceipt> findByStatus(Item status);
	
	public List<TrustReceipt> findByLetterOfCredit(Letterofcredit lc);
	
	public List<TrustReceipt> findByContractPayment(ContractPayment contractPayment);
	
	public TrustReceipt findByContractPaymentAndContractInvoice(ContractPayment contractPayment, ContractInvoice contractInvoice);
	
	@Query("select tr from TrustReceipt tr where tr.updateDate >= ?1 and tr.updateDate <= ?2 and tr.status in (?3)")
	public List<TrustReceipt> findByTimeAndStatus(Date startDate, Date endDate, Item... status);
	
	public List<TrustReceipt> findByStatusAndLetterOfCreditIssueBank(Item status,Company bank);
	
	public List<TrustReceipt> findByStatusAndLetterOfCreditIssueBankAndLetterOfCreditLcType(Item status,Company bank,Item lcType);
	
	@Query("select distinct tr.letterOfCredit from TrustReceipt tr where  tr.letterOfCredit.issueBank = ?1 and tr.letterOfCredit.status = ?2 and tr.status in (?3)")
	public List<Letterofcredit> findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditStatus(Company bank,Item lcStatus,Item... status);
	
	
	@Query("select distinct tr.letterOfCredit from TrustReceipt tr where tr.letterOfCredit.issueBank = ?1 and tr.letterOfCredit.status = ?2 and tr.letterOfCredit.lcType = ?3 and tr.status in (?4) ")
	public List<Letterofcredit> findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditStatusAndLetterOfCreditLcType(Company bank,Item lcStatus,Item lcType,Item... status);
	
	public List<TrustReceipt> findByStatusAndLetterOfCreditAndBankAccountBank(Item status,Letterofcredit lc,Company bank);
}
