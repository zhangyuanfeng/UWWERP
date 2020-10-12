package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.Company;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcCredit;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.TrustReceipt;
import com.bpt.repository.LcCreditRepository;
import com.bpt.ui.view.finance.creditusage.BankCreditUsedResponse;
import com.constant.ItemEnum;
import com.vaadin.ui.Label;

@Service
public class LcCreditService {
	
	@Autowired
	private LcCreditRepository lcCreditRepository;
	
	@Autowired
	private LCService lcService;
	
	@Autowired
	private LCResourceService lcResourceService;
	
	@Autowired
	private ContractresourceService contractresourceService;
	
	@Autowired
	private ContractPaymentService contractPaymentService;
	
	@Autowired
	private ArrivalNoticeService arrivalNoticeService;
	
	@Autowired
	private TrustReceiptService trustReceiptService;
	
	public List<LcCredit> findAll(){
		return lcCreditRepository.findAll();
	}
	
	public List<BankCreditUsedResponse> getBankCreditUsage(Company bank,Item lcType){
		List<BankCreditUsedResponse> result = new Vector();
		
		if(lcType!=null) {
			//拿到该银行所有使用的LC
			List<Letterofcredit> lcList = lcService.findActiveLCByIssueBankAndLCType(bank.getId(),lcType.getId());
			
			//计算单个LC的未到单额度使用量
			for(Letterofcredit lc:lcList) {
				BigDecimal totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
				
				System.out.println("LCReferece:"+lc.getLcReference()+"|TotalBalance:"+totalBalance);
				
				List<ContractPayment> anList = contractPaymentService.findByLc(lc);
				
				Item setTimes = lc.getSettlementTimes();
				
				//最大到单次数
				int settlementTime = 1;
				
				if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PRO.getId() || 
						setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_FA.getId() ) {
					settlementTime = 1;
				}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPA.getId()||
						setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROFA.getId()) {
					settlementTime = 2;
				}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPAFA.getId()) {
					settlementTime = 3;
				}
				
				List<LcResourceMapping> lsResourceList = lcResourceService.findByLetterofcredit(lc);
				
				settlementTime = settlementTime * lsResourceList.size();
				
				int anCount = 0;
				
				for(ContractPayment an:anList) {
					
					if(an.getPaymentStatus().getId().intValue()!=ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getId()) {
						continue;
					}
					
					anCount = anCount + contractPaymentService.findNumberOfResourceByPayment(an);
					
					totalBalance = totalBalance.subtract(an.getAmount());
				}
				
				if(anCount >= settlementTime) {
					totalBalance = new BigDecimal("0");
				}
				
				System.out.println("anCount:"+anCount+"|TotalBalance:"+totalBalance);
				
//				if(totalBalance.compareTo(new BigDecimal("0.01"))>0) {
					BankCreditUsedResponse response = new BankCreditUsedResponse();
					response.setLcNo(lc.getLcReference());
					response.setResourceRef(lcService.findResourceReferenceByLC(lc));
					response.setVesselName(lcService.findVesselNameByLC(lc));
					response.setLcAmount(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
					response.setLcBalance(totalBalance);
					response.setTotalUsage(totalBalance);
					response.setTrUsage(new BigDecimal("0"));
					response.setLcExpriedDate(lc.getActualLCExpiryDate());
					response.setLcType(lc.getLcType().getName());
					response.setSettlementTime(lc.getSettlementTimes().getName());
					result.add(response);
//				}
			}
			
			//计算总的TR使用额度
			List<TrustReceipt> activeTRList = trustReceiptService.findByStatusAndLetterOfCreditIssueBankAndLetterOfCreditIssueLcType(ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem(), bank, lcType);
			
			activeTRList.addAll(trustReceiptService.findByStatusAndLetterOfCreditIssueBankAndLetterOfCreditIssueLcType(ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem(), bank, lcType));
			
