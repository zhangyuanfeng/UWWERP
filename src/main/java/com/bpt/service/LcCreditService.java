package com.bpt.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.Company;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LCMerginAdj;
import com.bpt.entity.LcCredit;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.entity.TrustReceipt;
import com.bpt.repository.LcCreditRepository;
import com.bpt.ui.view.finance.creditusage.BankCreditUsedResponse;
import com.bpt.ui.view.finance.creditusage.BnakCreditResponse;
import com.bpt.ui.view.finance.creditusage.LCCreditResponse;
import com.constant.ItemEnum;
import com.vaadin.ui.Label;

@Service
public class LcCreditService {
	
	@Autowired
	private LcCreditRepository lcCreditRepository;
	
	@Autowired
	private LCService lcService;
	
	@Autowired
	private LetterofcreditHistoryService lcAmendService;
	
	@Autowired
	private LCResourceService lcResourceService;
	
	@Autowired
	private ContractresourceService contractresourceService;
	
	@Autowired
	private ContractPaymentService contractPaymentService;
	
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	
	@Autowired
	private ArrivalNoticeService arrivalNoticeService;
	
	@Autowired
	private TrustReceiptService trustReceiptService;
	
	@Autowired
	private LCMerginAdjService lcMerginAdjService;
	
	public LcCredit save(LcCredit lcCredit) {
		return lcCreditRepository.save(lcCredit);
	}
	public List<LcCredit> findAll(){
		return lcCreditRepository.findAll();
	}
	
	public LcCredit findByBank(Company bank) {
		return lcCreditRepository.findByBank(bank);
	}
	
	public List<BnakCreditResponse> findBankCreditResponse(){
		List<LcCredit> lcCreditList = lcCreditRepository.findAll();
		
		List<BnakCreditResponse> result = new Vector();
		
		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
		
		for(LcCredit lcCredit:lcCreditList) {
			BnakCreditResponse response = new BnakCreditResponse();
			
			response.setBank(lcCredit.getBank());
			
			response.setBankName(lcCredit.getBank().getCompanyCode());
			
			if(lcCredit.getTotalCredit()!=null) {
				response.setTotalCredit(decimalFormat.format(lcCredit.getTotalCredit()));
				response.setTotalAva(decimalFormat.format(lcCredit.getTotalCredit().subtract(lcCredit.getTotalUsed())));
			}
			
			response.setTotalUsed(decimalFormat.format(lcCredit.getTotalUsed()));
					
			if(lcCredit.getFtbCredit()!=null) {
				response.setFtbCredit(decimalFormat.format(lcCredit.getFtbCredit()));
				response.setFtbAva(decimalFormat.format(lcCredit.getFtbCredit().subtract(lcCredit.getFtbUsed())));
			}
			
			response.setFtbUsed(decimalFormat.format(lcCredit.getFtbUsed()));
			
			if(lcCredit.getFtbRGLCredit()!=null) {
				response.setFtbRGLCredit(decimalFormat.format(lcCredit.getFtbRGLCredit()));
				response.setFtbRGLAva(decimalFormat.format(lcCredit.getFtbRGLCredit().subtract(lcCredit.getFtbRGLUsed())));
			}
			
			response.setFtbRGLUsed(decimalFormat.format(lcCredit.getFtbRGLUsed()));
			
			if(lcCredit.getFtb3rdCredit()!=null) {
				response.setFtb3rdCredit(decimalFormat.format(lcCredit.getFtb3rdCredit()));
				response.setFtb3rdAva(decimalFormat.format(lcCredit.getFtb3rdCredit().subtract(lcCredit.getFtb3rdUsed())));
			}
			
			response.setFtb3rdUsed(decimalFormat.format(lcCredit.getFtb3rdUsed()));
			
			if(lcCredit.getBtbCredit()!=null) {
				response.setBtbCredit(decimalFormat.format(lcCredit.getBtbCredit()));
				response.setBtbAva(decimalFormat.format(lcCredit.getBtbCredit().subtract(lcCredit.getBtbUsed())));
			}
			
			response.setBtbUsed(decimalFormat.format(lcCredit.getBtbUsed()));
			
			if(lcCredit.getDaCredit()!=null) {
				response.setDaCredit(decimalFormat.format(lcCredit.getDaCredit()));
				response.setDaAva(decimalFormat.format(lcCredit.getDaCredit().subtract(lcCredit.getDaUsed())));
			}
			
			response.setDaUsed(decimalFormat.format(lcCredit.getDaUsed()));
			
			if(lcCredit.getDpCredit()!=null) {
				response.setDpCredit(decimalFormat.format(lcCredit.getDpCredit()));
				response.setDpAva(decimalFormat.format(lcCredit.getDpCredit().subtract(lcCredit.getDpUsed())));
			}
			
			response.setDpUsed(decimalFormat.format(lcCredit.getDpUsed()));
			
			response.setDaUsed(decimalFormat.format(lcCredit.getDaUsed()));
			
			if(lcCredit.getUsCredit()!=null) {
				response.setUsCredit(decimalFormat.format(lcCredit.getUsCredit()));
				response.setUsAva(decimalFormat.format(lcCredit.getUsCredit().subtract(lcCredit.getUsUsed())));
			}
			
			response.setUsUsed(decimalFormat.format(lcCredit.getUsUsed()));
			
			response.setPendingIssue(decimalFormat.format(lcCredit.getPendingIssue()));
			
			response.setWcCredit(decimalFormat.format(lcCredit.getWcCredit()));
			
			response.setMargin(decimalFormat.format(lcCredit.getMargin()));
			
			result.add(response);
		}
	
		
		return result;
	}
	
