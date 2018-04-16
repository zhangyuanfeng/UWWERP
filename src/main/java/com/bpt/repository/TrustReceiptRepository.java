package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.TrustReceipt;

@Repository
public interface TrustReceiptRepository extends CrudRepository<TrustReceipt, Integer> {

	public List<TrustReceipt> findAll();

	public List<TrustReceipt> findByStatus(Item status);
	
	public List<TrustReceipt> findByLetterOfCredit(Letterofcredit lc);
	
	public TrustReceipt findByContractPayment(ContractPayment contractPayment);
	
	@Query("select tr from TrustReceipt tr where tr.updateTime >= ?1 and tr.updateTime <= ?2 and tr.trStatus in (?3)")
	public List<TrustReceipt> findByTimeAndStatus(Date startDate, Date endDate, Item... status);
}
