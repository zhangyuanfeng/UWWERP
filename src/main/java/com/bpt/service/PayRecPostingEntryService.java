package com.bpt.service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.FinPostingLog;
import com.bpt.entity.Item;
//import com.bpt.entity.ArApIntegrationData;
import com.bpt.entity.PayRecPostingEntry;
import com.bpt.entity.Ship;
import com.bpt.entity.TrustReceipt;
import com.bpt.fin.integration.exception.FinIntegrationBankAccountNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationDescriptionNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationDocTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationExceptionNoPaymentTerm;
import com.bpt.fin.integration.exception.FinIntegrationInvTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationResourceRefNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationTRNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationVesselNotDefinedException;
import com.bpt.repository.PayRecPostingEntryRepo;
import com.bpt.repository.history.TrustReceiptHistoryRepository;
import com.bpt.util.FinIntegrationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.ItemStrConst;
import com.constant.PostFlagConst;

@Service
public class PayRecPostingEntryService {

	@Autowired 
	private PayRecPostingEntryRepo payRecPostingEntryRepo;
	@Autowired
	private ContractPaymentService ctrPymtSvc;
	@Autowired
	private ContractPaymentDetailService cpdSvc;
	@Autowired
	private ContractInvoiceDetailService cidSvc;
	@Autowired
	private ContractShipmentEventService cseSvc;
	@Autowired
	private TrustReceiptService trSvc;
	@Autowired
	private ApplicationConfiguration appConfig;
	@Autowired
	private BankAccountService baSvc;
	@Autowired
	private TrustReceiptHistoryService trHSvc;
	
	public void save(PayRecPostingEntry data) {
		payRecPostingEntryRepo.save(data);
	}
	public void save(List<PayRecPostingEntry> data) {
		payRecPostingEntryRepo.save(data);
	}
	
	public List<PayRecPostingEntry> findByPostFlag(Integer ... x){
		List<PayRecPostingEntry> ret = new ArrayList<PayRecPostingEntry>();
		for(Integer y :x){
			ret.addAll(payRecPostingEntryRepo.findByPostFlag(y));
		}
		return ret;
	}