	public List<LCCreditResponse> findAllBankCredit(){
		List<LcCredit> lcCreditList = lcCreditRepository.findAll();
		
		List<LCCreditResponse> result = new Vector();
		
		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
		
		for(LcCredit lcCredit:lcCreditList) {
			Company bank = lcCredit.getBank();
			
			//Total
			if(lcCredit.getTotalCredit()!=null && lcCredit.getTotalCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();

				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("Total Credit");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_All.getItem());
				total.setTotalCredit(lcCredit.getTotalCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getTotalUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setPendingIssue(lcCredit.getPendingIssue().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				total.setMargin(decimalFormat.format(lcCredit.getMargin()));
				result.add(total);
				
			}else if(lcCredit.getTotalUsed()!=null && lcCredit.getTotalUsed().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("Total Credit");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_All.getItem());
				total.setTotalUtilized(lcCredit.getTotalUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//FTB
			if(lcCredit.getFtbCredit()!=null && lcCredit.getFtbCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_FTB.getItem());
				total.setCreditType("FTB");
				total.setPendingIssue(lcCredit.getFtbPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalCredit(lcCredit.getFtbCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getFtbUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				result.add(total);
			}else if(lcCredit.getFtbUsed()!=null && lcCredit.getFtbUsed().add(lcCredit.getFtbPending()).compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_FTB.getItem());
				total.setCreditType("FTB");
				total.setTotalUtilized(lcCredit.getFtbUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setPendingIssue(lcCredit.getFtbPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//FTB RGL
			if(lcCredit.getFtbRGLCredit()!=null && lcCredit.getFtbRGLCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("FTB RGL");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getItem());
				total.setPendingIssue(lcCredit.getFtbRGLPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalCredit(lcCredit.getFtbRGLCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getFtbRGLUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				result.add(total);
			}else if(lcCredit.getFtbRGLUsed()!=null && lcCredit.getFtbRGLUsed().add(lcCredit.getFtbRGLPending()).compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("FTB RGL");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getItem());
				total.setTotalUtilized(lcCredit.getFtbRGLUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setPendingIssue(lcCredit.getFtbRGLPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//FTB 3rd
			if(lcCredit.getFtb3rdCredit()!=null && lcCredit.getFtb3rdCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("FTB 3rd");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_FTB3RD.getItem());
				total.setPendingIssue(lcCredit.getFtb3rdPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalCredit(lcCredit.getFtb3rdCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getFtb3rdUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				
				result.add(total);
			}else if(lcCredit.getFtb3rdUsed()!=null && lcCredit.getFtb3rdUsed().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("FTB 3rd");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_FTB3RD.getItem());
				total.setPendingIssue(lcCredit.getFtb3rdPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getFtb3rdUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//BTB
			if(lcCredit.getBtbCredit()!=null && lcCredit.getBtbCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("BTB");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_BTB.getItem());
				total.setPendingIssue(lcCredit.getBtbPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalCredit(lcCredit.getBtbCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getBtbUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				result.add(total);
			}else if(lcCredit.getBtbUsed()!=null && lcCredit.getBtbUsed().add(lcCredit.getBtbPending()).compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("BTB");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_BTB.getItem());
				total.setPendingIssue(lcCredit.getBtbPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getBtbUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//DA
			if(lcCredit.getDaCredit()!=null && lcCredit.getDaCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("DA");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_DA.getItem());
				total.setPendingIssue(lcCredit.getDaPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalCredit(lcCredit.getDaCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getDaUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				
				result.add(total);
			}else if(lcCredit.getDaUsed()!=null && lcCredit.getDaUsed().add(lcCredit.getDaPending()).compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("DA");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_DA.getItem());				
				total.setPendingIssue(lcCredit.getDaPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getDaUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//DP
			if(lcCredit.getDpCredit()!=null && lcCredit.getDpCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("DP");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_DP.getItem());
				total.setPendingIssue(lcCredit.getDpPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalCredit(lcCredit.getDpCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getDpUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				
				result.add(total);
			}else if(lcCredit.getDpUsed()!=null && lcCredit.getDpUsed().add(lcCredit.getBtbPending()).compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("DP");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_DP.getItem());
				total.setPendingIssue(lcCredit.getDpPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getDpUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//WC
			if(lcCredit.getWcCredit()!=null && lcCredit.getWcCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("WC");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_WC.getItem());
				total.setTotalCredit(lcCredit.getWcCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getWcCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				
				result.add(total);
			}else if(lcCredit.getWcUsed()!=null && lcCredit.getWcUsed().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("WC");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_WC.getItem());
				total.setTotalUtilized(lcCredit.getWcUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//UnSold
			if(lcCredit.getUsCredit()!=null && lcCredit.getUsCredit().compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("UnSold");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_US.getItem());
				total.setPendingIssue(lcCredit.getUsPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalCredit(lcCredit.getUsCredit().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getUsUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());

				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				result.add(total);
			}else if(lcCredit.getUsUsed()!=null && lcCredit.getUsUsed().add(lcCredit.getUsPending()).compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("UnSold");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_US.getItem());

				total.setPendingIssue(lcCredit.getUsPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getUsUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			//Clean Line
			if(lcCredit.getCleanUsed()!=null && lcCredit.getCleanUsed().add(lcCredit.getCleanPending()).compareTo(new BigDecimal(0))>0) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("Clean line");
				total.setType(ItemEnum.getInstance().LC_CREDITTYPE_CLEANLINE.getItem());

				total.setPendingIssue(lcCredit.getCleanPending().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getCleanUsed().divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				result.add(total);
			}
			
			if(bank.getCompanyCode().equalsIgnoreCase("OCBC")) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("FTB+DP");
				total.setTotalCredit("200");
				total.setPendingIssue(lcCredit.getFtbPending().add(lcCredit.getDpPending()).divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getFtbUsed().add(lcCredit.getDpUsed()).divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				result.add(total);
			}
			
			if(bank.getCompanyCode().equalsIgnoreCase("CREDIT AGRICOLE")) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("DP+UnSold");
				total.setTotalCredit("85");
				total.setPendingIssue(lcCredit.getUsPending().add(lcCredit.getDpPending()).divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getUsUsed().add(lcCredit.getDpUsed()).divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				result.add(total);
			}
			
			if(bank.getCompanyCode().equalsIgnoreCase("BNP")) {
				LCCreditResponse total = new LCCreditResponse();
				total.setBank(bank);
				total.setBankName(bank.getCompanyCode());
				total.setCreditType("DA+DP+CLEAN+FTB RGL");
				total.setTotalCredit("100");
				total.setPendingIssue(lcCredit.getDaPending().add(lcCredit.getDpPending()).add(lcCredit.getCleanPending()).add(lcCredit.getFtb3rdPending()).divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setTotalUtilized(lcCredit.getDaUsed().add(lcCredit.getDpUsed()).add(lcCredit.getCleanUsed()).add(lcCredit.getFtb3rdUsed()).divide(new BigDecimal("1000000"), 1, BigDecimal.ROUND_HALF_UP).toString());
				total.setAvailLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).toString());
				total.setFinalAvaLimit(new BigDecimal(total.getTotalCredit()).subtract(new BigDecimal(total.getTotalUtilized())).subtract(new BigDecimal(total.getPendingIssue())).toString());
				result.add(total);
			}
			
		}
		
		return result;
		
	}
	
	public List<BankCreditUsedResponse> getBankCreditUsage(Company bank,Item lcType){
		List<BankCreditUsedResponse> result = new Vector();
		
		if(lcType!=null) {
			//拿到该银行所有使用的LC
			List<Letterofcredit> lcList = lcService.findActiveLCByIssueBankAndLCType(bank.getId(),lcType.getId());
			
			lcList.addAll(trustReceiptService.findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditLcStatusAndLetterOfCreditLcType( bank , ItemEnum.getInstance().LC_BANK_COMPLETED.getItem(),lcType,ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem(),ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem()));
						
			//计算单个LC的未到单额度使用量
			for(Letterofcredit lc:lcList) {
				BigDecimal totalBalance = new BigDecimal(0);
				BigDecimal orgBalance = new BigDecimal(0);
				BigDecimal lcBalance= new BigDecimal(0);
				
				if(lc.getStatus().getId().intValue()!=  ItemEnum.getInstance().LC_BANK_COMPLETED.getItem().getId()) {
				
					if(lc.getStatus().getId().intValue()== 121 || lc.getStatus().getId().intValue()== 122 ) {
						totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
					}else {
						LetterofcreditHist UnAmendLC = lcAmendService.findByLcAndMaxVersion(lc);
						
						if(UnAmendLC==null) {
							totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
						}else {
							totalBalance = UnAmendLC.getLcAmount().multiply(UnAmendLC.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
						}
					}
					
					orgBalance = totalBalance;
					
					System.out.println("LCReferece:"+lc.getLcReference()+"|TotalBalance:"+totalBalance);
					
					List<ContractPayment> anList = contractPaymentService.findByLc(lc);
					
					Item setTimes = lc.getSettlementTimes();
					
					//最大到单次数
					int settlementTime = 1;
					
					if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PRO.getId() ) {
						settlementTime = 1;
					}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPA.getId()) {
						settlementTime = 2;
					}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPAFA.getId()||
							setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROFA.getId()|| 
							setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_FA.getId()) {
						settlementTime = 3;
					}
					
					int anCount = 0;
					
					for(ContractPayment an:anList) {
						
						if(an.getPaymentStatus().getId().intValue()!=ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getId()) {
							continue;
						}
						
						if(an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_TT.getId() ||
							an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_CHEQUE.getId()||
							an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getId()||
							an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_CHEQUE.getId()) {
							continue;
						}
						
						List<ContractPaymentDetail> paymentDetails = contractPaymentDetailService.findByPayment(an);
						
						for(ContractPaymentDetail paymentDetail:paymentDetails) {
							ContractInvoice invoice = paymentDetail.getContractInvoice();
							
							if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_FINAL.getId()&&anCount<3) {
								anCount = 3;
							}else if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId()&&anCount<2) {
								anCount = 2;
							}else if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()&&anCount<1) {
								anCount = 1;
							}
						}
						
						totalBalance = totalBalance.subtract(an.getAmount());
					}
					
					
					lcBalance = totalBalance;
					

					if(anCount >= settlementTime && !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)") && !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("UOB") && !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS") &&!lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG")) {
						totalBalance = new BigDecimal("0");
						lcBalance = new BigDecimal("0");
					}
					
					//CITIBANK ING LC过期14天不算USEAGE
					if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)") 
						||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BOCSG") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CREDIT AGRICOLE") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING")	
						||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("OCBC") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("RABO")) && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("1209600000")))>0) {
						totalBalance = new BigDecimal("0");
						lcBalance = new BigDecimal("0");
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG") && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("864000000")))>0) {
						totalBalance = new BigDecimal("0");
						lcBalance = new BigDecimal("0");
					}else if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("HSBC SG")|| lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS")) && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("1814400000")))>0) {
						totalBalance = new BigDecimal("0");
						lcBalance = new BigDecimal("0");
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BNP") && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("604800000")))>0) {
						totalBalance = new BigDecimal("0");
						lcBalance = new BigDecimal("0");
					}else if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITIC") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ICBC") 
							||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("MAYBANK (SG)") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SUMITOMO MITSUI"))
							&& (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("2592000000")))>0) {
							totalBalance = new BigDecimal("0");
							lcBalance = new BigDecimal("0");
					}

				}
				
				if(totalBalance.compareTo(new BigDecimal(0))<0) {
					totalBalance = new BigDecimal(0);
				}
				
				List<TrustReceipt> trList = trustReceiptService.findByLetterOfCredit(lc);
				
				Boolean trSetted = false;
				BigDecimal trAmount = new BigDecimal("0");
				Boolean trRemain = false;
							
				BigDecimal lcmargin = new BigDecimal("0");
				for(TrustReceipt tr:trList) {
					if(tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_ACTIVE.getId()||tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getId()) {
						totalBalance = totalBalance.add(tr.getAmount().subtract(tr.getSettledAmt()==null?new BigDecimal("0"):tr.getSettledAmt()));
						trAmount = trAmount.add(tr.getAmount().subtract(tr.getSettledAmt()==null?new BigDecimal("0"):tr.getSettledAmt()));
						trRemain = true;
					}
					
					if(tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_SETTLED.getId()) {
						trSetted = true;
					}
				}
				
				
				if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ICBC")) {
					lcmargin = new BigDecimal("0");
				}else {
					if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ICBC")) {
						lcmargin = new BigDecimal("0");
					}else {
						
						LCMerginAdj lcMerginAdj = lcMerginAdjService.findByLC(lc);
						
						if(lcMerginAdj!=null&&lcMerginAdj.getMargin()!=null) {
							lcmargin = lcMerginAdj.getMargin();
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BOCSG")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("RABO")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG")) {
							lcmargin = totalBalance.multiply(new BigDecimal(0.05));
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
								lcmargin = new BigDecimal("0");
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
								lcmargin = totalBalance;
							}else {
								lcmargin = orgBalance.multiply(new BigDecimal(0.05));
							}
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
								lcmargin = totalBalance;
							}	
						}else if(bank.getCompanyCode().equalsIgnoreCase("UOB")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
								lcmargin = new BigDecimal("0");
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
								lcmargin = totalBalance;
							}else {
								lcmargin = totalBalance.multiply(new BigDecimal(0.05));
							}
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
								lcmargin = totalBalance;
							}
							
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
								lcmargin = new BigDecimal("0");
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
								lcmargin = totalBalance;
							}else {
								lcmargin = totalBalance.multiply(new BigDecimal(0.05));
							}
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted && lcType.getId().intValue() != ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()) {
								lcmargin = totalBalance;
							}
							
						}else if(bank.getCompanyCode().equalsIgnoreCase("KBCSG")) {
							lcmargin = totalBalance.multiply(new BigDecimal(0.05));
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
								lcmargin = totalBalance;
							}
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("OCBC")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
								lcmargin = new BigDecimal("0");
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
								lcmargin = totalBalance;
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getId()||lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()){
								lcmargin = orgBalance.multiply(new BigDecimal(0.1));
							}else {
								lcmargin = orgBalance.multiply(new BigDecimal(0.05));
							}
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
								lcmargin = totalBalance;
							}
							
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BNP")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DA.getId()) {
								lcmargin = orgBalance.multiply(new BigDecimal(0.05));
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB.getId()||
									lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getId()||
									lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB3RD.getId()){
								lcmargin = orgBalance.multiply(new BigDecimal(0.1));
							}
						}else{							
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId()) {
								lcmargin = new BigDecimal("0");
							}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CREDIT AGRICOLE")) {
								lcmargin = totalBalance.multiply(new BigDecimal(0.1));
							}else {
								lcmargin = orgBalance.multiply(new BigDecimal(0.05));
							}
						
							if(lcmargin.compareTo(totalBalance)>0 && trSetted ) {
								lcmargin = totalBalance;
							}
						}
					}
				}
				
				if(totalBalance.compareTo(new BigDecimal("0.01"))>0 && lcType!=null ) {
					BankCreditUsedResponse response = new BankCreditUsedResponse();
					response.setLcNo(lc.getLcReference());
					response.setResourceRef(lcService.findResourceReferenceByLC(lc));
					response.setVesselName(lcService.findVesselNameByLC(lc));
					response.setLcAmount(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
					response.setLcBalance(lcBalance);
					response.setTotalUsage(totalBalance);
					response.setTrUsage(new BigDecimal("0"));
					response.setLcExpriedDate(lc.getActualLCExpiryDate());
					response.setLcType(lc.getLcType().getName());
					response.setSettlementTime(lc.getSettlementTimes().getName());
					response.setMargin(lcmargin);
					response.setTrUsage(trAmount);
					result.add(response);
				}
			}
		
		} else {
			List<Letterofcredit> pdlcList = lcService.findByStatusAndIssueBank(ItemEnum.getInstance().LC_BANK_APPROVED.getItem(), bank);
			
			pdlcList.addAll(lcService.findByStatusAndIssueBank(ItemEnum.getInstance().LC_BANK_Amend.getItem(), bank));
			pdlcList.addAll(lcService.findByStatusAndIssueBank(ItemEnum.getInstance().LC_BANK_SUBMITTED.getItem(), bank));
			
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
				response.setLcType(lc.getLcType()==null?"":lc.getLcType().getName());
				result.add(response);
			}
		}
		return result;
	}
	
	public List<BankCreditUsedResponse> getBankCreditUsage(Company bank){
		List<BankCreditUsedResponse> result = new Vector();
	
		//拿到该银行所有使用的LC
		List<Letterofcredit> 	lcList = lcService.findActiveLCByIssueBankOrderByLCType(bank.getId());
		
		LcCredit lcCredit = lcCreditRepository.findByBank(bank);
		
		lcList.addAll(trustReceiptService.findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditLcStatus(bank,ItemEnum.getInstance().LC_BANK_COMPLETED.getItem(),ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem(),ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem()));

		//计算单个LC的未到单额度使用量
			for(Letterofcredit lc:lcList) {
				
				BigDecimal totalBalance = new BigDecimal(0);
				BigDecimal orgBalance = new BigDecimal(0);
				BigDecimal lcBalance= new BigDecimal(0);
				
				if(lc.getStatus().getId().intValue()!=  ItemEnum.getInstance().LC_BANK_COMPLETED.getItem().getId()) {
					
					//Issue LC 按照当前金额，Amend LC 确认前按照原金额
					if(lc.getStatus().getId().intValue()== 121 || lc.getStatus().getId().intValue()== 122 ) {
						totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
					}else {
						LetterofcreditHist UnAmendLC = lcAmendService.findByLcAndMaxVersion(lc);					
						if(UnAmendLC==null) {
							totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
						}else {
							totalBalance = UnAmendLC.getLcAmount().multiply(UnAmendLC.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
						}
					}
					
					orgBalance = totalBalance;
								
					List<ContractPayment> anList = contractPaymentService.findByLc(lc);
					
					Item setTimes = lc.getSettlementTimes();
					
					//最大到单次数
					int settlementTime = 1;
					
					if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PRO.getId() ) {
						settlementTime = 1;
					}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPA.getId()) {
						settlementTime = 2;
					}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPAFA.getId()||
						setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROFA.getId()|| 
						setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_FA.getId()) {
						settlementTime = 3;
					}
									
					int anCount = 0;
					
					for(ContractPayment an:anList) {
						
						if(an.getPaymentStatus().getId().intValue()!=ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getId()) {
							continue;
						}
						
						if(an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_TT.getId() ||
								an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_CHEQUE.getId()||
										an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getId()||
										an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_CHEQUE.getId()) {
							continue;
						}
						
						List<ContractPaymentDetail> paymentDetails = contractPaymentDetailService.findByPayment(an);
						
						for(ContractPaymentDetail paymentDetail:paymentDetails) {
							ContractInvoice invoice = paymentDetail.getContractInvoice();
							
							if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_FINAL.getId()&&anCount<3) {
								anCount = 3;
							}else if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId()&&anCount<2) {
								anCount = 2;
							}else if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()&&anCount<1) {
								anCount = 1;
							}
						}
						
						totalBalance = totalBalance.subtract(an.getAmount());
					}
						
						lcBalance = totalBalance;
						
						if(anCount >= settlementTime && !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)")&& !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("UOB") && !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS") &&!lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG")) {
							totalBalance = new BigDecimal("0");
							lcBalance = new BigDecimal("0");
						}
						
						//CITIBANK ING LC过期14天不算USEAGE
						if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)")
							||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BOCSG") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CREDIT AGRICOLE") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING")	
							||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("OCBC") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("RABO")) && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("1209600000")))>0) {
							totalBalance = new BigDecimal("0");
							lcBalance = new BigDecimal("0");
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG") && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("864000000")))>0) {
							totalBalance = new BigDecimal("0");
							lcBalance = new BigDecimal("0");
						}else if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("HSBC SG") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS") ) && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("1814400000")))>0) {
							totalBalance = new BigDecimal("0");
							lcBalance = new BigDecimal("0");
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BNP") && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("604800000")))>0) {
							totalBalance = new BigDecimal("0");
							lcBalance = new BigDecimal("0");
						}else if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITIC") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ICBC") 
								||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("MAYBANK (SG)") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SUMITOMO MITSUI"))
								&& (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("2592000000")))>0) {
								totalBalance = new BigDecimal("0");
								lcBalance = new BigDecimal("0");
						}
					}
				
				if(totalBalance.compareTo(new BigDecimal(0))<0) {
					totalBalance = new BigDecimal(0);
				}
				
				List<TrustReceipt> trList = trustReceiptService.findByLetterOfCredit(lc);
				
				Boolean trSetted = false;
				BigDecimal trAmount = new BigDecimal("0");
				Boolean trRemain = false;
				
				for(TrustReceipt tr:trList) {
					if(tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_ACTIVE.getId()||tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getId()) {
						totalBalance = totalBalance.add(tr.getAmount().subtract(tr.getSettledAmt()==null?new BigDecimal("0"):tr.getSettledAmt()));
						trAmount = trAmount.add(tr.getAmount().subtract(tr.getSettledAmt()==null?new BigDecimal("0"):tr.getSettledAmt()));
						trRemain = true;
					}
					
					if(tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_SETTLED.getId()) {
						trSetted = true;
					}
				}
						
				BigDecimal lcmargin = new BigDecimal("0");
				
				Item lcType = lc.getLcType();
				
				if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ICBC")) {
					lcmargin = new BigDecimal("0");
				}else {
					if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ICBC")) {
						lcmargin = new BigDecimal("0");
					}else {
						
						LCMerginAdj lcMerginAdj = lcMerginAdjService.findByLC(lc);
						
						if(lcMerginAdj!=null&&lcMerginAdj.getMargin()!=null) {
							lcmargin = lcMerginAdj.getMargin();
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BOCSG")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("RABO")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG")) {
							lcmargin = totalBalance.multiply(new BigDecimal(0.05));
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
								lcmargin = new BigDecimal("0");
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
								lcmargin = totalBalance;
							}else {
								lcmargin = orgBalance.multiply(new BigDecimal(0.05));
							}
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
								lcmargin = totalBalance;
							}	
						}else if(bank.getCompanyCode().equalsIgnoreCase("UOB")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
								lcmargin = new BigDecimal("0");
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
								lcmargin = totalBalance;
							}else {
								lcmargin = totalBalance.multiply(new BigDecimal(0.05));
							}
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
								lcmargin = totalBalance;
							}
							
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
								lcmargin = new BigDecimal("0");
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
								lcmargin = totalBalance;
							}else {
								lcmargin = totalBalance.multiply(new BigDecimal(0.05));
							}
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted && lcType.getId().intValue() != ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()) {
								lcmargin = totalBalance;
							}
							
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("OCBC")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
								lcmargin = new BigDecimal("0");
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
								lcmargin = totalBalance;
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getId()||lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()){
								lcmargin = orgBalance.multiply(new BigDecimal(0.1));
							}else {
								lcmargin = orgBalance.multiply(new BigDecimal(0.05));
							}
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
								lcmargin = totalBalance;
							}
							
						}else if(bank.getCompanyCode().equalsIgnoreCase("KBCSG")) {
							lcmargin = totalBalance.multiply(new BigDecimal(0.05));
							
							if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
								lcmargin = totalBalance;
							}
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BNP")) {
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DA.getId()) {
								lcmargin = orgBalance.multiply(new BigDecimal(0.05));
							}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB.getId()||
									lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getId()||
									lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB3RD.getId()){
								lcmargin = orgBalance.multiply(new BigDecimal(0.1));
							}
						}else{							
							if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId()) {
								lcmargin = new BigDecimal("0");
							}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CREDIT AGRICOLE")) {
								lcmargin = totalBalance.multiply(new BigDecimal(0.1));
							}else {
								lcmargin = orgBalance.multiply(new BigDecimal(0.05));
							}
						
							if(lcmargin.compareTo(totalBalance)>0 && trSetted ) {
								lcmargin = totalBalance;
							}
						}
					}
				}
								
				if(totalBalance.compareTo(new BigDecimal("0.01"))>0 && lcType!=null) {
					BankCreditUsedResponse response = new BankCreditUsedResponse();
					response.setLcNo(lc.getLcReference());
					response.setResourceRef(lcService.findResourceReferenceByLC(lc));
					response.setVesselName(lcService.findVesselNameByLC(lc));
					response.setLcAmount(lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP));
					response.setLcBalance(lcBalance);
					response.setTotalUsage(totalBalance);
					response.setTrUsage(new BigDecimal("0"));
					response.setLcExpriedDate(lc.getActualLCExpiryDate());
					response.setLcType(lc.getLcType().getName());
					response.setSettlementTime(lc.getSettlementTimes().getName());
					response.setMargin(lcmargin);
					response.setTrUsage(trAmount);
					result.add(response);
				}
			}
			

			//增加WC的Margin记录
			//if(lcCredit.getWcCredit()!=null && lcCredit.getWcCredit().compareTo(new BigDecimal(0))>0) {
				
				LCMerginAdj lcMerginAdj = lcMerginAdjService.findByWcBank(bank);
				
				BankCreditUsedResponse response = new BankCreditUsedResponse();
				response.setLcType("Over Margin");
				response.setLcBalance(new BigDecimal("0"));
				response.setLcAmount(new BigDecimal("0"));
				response.setTotalUsage(new BigDecimal("0"));
				response.setTrUsage(new BigDecimal("0"));
				response.setMargin(lcMerginAdj!=null?lcMerginAdj.getMargin():new BigDecimal("0"));
				
				result.add(response);
			//}
			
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
			BigDecimal ftbrglUsed = new BigDecimal("0");
			BigDecimal ftb3rdUsed = new BigDecimal("0");
			BigDecimal cleanLineUsed = new BigDecimal("0");
			
			BigDecimal margin = new BigDecimal("0");
			
			//拿到该银行所有使用的LC
			List<Letterofcredit> lcList = lcService.findActiveLCByIssueBank(bank.getId());
			
			lcList.addAll(trustReceiptService.findLetterofcreditByStatusAndLetterOfCreditIssueBankAndLetterOfCreditLcStatus( bank , ItemEnum.getInstance().LC_BANK_COMPLETED.getItem(),ItemEnum.getInstance().TR_STATUS_ACTIVE.getItem(),ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem()));

			//计算单个LC的未到单额度使用量
			for(Letterofcredit lc:lcList) {
				
				BigDecimal totalBalance = new BigDecimal(0);
				
				BigDecimal orgBalance = new BigDecimal(0);
				
				Item lcType = lc.getLcType();
				
				//Issue LC 按照当前金额，Amend LC 确认前按照原金额
				if(lc.getStatus().getId().intValue()!=  ItemEnum.getInstance().LC_BANK_COMPLETED.getItem().getId()) {
				
					if(lc.getStatus().getId().intValue()== 121 || lc.getStatus().getId().intValue()== 122 ) {
						totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
					}else {
						LetterofcreditHist UnAmendLC = lcAmendService.findByLcAndMaxVersion(lc);					
						if(UnAmendLC==null) {
							totalBalance = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
						}else {
							totalBalance = UnAmendLC.getLcAmount().multiply(UnAmendLC.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
						}
					}
					
					orgBalance = totalBalance;
					
					if(lc.getLcType()==null) {
						lc.setLcType(ItemEnum.getInstance().LC_CREDITTYPE_US.getItem());
						lcService.save(lc);
					}
							
					List<ContractPayment> anList = contractPaymentService.findByLc(lc);
					
					Item setTimes = lc.getSettlementTimes();
					
					//最大到单次数
					int settlementTime = 1;
					
					if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PRO.getId() ) {
						settlementTime = 1;
					}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPA.getId()) {
						settlementTime = 2;
					}else if(setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROPAFA.getId()||
							setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_PROFA.getId()|| 
							setTimes.getId().intValue()==ItemEnum.getInstance().LC_SETTIME_FA.getId()) {
						settlementTime = 3;
					}
					
					int anCount = 0;
					
					for(ContractPayment an:anList) {
						
						if(an.getPaymentStatus().getId().intValue()!=ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getId()) {
							continue;
						}
						
						if(an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_TT.getId() ||
							an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().PAYMENT_TERM_CHEQUE.getId()||
							an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getId()||
							an.getPaymentTerm().getId().intValue()==ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_CHEQUE.getId()) {
							continue;
						}
						
						List<ContractPaymentDetail> paymentDetails = contractPaymentDetailService.findByPayment(an);
						
						for(ContractPaymentDetail paymentDetail:paymentDetails) {
							ContractInvoice invoice = paymentDetail.getContractInvoice();
							
							if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_FINAL.getId()&&anCount<3) {
								anCount = 3;
							}else if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId()&&anCount<2) {
								anCount = 2;
							}else if(invoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()&&anCount<1) {
								anCount = 1;
							}
						}
	
						totalBalance = totalBalance.subtract(an.getAmount());
					}
									
					if(anCount >= settlementTime && !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)") && !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("UOB") && !lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS") &&!lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG")) {
						totalBalance = new BigDecimal("0");
					}
					
					//CITIBANK ING LC过期14天不算USEAGE
					if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)")
						||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BOCSG") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CREDIT AGRICOLE") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING")	
						||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("OCBC") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("RABO")) && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("1209600000")))>0) {
						totalBalance = new BigDecimal("0");
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG") && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("864000000")))>0) {
						totalBalance = new BigDecimal("0");
					}else if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("HSBC SG")|| lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS")) && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("1814400000")))>0) {
						totalBalance = new BigDecimal("0");
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BNP") && (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("604800000")))>0) {
						totalBalance = new BigDecimal("0");
					}else if((lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITIC") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ICBC") 
							||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("MAYBANK (SG)") || lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SUMITOMO MITSUI"))
							&& (new BigDecimal((new Date()).getTime()-lc.getActualLCExpiryDate().getTime()).compareTo(new BigDecimal("2592000000")))>0) {
							totalBalance = new BigDecimal("0");
					}
				
				}else {
					totalBalance = new BigDecimal(0);
				}
				
				if(totalBalance.compareTo(new BigDecimal(0))<0) {
					totalBalance = new BigDecimal(0);
				}
				
				List<TrustReceipt> trList = trustReceiptService.findByLetterOfCredit(lc);
				
				Boolean trSetted = false;	
				
				for(TrustReceipt tr:trList) {
					if(tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_ACTIVE.getId()||tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getId()) {
						totalBalance = totalBalance.add(tr.getAmount().subtract(tr.getSettledAmt()==null?new BigDecimal("0"):tr.getSettledAmt()));
					}
					
					if(tr.getStatus().getId().intValue()==ItemEnum.getInstance().TR_STATUS_SETTLED.getId()) {
						trSetted = true;
					}
				}
				
				BigDecimal lcmargin = new BigDecimal("0");
				
				if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CITI BANK (SG)")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ICBC")) {
					lcmargin = new BigDecimal("0");
				}else {
					
					LCMerginAdj lcMerginAdj = lcMerginAdjService.findByLC(lc);
					
					if(lcMerginAdj!=null&&lcMerginAdj.getMargin()!=null) {
						lcmargin = lcMerginAdj.getMargin();
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BOCSG")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("RABO")||lc.getIssueBank().getCompanyCode().equalsIgnoreCase("SPDBSGSG")) {
						lcmargin = totalBalance.multiply(new BigDecimal(0.05));
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("DBS")) {
						if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
							lcmargin = new BigDecimal("0");
						}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
							lcmargin = totalBalance;
						}else {
							lcmargin = orgBalance.multiply(new BigDecimal(0.05));
						}
						
						if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
							lcmargin = totalBalance;
						}	
					}else if(bank.getCompanyCode().equalsIgnoreCase("UOB")) {
						if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
							lcmargin = new BigDecimal("0");
						}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
							lcmargin = totalBalance;
						}else {
							lcmargin = totalBalance.multiply(new BigDecimal(0.05));
						}
						
						if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
							lcmargin = totalBalance;
						}
						
					}else if(bank.getCompanyCode().equalsIgnoreCase("KBCSG")) {
						lcmargin = totalBalance.multiply(new BigDecimal(0.05));
						
						if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
							lcmargin = totalBalance;
						}
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING")) {
						if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
							lcmargin = new BigDecimal("0");
						}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
							lcmargin = totalBalance;
						}else {
							lcmargin = totalBalance.multiply(new BigDecimal(0.05));
						}
						
						if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
							lcmargin = totalBalance;
						}
						
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("OCBC")) {
						if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && !trSetted) {
							lcmargin = new BigDecimal("0");
						}if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId() && trSetted) {
							lcmargin = totalBalance;
						}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getId()||lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()){
							lcmargin = orgBalance.multiply(new BigDecimal(0.1));
						}else {
							lcmargin = orgBalance.multiply(new BigDecimal(0.05));
						}
						
						if(lcmargin.compareTo(totalBalance)>0 && trSetted) {
							lcmargin = totalBalance;
						}
						
					}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("BNP")) {
						if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DA.getId()) {
							lcmargin = orgBalance.multiply(new BigDecimal(0.05));
						}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB.getId()||
								lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getId()||
								lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB3RD.getId()){
							lcmargin = orgBalance.multiply(new BigDecimal(0.1));
						}
					}else{							
						if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId()) {
							lcmargin = new BigDecimal("0");
						}else if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("CREDIT AGRICOLE")) {
							lcmargin = totalBalance.multiply(new BigDecimal(0.1));
						}else {
							lcmargin = orgBalance.multiply(new BigDecimal(0.05));
						}
					
						if(lcmargin.compareTo(totalBalance)>0 && trSetted ) {
							lcmargin = totalBalance;
						}
					}
				}
				
			
				if(totalBalance.compareTo(new BigDecimal("0.01"))>0 && lcType!=null) {
					//增加额度使用量
					totalUsed = totalUsed.add(totalBalance);
				
					margin = margin.add(lcmargin);	
					
					if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB.getId()) {
						ftbUsed = ftbUsed.add(totalBalance);
					}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId()) {
						btbUsed = btbUsed.add(totalBalance);
					}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DA.getId()) {
						daUsed = daUsed.add(totalBalance);
					}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()) {
						if(lc.getIssueBank().getCompanyCode().equalsIgnoreCase("ING")) {
							dpUsed = dpUsed.add(totalBalance.multiply(new BigDecimal(0.95)).setScale(2,BigDecimal.ROUND_HALF_UP));
						}else{
							dpUsed = dpUsed.add(totalBalance);
						}
					}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_WC.getId()) {
						wcUsed = wcUsed.add(totalBalance);
					}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_US.getId()) {
						usUsed = usUsed.add(totalBalance);
					}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getId()) {
						ftbrglUsed = ftbrglUsed.add(totalBalance);
					}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB3RD.getId()) {
						ftb3rdUsed = ftb3rdUsed.add(totalBalance);
					}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_CLEANLINE.getId()) {
						cleanLineUsed = cleanLineUsed.add(totalBalance);
					}
				}
				
				System.out.println("Bank:"+bank.getCompanyCode()+"LC:"+lc.getLcReference()+"Margin:"+lcmargin);
			}
			
			LCMerginAdj lcMerginAdj = lcMerginAdjService.findByWcBank(bank);
			
			if(lcMerginAdj!=null && lcMerginAdj.getMargin()!=null) {
				margin = margin.add(lcMerginAdj.getMargin());	
			}
			
			List<Letterofcredit> pdlcList = lcService.findByStatusAndIssueBank(ItemEnum.getInstance().LC_BANK_APPROVED.getItem(), bank);
			
			pdlcList.addAll(lcService.findByStatusAndIssueBank(ItemEnum.getInstance().LC_BANK_SUBMITTED.getItem(), bank));
			 
			pdlcList.addAll(lcService.findByStatusAndIssueBank(ItemEnum.getInstance().LC_BANK_Amend.getItem(), bank));
			
			BigDecimal ftbPending = new BigDecimal("0");
			BigDecimal btbPending = new BigDecimal("0");
			BigDecimal daPending = new BigDecimal("0");
			BigDecimal dpPending = new BigDecimal("0");
			BigDecimal usPending = new BigDecimal("0");
			BigDecimal ftbrglPending = new BigDecimal("0");
			BigDecimal ftb3rdPending = new BigDecimal("0");
			BigDecimal cleanLinePending = new BigDecimal("0");
			
			//待开证额度
			for(Letterofcredit lc:pdlcList) {
				BigDecimal piAmount = lc.getLcAmount().multiply(lc.getPositiveTolerance().add(new BigDecimal("100"))).divide(new BigDecimal("100"), 2,BigDecimal.ROUND_HALF_UP);
				piUsed = piUsed.add(piAmount);
				Item lcType = lc.getLcType();
				
				if(lcType == null) {
					break;
				}
				
				if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB.getId()) {
					ftbPending = ftbPending.add(piAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_BTB.getId()) {
					btbPending = btbPending.add(piAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DA.getId()) {
					daPending = btbPending.add(piAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_DP.getId()) {
					dpPending = btbPending.add(piAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_US.getId()) {
					usPending = btbPending.add(piAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getId()) {
					ftbrglPending = btbPending.add(piAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_FTB3RD.getId()) {
					ftb3rdPending = btbPending.add(piAmount);
				}else if(lcType.getId().intValue() == ItemEnum.getInstance().LC_CREDITTYPE_CLEANLINE.getId()) {
					cleanLinePending = cleanLinePending.add(piAmount);
				}
			}
			
			//增加WC使用
			totalUsed = totalUsed.add(lcCredit.getWcCredit());
				
			lcCredit.setTotalUsed(totalUsed);
			lcCredit.setFtbUsed(ftbUsed);
			lcCredit.setBtbUsed(btbUsed);
			lcCredit.setDaUsed(daUsed);
			lcCredit.setDpUsed(dpUsed);
			lcCredit.setWcUsed(wcUsed);
			lcCredit.setUsUsed(usUsed);
			lcCredit.setPendingIssue(piUsed);
			lcCredit.setMargin(margin);
			lcCredit.setFtb3rdUsed(ftb3rdUsed);
			lcCredit.setFtbRGLUsed(ftbrglUsed);
			lcCredit.setFtbPending(ftbPending);
			lcCredit.setBtbPending(btbPending);
			lcCredit.setDpPending(dpPending);
			lcCredit.setDaPending(daPending);
			lcCredit.setUsPending(usPending);
			lcCredit.setFtb3rdPending(ftb3rdPending);
			lcCredit.setFtbRGLPending(ftbrglPending);
			lcCredit.setCleanUsed(cleanLineUsed);
			lcCredit.setCleanPending(cleanLinePending);

			lcCreditRepository.save(lcCredit);
		}
	}
	

}