			for(TrustReceipt tr:activeTRList) {
				BigDecimal trAmount = tr.getAmount().subtract(tr.getSettledAmt()==null?new BigDecimal("0"):tr.getSettledAmt());
				
				boolean hasFlag = false;
				
				for(BankCreditUsedResponse response:result) {
					if(response.getLcNo().equalsIgnoreCase(tr.getLetterOfCredit().getLcReference())) {
						response.setTrUsage(response.getTrUsage().add(trAmount));
						response.setTotalUsage(response.getTotalUsage().add(trAmount));
						hasFlag = true;
						break;
					}
				}
				
				if(!hasFlag) {
					BankCreditUsedResponse response = new BankCreditUsedResponse();
					response.setLcNo(tr.getLetterOfCredit().getLcReference());
					response.setResourceRef(lcService.findResourceReferenceByLC(tr.getLetterOfCredit()));
					response.setLcAmount(tr.getLetterOfCredit().getLcAmount().multiply(tr.getLetterOfCredit().getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
					response.setLcBalance(new BigDecimal("0"));
					response.setTotalUsage(trAmount);
					response.setTrUsage(trAmount);
					response.setLcExpriedDate(tr.getLetterOfCredit().getActualLCExpiryDate());
					response.setLcType(tr.getLetterOfCredit().getLcType().getName());
					response.setSettlementTime(tr.getLetterOfCredit().getSettlementTimes().getName());
					result.add(response);
				}
			}
		
		} else {
			List<Letterofcredit> pdlcList = lcService.findByStatusAndIssueBank(ItemEnum.getInstance().LC_BANK_APPROVED.getItem(), bank);
			
			//待开证额度
			for(Letterofcredit lc:pdlcList) {
				BankCreditUsedResponse response = new BankCreditUsedResponse();
				response.setLcNo("");
				response.setResourceRef(lcService.findResourceReferenceByLC(lc));
				response.setLcAmount(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
				response.setLcBalance(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
				response.setTotalUsage(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
				response.setTrUsage(new BigDecimal("0"));
				response.setSettlementTime(lc.getSettlementTimes().getName());
				result.add(response);
			}
		}
		return result;
	}
	
	public List<BankCreditUsedResponse> getBankCreditUsage(Company bank){
		List<BankCreditUsedResponse> result = new Vector();
	
		//拿到该银行所有使用的LC
		List<Letterofcredit> 	lcList = lcService.findActiveLCByIssueBankOrderByLCType(bank.getId());
			
			//计算单个LC的未到单额度使用量
			for(Letterofcredit lc:lcList) {
				BigDecimal totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
								
				List<ContractPayment> anList = contractPaymentService.findByLc(lc);
				
				Item setTimes = lc.getSettlementTimes();
				
				//最大到单次数
				int settlementTime = 1;
				
				if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PRO.getId() || 
						setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_FA.getId() ) {
					settlementTime = 1;
				}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPA.getId()||
						setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROFA.getId()) {
					settlementTime = 2;
				}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPAFA.getId()) {
					settlementTime = 3;
				}
				
				List<LcResourceMapping> lsResourceList = lcResourceService.findByLetterofcredit(lc);
				
				settlementTime = settlementTime * lsResourceList.size();
				
				int anCount = 0;
				
				for(ContractPayment an:anList) {
					
					if(an.getPaymentStatus().getId().intValue()!=ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getId()) {
						continue;
					}
					
					if(an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_TT.getId() ||
							an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_CHEQUE.getId()) {
						continue;
					}
					
					anCount = anCount + contractPaymentService.findNumberOfResourceByPayment(an);;
					
					totalBalance = totalBalance.subtract(an.getAmount());
				}
				
				if(anCount >= settlementTime) {
					totalBalance = new BigDecimal("0");
				}
								
				if(totalBalance.compareTo(new BigDecimal("0.01"))>0) {
					BankCreditUsedResponse response = new BankCreditUsedResponse();
					response.setLcNo(lc.getLcReference());
					response.setResourceRef(lcService.findResourceReferenceByLC(lc));
					response.setVesselName(lcService.findVesselNameByLC(lc));
					response.setLcAmount(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
					response.setLcBalance(totalBalance);
					response.setTotalUsage(totalBalance);
					response.setTrUsage(new BigDecimal("0"));
					response.setLcExpriedDate(lc.getActualLCExpiryDate());
					response.setLcType(lc.getLcType().getName());
					response.setSettlementTime(lc.getSettlementTimes().getName());
					result.add(response);
				}
			}
			
			//计算总的TR使用额度
			List<TrustReceipt> activeTRList = trustReceiptService.findByStatusANDLetterOfCreditIssueBank(ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem(), bank );
			
			activeTRList.addAll(trustReceiptService.findByStatusANDLetterOfCreditIssueBank(ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem(), bank ));
			
			for(TrustReceipt tr:activeTRList) {
				BigDecimal trAmount = tr.getAmount().subtract(tr.getSettledAmt()==null?new BigDecimal("0"):tr.getSettledAmt());
				
				boolean hasFlag = false;
				
				for(BankCreditUsedResponse response:result) {
					if(response.getLcNo().equalsIgnoreCase(tr.getLetterOfCredit().getLcReference())) {
						response.setTrUsage(response.getTrUsage().add(trAmount));
						response.setTotalUsage(response.getTotalUsage().add(trAmount));
						hasFlag = true;
						break;
					}
				}
				
				if(!hasFlag) {
					BankCreditUsedResponse response = new BankCreditUsedResponse();
					response.setLcNo(tr.getLetterOfCredit().getLcReference());
					response.setResourceRef(lcService.findResourceReferenceByLC(tr.getLetterOfCredit()));
					response.setLcAmount(tr.getLetterOfCredit().getLcAmount().multiply(tr.getLetterOfCredit().getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
					response.setLcBalance(new BigDecimal("0"));
					response.setTotalUsage(trAmount);
					response.setTrUsage(trAmount);
					response.setLcExpriedDate(tr.getLetterOfCredit().getActualLCExpiryDate());
					response.setLcType(tr.getLetterOfCredit().getLcType().getName());
					response.setSettlementTime(tr.getLetterOfCredit().getSettlementTimes().getName());
					result.add(response);
				}
			}
		
		return result;
	}
	
	
	public void updateLCCredit() {
		List<LcCredit> lcCreditList = lcCreditRepository.findAll();
		
		//按照银行单独计算额度使用量
		for(LcCredit lcCredit:lcCreditList) {
			Company bank = lcCredit.getBank();
			
			BigDecimal totalUsed = new BigDecimal("0");
			BigDecimal ftbUsed = new BigDecimal("0");
			BigDecimal btbUsed = new BigDecimal("0");
			BigDecimal daUsed = new BigDecimal("0");
			BigDecimal dpUsed = new BigDecimal("0");
			BigDecimal wcUsed = new BigDecimal("0");
			BigDecimal usUsed = new BigDecimal("0");
			BigDecimal piUsed = new BigDecimal("0");
			
			//拿到该银行所有使用的LC
			List<Letterofcredit> lcList = lcService.findActiveLCByIssueBank(bank.getId());
			
			//计算单个LC的未到单额度使用量
			for(Letterofcredit lc:lcList) {
				BigDecimal totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
				
				if(lc.getLcType()==null) {
					lc.setLcType(ItemEnum.getInstance().LC_CREDITTYPE_US.getItem());
					lcService.save(lc);
				}
				
				Item lcType = lc.getLcType();
				
				List<ContractPayment> anList = contractPaymentService.findByLc(lc);
				
				Item setTimes = lc.getSettlementTimes();
				
				//最大到单次数
				int settlementTime = 1;
				
				if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PRO.getId() || 
						setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_FA.getId() ) {
					settlementTime = 1;
				}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPA.getId()||
						setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROFA.getId()) {
					settlementTime = 2;
				}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPAFA.getId()) {
					settlementTime = 3;
				}
				
				int anCount = 0;
				
				for(ContractPayment an:anList) {
					
					if(an.getPaymentStatus().getId().intValue()!=ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getId()) {
						continue;
					}
					
					anCount = anCount + 1;
					
					totalBalance = totalBalance.subtract(an.getAmount());
				}
				
				if(anCount >= settlementTime) {
					totalBalance = new BigDecimal("0");
				}
				
				//增加额度使用量
				totalUsed = totalUsed.add(totalBalance);
				
				if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB.getId()) {
					ftbUsed = ftbUsed.add(totalBalance);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId()) {
					btbUsed = btbUsed.add(totalBalance);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DA.getId()) {
					daUsed = daUsed.add(totalBalance);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()) {
					dpUsed = dpUsed.add(totalBalance);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_WC.getId()) {
					wcUsed = wcUsed.add(totalBalance);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_US.getId()) {
					usUsed = usUsed.add(totalBalance);
				}
			}
			
			List<Letterofcredit> pdlcList = lcService.findByStatusAndIssueBank(ItemEnum.getInstance().LC_BANK_APPROVED.getItem(), bank);
			
			//待开证额度
			for(Letterofcredit lc:pdlcList) {
				piUsed = piUsed.add(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
			}
			
			//计算总的TR使用额度
			List<TrustReceipt> activeTRList = trustReceiptService.findByStatusANDLetterOfCreditIssueBank(ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem(), bank);
			
			activeTRList.addAll( trustReceiptService.findByStatusANDLetterOfCreditIssueBank(ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem(), bank));
			
			for(TrustReceipt tr:activeTRList) {
				Item lcType = tr.getLetterOfCredit().getLcType();
				
				BigDecimal trAmount = tr.getAmount().subtract(tr.getSettledAmt()==null?new BigDecimal("0"):tr.getSettledAmt());
				
				totalUsed = totalUsed.add(trAmount);
						
				if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB.getId()) {
					ftbUsed = ftbUsed.add(trAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId()) {
					btbUsed = btbUsed.add(trAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DA.getId()) {
					daUsed = daUsed.add(trAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()) {
					dpUsed = dpUsed.add(trAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_WC.getId()) {
					wcUsed = wcUsed.add(trAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_US.getId()) {
					usUsed = usUsed.add(trAmount);
				}
			}
			
			//计算OCBC无LC使用额度
			List<TrustReceipt> activeNonLCTRList =  trustReceiptService.findByStatusAndLetterOfCreditAndBankAccountBank(ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem(),null, bank);
			
			activeNonLCTRList.addAll( trustReceiptService.findByStatusAndLetterOfCreditAndBankAccountBank(ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem(),null, bank));
			
			
			lcCredit.setTotalUsed(totalUsed);
			lcCredit.setFtbUsed(ftbUsed);
			lcCredit.setBtbUsed(btbUsed);
			lcCredit.setDaUsed(daUsed);
			lcCredit.setDpUsed(dpUsed);
			lcCredit.setWcUsed(wcUsed);
			lcCredit.setUsUsed(usUsed);
			lcCredit.setPendingIssue(piUsed);

			lcCreditRepository.save(lcCredit);
		}
	}
	

}