	public List<PayRecPostingEntry> findByInvDate(FinPostingLog logId, Date startDate, Date endDate){
		List<PayRecPostingEntry> result = findPaymentByInvDate(logId,startDate,endDate);
		result.addAll(findTRByInvDate(logId,startDate,endDate));
		
		return result;
	}
	// TR settlement transaction will be posted to U8
	public List<PayRecPostingEntry> findTRByInvDate(FinPostingLog logId, Date startDate, Date endDate){
		List<PayRecPostingEntry> result = new ArrayList<PayRecPostingEntry>();

		List<TrustReceipt> trs = trSvc.findByTimeAndStatus(startDate,endDate,ItemEnum.getInstance().TR_STATUS_SETTLED.getItem(),ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem());
		
		for (TrustReceipt tr : trs) {
			ContractPayment cp = tr.getContractPayment();
			// payment could be not linked with any invoice  
			if(cpdSvc.findByPayment(cp).size()==0){
				continue; //payment not linked with any invoice
			}
			
		
//			for(ContractPaymentDetail cpd : cpdSvc.findByPayment(cp)){
			
				ContractInvoice ci = tr.getContractInvoice();
				
				String ccy = null;
				if(cp.getCurrency()!=null){
					ccy = cp.getCurrency().getName();
				}else{
					// to do - fix payment currency problem - if not registered any currency use invoice currency.,
					ccy = ci.getCurrency().getName();
				}
				ContractCost cc = cidSvc.findByContractInvoice(ci).get(0).getContractCost();
				
				String payRecNo = cp.getPaymentRef();
				
				if(payRecNo==null) {
					payRecNo = "NIL-"+cp.getId().toString();
				}else if(payRecNo.equalsIgnoreCase("NA")) {
					payRecNo = payRecNo+"-"+cp.getId();
				}else if(payRecNo.isEmpty()){
					payRecNo = "NIL-"+cp.getId().toString();
				}
				
				
				BigDecimal tranAmt = trHSvc.findTranAmt(tr.getId(), tr.getSettleDate());
				if(tranAmt==null){
					tranAmt = tr.getSettledAmt();
				}
				
				
				PayRecPostingEntry data = new PayRecPostingEntry(logId, FinIntegrationUtil.getPayRecDocType(ci,cc),tr.getSettleDate(),payRecNo+"Tr",ccy,new BigDecimal("1.0"),tranAmt,tranAmt,"M");
				
				List<PayRecPostingEntry> postList = payRecPostingEntryRepo.findByPayRecNoAndPostFlag(data.getPayRecNo(),1);
				
				if(postList.size()>0){
					SimpleDateFormat sdf = new SimpleDateFormat("ddMM");
					String ddMM = sdf.format(cp.getUpdateTime());
					data.setPayRecNo(data.getPayRecNo()+ddMM);
				}
				
				data.setInvoiceNo(ci.getInvoiceRef());
				String dc = "";

				dc = "D";
				data.setDc(dc);
				if(cidSvc.findByContractInvoice(ci)==null || cidSvc.findByContractInvoice(ci).size()==0){
					System.out.println(ci.getId());
					//There are cases that the CI does not have the invoice details. (under investigation)
					continue;
				}
				
				String resourceNo = cc.getContractresource()==null?"":cc.getContractresource().getResourceRef();
				if(cc.getContract().getRoleId().getId().intValue() == (ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId())){
					if(cc.getContractresource().getCounterpartyResource()!=null){
						resourceNo = cc.getContractresource().getCounterpartyResource().getResourceRef();
					}
				}
				Company c = cp.getCounterparty();
				Item contractRole = cc.getContract().getRoleId();
				String customerCode = null;
				String vendorCode = null;
				
				
				if(contractRole.getName().equalsIgnoreCase(ItemStrConst.Contract_Buy)){
					vendorCode = c.getSupplierCode(); 
				}else{
					customerCode = c.getCustomerCode();
				}
				
				if(tr.getBankAccount()!=null)
					data.setAccount(tr.getBankAccount().getUfidaAccountCode());

				String invType = ci.getInvoiceType().getName();
				String vessel = null;
				ContractShipmentEvent cse = cseSvc.findByContractresourceAndEventName(cc.getContractresource(), ItemStrConst.Vessel_Nomination);
				if(cse!=null){
					Ship ship = cse.getVessel();
					if(ship!=null){
						vessel = ship.getName();
					}
				}
				
				data.setResourceNo(resourceNo);
				data.setRoleId(contractRole.getId());
				data.setCustomerCode(customerCode);
				data.setVendorCode(vendorCode);
				data.setVessel(vessel);
				data.setInvType(invType);
				
				if(data.getVessel()!=null)
					data.setVessel(data.getVessel().replaceAll("'", ""));
				
				try{
					data.setOppositeAccount(FinIntegrationUtil.getTRPayRecOppositeAccount(cp,appConfig.getDefaultIntLE(),baSvc));
					data.setDescription(FinIntegrationUtil.getTRTranDescription(cp, contractRole.getId(), resourceNo, invType, vessel));
					
					data.setPostFlag(PostFlagConst.Pending_File_Gen);
			
				} catch (FinIntegrationTRNotDefinedException|FinIntegrationBankAccountNotDefinedException|FinIntegrationVesselNotDefinedException | FinIntegrationResourceRefNotDefinedException
						| FinIntegrationInvTypeNotDefinedException | FinIntegrationDocTypeNotDefinedException 
						| FinIntegrationDescriptionNotDefinedException | FinIntegrationExceptionNoPaymentTerm e ) {
					data.setPostFlag(e.getErrorCode());
				} 
				try{
					save(data);
				}catch(DataIntegrityViolationException de){
					de.printStackTrace();
				}
				
				result.add(data);
			//}
		}

		return result;
	}

