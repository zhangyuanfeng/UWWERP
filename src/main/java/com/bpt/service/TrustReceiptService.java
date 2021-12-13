package com.bpt.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.TrustReceipt;
import com.bpt.repository.TrustReceiptRepository;

@Service
public class TrustReceiptService {
	@Autowired
	private TrustReceiptRepository trustReceiptRepository;

	public List<TrustReceipt> findAll() {
		return trustReceiptRepository.findAll();
	}

	public List<TrustReceipt> findByStatusANDLetterOfCreditIssueBank(Item status,Company bank) {
		return trustReceiptRepository.findByStatusAndLetterOfCreditIssueBank(status,bank);
	}
	
	public List<TrustReceipt> findByStatusAndLetterOfCreditIssueBankAndLetterOfCreditIssueLcType(Item status,Company bank,Item lcType){
		return trustReceiptRepository.findByStatusAndLetterOfCreditIssueBankAndLetterOfCreditLcType(status, bank, lcType);
	}
	
	public List<TrustReceipt> findByStatusAndLetterOfCreditAndBankAccountBank(Item status,Letterofcredit lc,Company bank){
		return trustReceiptRepository.findByStatusAndLetterOfCreditAndBankAccountBank(status, lc, bank);
	}
	
	public List<Letterofcredit> findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditLcStatus(Company bank,Item lcStatus, Item... status){
		return trustReceiptRepository.findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditStatus(bank, lcStatus, status);
	}
	
	public List<Letterofcredit> findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditLcStatusAndLetterOfCreditLcType(Company bank,Item lcStatus,Item lcType, Item... status){
		return trustReceiptRepository.findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditStatusAndLetterOfCreditLcType(bank, lcStatus, lcType,status);
	}
	
	
	public List<TrustReceipt> findByStatus(Item status) {
		return trustReceiptRepository.findByStatus(status);
	}
	
	public void save(TrustReceipt trustReceipt){
		trustReceiptRepository.save(trustReceipt);
	}
	
	public TrustReceipt findById(int id) {
		return trustReceiptRepository.findOne(id);
	}
	
	public List<TrustReceipt> findByLetterOfCredit(Letterofcredit lc) {
		return trustReceiptRepository.findByLetterOfCredit(lc);
	}
	
	public TrustReceipt findByContractPayment(ContractPayment contractPayment){
		List<TrustReceipt> trList = trustReceiptRepository.findByContractPayment(contractPayment);
		if(trList.size() > 0) {
			return trList.get(0);
		}else {
			return null;
		}
	}
	
	public TrustReceipt findByContractPaymentAndContractInvoice(ContractPayment contractPayment, ContractInvoice contractInvoice){
		return trustReceiptRepository.findByContractPaymentAndContractInvoice(contractPayment, contractInvoice);
	}
	
	public List<TrustReceipt> findByTimeAndStatus(Date startDate, Date endDate, Item... status){
		return trustReceiptRepository.findByTimeAndStatus(startDate, endDate, status);
	}
}