	//Payment status will be posted to U8
	public List<PayRecPostingEntry> findPaymentByInvDate(FinPostingLog logId, Date startDate, Date endDate){
		
		List<PayRecPostingEntry> result = new ArrayList<PayRecPostingEntry>();

		List<ContractPayment> cps = ctrPymtSvc.findByPaymentDateRangeStatus(startDate, endDate, ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem());
		
		//find a list of invoices under each
		for(ContractPayment cp : cps){
			// payment could be not linked with any invoice  
			if(cpdSvc.findByPayment(cp).size()==0){
				continue; //payment not linked with any invoice
			}
			
			if(cp.getPaymentTerm()==null) {
				//System Generate Payment
				continue;
			}
			
			List<PayRecPostingEntry> postList = payRecPostingEntryRepo.findByPayRecNoAndPostFlag(cp.getPaymentRef(),1);
			
			Boolean flag = false;
			
			for(PayRecPostingEntry post:postList) {
				if(cp.getPaymentDate().equals(post.getPayRecDate())) {
					flag = true;
					continue; //payment Record has been generated
				}
			}
			
			if(flag) {
				continue; //payment Record has been generated
			}else if(postList.size()>0){
				SimpleDateFormat sdf = new SimpleDateFormat("ddMM");
				String ddMM = sdf.format(cp.getCreateTime());
				cp.setPaymentRef(cp.getPaymentRef()+ddMM);
			}
			
			for(ContractPaymentDetail cpd : cpdSvc.findByPayment(cp)){
			
				ContractInvoice ci = cpd.getContractInvoice();
				
				String ccy = null;
				if(cp.getCurrency()!=null){
					ccy = cp.getCurrency().getName();
				}else{
					// to do - fix payment currency problem - if not registered any currency use invoice currency.,
					ccy = ci.getCurrency().getName();
				}
				
				System.out.println("Invoice:"+ci.getInvoiceRef());
				ContractCost cc = cidSvc.findByContractInvoice(ci).get(0).getContractCost();
				String payRecNo = cp.getPaymentRef();
				
				if(payRecNo==null) {
					payRecNo = "NIL-"+cp.getId().toString();
				}else if(payRecNo.equalsIgnoreCase("NA")) {
					payRecNo = payRecNo+"-"+cp.getId();
				}else if(payRecNo.isEmpty()){
					payRecNo = "NIL-"+cp.getId().toString();
				}
				
				PayRecPostingEntry data = new PayRecPostingEntry(logId, FinIntegrationUtil.getPayRecDocType(ci, cc),cp.getPaymentDate(),payRecNo,ccy,new BigDecimal("1.0"),cpd.getAmount(),cpd.getAmount(),"M");
				
				data.setInvoiceNo(ci.getInvoiceRef());

				if(cidSvc.findByContractInvoice(ci)==null || cidSvc.findByContractInvoice(ci).size()==0){
					System.out.println(ci.getId());
					//There are cases that the CI does not have the invoice details. (under investigation)
					continue;
				}
				String resourceNo = "";
				
				if(cc.getContractresource()!=null){
					resourceNo =cc.getContractresource().getResourceRef();
					if(cc.getContract().getRoleId().getId().intValue() == (ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId())){
						if(cc.getContractresource().getCounterpartyResource()!=null){
							resourceNo = cc.getContractresource().getCounterpartyResource().getResourceRef();
						}
					}
				}
				
				if(cp.getFinacePaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_MIX.getId()) {
					TrustReceipt tr = trSvc.findByContractPayment(cp);
					
					data.setTrAmount(tr.getAmount());
					
					data.setTtAmount(cp.getAmount().subtract(tr.getAmount()));
					
					BankAccount account = baSvc.findByCompanyAndBankAndAccountTypeAndAccountCcyType(tr.getBankAccount().getCompany(), tr.getBankAccount().getBank(), 
							ItemEnum.getInstance().ACCOUNT_TYPE_CURRENT.getItem(), tr.getBankAccount().getAccountCcyType());
								
					if(account!=null)
						data.setTtAccount(account.getUfidaAccountCode());
				}
				
				Company c = cp.getCounterparty();
				Item contractRole = cc.getContract().getRoleId();
				String customerCode = null;
				String vendorCode = null;
				String dc = "";
				BigDecimal oAmt = data.getOriginalAMT().abs();
				BigDecimal lAmt = data.getLocalAMT().abs();
				if(contractRole.getName().equalsIgnoreCase(ItemStrConst.Contract_Buy)){
					vendorCode = c.getSupplierCode(); 
					data.setAccount("220105");
					
					if(ci.getDetail()!=null && ci.getDetail().contains("PortCharge Retrun")) {
						vendorCode = null;
						customerCode = c.getCustomerCode();
						data.setAccount("120105");
					}
					
					dc = "D";
					//System AR AP is different from finance AR AP. System AR AP is the money flow direction
					
					if(cpd.getContractInvoice().getPaymentRole().getId() == ItemEnum.getInstance().PAYMENT_ROLE_AR.getId()) { // incoming in Buy - positive
						oAmt = oAmt.multiply(new BigDecimal("-1"));
						lAmt = lAmt.multiply(new BigDecimal("-1"));
					}else { //outgoing money in sell contract - negative
//						do nothing stay positive
					}
				}else{
					customerCode = c.getCustomerCode();
					data.setAccount("120105");
					dc ="C";
					//System AR AP is different from finance AR AP. System AR AP is the money flow direction
					if(cpd.getContractInvoice().getPaymentRole().getId() == ItemEnum.getInstance().PAYMENT_ROLE_AR.getId()) { // incoming in sell - positive
//						do nothing stay positive
					}else { //outgoing money in sell contract - negative
						oAmt = oAmt.multiply(new BigDecimal("-1"));
						lAmt = lAmt.multiply(new BigDecimal("-1"));
					}
				}
				
				data.setDc(dc);
				data.setOriginalAMT(oAmt);
				data.setLocalAMT(lAmt);
				
				String invType = ci.getInvoiceType().getName();
				String vessel = null;
				ContractShipmentEvent cse = cseSvc.findByContractresourceAndEventName(cc.getContractresource(), ItemStrConst.Vessel_Nomination);
				if(cse!=null){
					Ship ship = cse.getVessel();
					if(ship!=null){
						vessel = ship.getName();
					}
				}
				
				data.setResourceNo(resourceNo);
				data.setRoleId(contractRole.getId());
				data.setCustomerCode(customerCode);
				data.setVendorCode(vendorCode);
				data.setVessel(vessel);
				data.setInvType(invType);
				
				if(StringUtils.isEmpty(data.getResourceNo())&& c !=null) {
					if(c!=null && c.getComments()!=null && c.getComments().startsWith("BR")) {
						data.setResourceNo(c.getComments());
					}
				}
				
				if(data.getVessel()!=null)
					data.setVessel(data.getVessel().replaceAll("'", ""));
				
				try{
					data.setOppositeAccount(FinIntegrationUtil.getPayRecOppositeAccount(cp,ci));
					data.setDescription(FinIntegrationUtil.getPayRecDescription(cp, contractRole.getId(), resourceNo, invType, vessel, ci));
					
					data.setPostFlag(PostFlagConst.Pending_File_Gen);
			
				} catch (FinIntegrationTRNotDefinedException|FinIntegrationBankAccountNotDefinedException|FinIntegrationVesselNotDefinedException | FinIntegrationResourceRefNotDefinedException
						| FinIntegrationInvTypeNotDefinedException | FinIntegrationDocTypeNotDefinedException 
						| FinIntegrationDescriptionNotDefinedException | FinIntegrationExceptionNoPaymentTerm e ) {
					data.setPostFlag(e.getErrorCode());
				} 
				
				if(cp.getCurrency().getId()!= ItemConstants.ITEM_USD) {
					if(cp.getFxType()!=null && cp.getFxAmount()!=null) {
						data.setCcy(cp.getFxType().getName());
						data.setXRate(cp.getFxRate());
						data.setOriginalAMT(cp.getAmount());
						data.setLocalAMT(cp.getFxAmount());
					}
				}else {
					if(cp.getFxType()!=null && cp.getFxAmount()!=null) {
						data.setCcy(cp.getFxType().getName());
						data.setXRate(cp.getFxRate());
						data.setOriginalAMT(cp.getFxAmount());
					}
				}
				
				try{
					save(data);
				}catch(DataIntegrityViolationException de){
					de.printStackTrace();
				}
				
				result.add(data);
			}
		}

		return result;
	}

}
