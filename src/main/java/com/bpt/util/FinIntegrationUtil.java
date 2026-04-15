package com.bpt.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.FinIntegrationInvOppositeAccountCode;
import com.bpt.entity.InvPostingEntry;
import com.bpt.entity.Item;
import com.bpt.entity.TrustReceipt;
import com.bpt.fin.integration.exception.FinIntegrationBankAccountNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationDescriptionNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationDocTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationExceptionNoPaymentTerm;
import com.bpt.fin.integration.exception.FinIntegrationInvTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationOppositeAccountCodeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationResourceRefNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationTRNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationVesselNotDefinedException;
import com.bpt.service.BankAccountService;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.FinIntegrationInvOppositeAccountCodeService;
import com.constant.CompanyEnum;
import com.constant.ItemEnum;

public class FinIntegrationUtil {
	private static String EXCLUSIVE_WILDCART = "*";
	
//	@Autowired
//	private static CommodityService commodityService;

	public static String getPayRecDocType(ContractInvoice ci , ContractCost cc){
		
		String ret = null;
		if(cc.getContract().getRoleId().getId() == ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()){
			if(ci.getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_ADVANCE.getId()){
				ret = "ADR";
			}else{
				ret = "R";
			}
		}else if(cc.getContract().getRoleId().getId() == ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getId()){
			if(ci.getDetail()!=null && ci.getDetail().contains("PortCharge Retrun")) {
				ret = "R";
			}else if(ci.getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_ADVANCE.getId()){
				ret = "ADP";
			}else{
				ret = "P";
			}
		}
		return ret;
		
	}
	
	public static String getPayRecAccount(ContractPayment cp,TrustReceipt tr) throws FinIntegrationTRNotDefinedException,FinIntegrationBankAccountNotDefinedException,FinIntegrationDocTypeNotDefinedException, FinIntegrationInvTypeNotDefinedException, FinIntegrationExceptionNoPaymentTerm{
		String ret = "";

		if(cp.getPayRole().getId().intValue() == ItemEnum.getInstance().PAYMENT_ROLE_AR.getId()) {
			ret = "120105";
		}else { // AP - the account is fixed at 220105
			ret = "220105";
		}
		return ret;
	}
	
	public static String getPayRecOppositeAccount(ContractPayment cp, ContractInvoice ci) throws FinIntegrationTRNotDefinedException,FinIntegrationBankAccountNotDefinedException,FinIntegrationDocTypeNotDefinedException, FinIntegrationInvTypeNotDefinedException, FinIntegrationExceptionNoPaymentTerm{
		String ret = "";
		//payment term is not defined. mostly from credit/debit note
		if(cp.getPaymentTerm() == null){
			throw new FinIntegrationExceptionNoPaymentTerm();
		}
		//opposite account is the bank account in ufida
		if(cp.getBankAccount()==null||cp.getBankAccount().getUfidaAccountCode()==null){
			throw new FinIntegrationBankAccountNotDefinedException();
		}
		//import
//		if(cp.getPaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TT.getId()
//				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()){
//	
//			//TODO : TR Bank acount is duplicated into Contract Payment Table. Should remove bank account related info in TR table
//			
//			
//			ret = cp.getBankAccount().getUfidaAccountCode();
//		}
//		//export
//		if(cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_DISCOUNTED.getId()
//				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_AT_SIGHT.getId()
//				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_90_DAYS_AFTER_SIGHT.getId()
//				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_180_DAYS_AFTER_SIGHT.getId()
//				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_TT.getId()){
//			ret = cp.getBankAccount().getUfidaAccountCode();
//		}
		
		if(ci.getDetail()!=null && ci.getDetail().contains("PortCharge Retrun")) {
			return "610102";
		}
		
		ret = cp.getBankAccount().getUfidaAccountCode();
		return ret;
	}
	
	public static String getPayRecOppositeAccount(ContractPayment cp) throws FinIntegrationTRNotDefinedException,FinIntegrationBankAccountNotDefinedException,FinIntegrationDocTypeNotDefinedException, FinIntegrationInvTypeNotDefinedException, FinIntegrationExceptionNoPaymentTerm{
		String ret = "";
		//payment term is not defined. mostly from credit/debit note
		if(cp.getPaymentTerm() == null){
			throw new FinIntegrationExceptionNoPaymentTerm();
		}
		//opposite account is the bank account in ufida
		if(cp.getBankAccount()==null||cp.getBankAccount().getUfidaAccountCode()==null){
			throw new FinIntegrationBankAccountNotDefinedException();
		}
	
		ret = cp.getBankAccount().getUfidaAccountCode();
		return ret;
	}
	
	public static String getTRPayRecOppositeAccount(ContractPayment cp, Company defaultIntLe , BankAccountService repoSvc ) throws FinIntegrationTRNotDefinedException,FinIntegrationBankAccountNotDefinedException,FinIntegrationDocTypeNotDefinedException, FinIntegrationInvTypeNotDefinedException, FinIntegrationExceptionNoPaymentTerm{
		// Current System Design - > Only allow same bank / Same Currency TR Settlement
		cp.getBankAccount().getBank();
		cp.getBankAccount().getAccountCcyType();
		
		BankAccount ba = repoSvc.findByCompanyAndBankAndAccountTypeAndAccountCcyType(defaultIntLe, cp.getBankAccount().getBank(),ItemEnum.getInstance().ACCOUNT_TYPE_CURRENT.getItem(),cp.getBankAccount().getAccountCcyType());
		
		
		
		return ba.getUfidaAccountCode();
	} 
	
	
	public static String getArApAccount(String docType, String invType) throws FinIntegrationDocTypeNotDefinedException, FinIntegrationInvTypeNotDefinedException{
		String ret = null;
		String prefix = null;
		String appendix = null;
		if(docType.equalsIgnoreCase("AR")){
			prefix = "120";
		}else if(docType.equalsIgnoreCase("AP")){
			prefix = "220";
		}else{
			throw new FinIntegrationDocTypeNotDefinedException();
		}
		
		switch(invType){
//		case "Advance Invoice" :
//			appendix = "103";
//			break;
//		case "Provision Invoice" :
//			appendix = "103";
//			break;
//		case "Adjustment Invoice" :
//			appendix = "104";
//			break;
//		case "Final Invoice":
//			appendix = "105";
//			break;
//		default :
//				throw new FinIntegrationInvTypeNotDefinedException();
//		}
		
		
		case "Advance Invoice" :
			appendix = "103";
			break;
		case "Provisional Invoice" :
			appendix = "103";
			break;
		case "2nd Prov Invoice" :
			appendix = "103";
			break;
		case "Commercial Invoice" :
			appendix = "103";
			break;
		case "Adjustment Invoice" :
			appendix = "104";
			break;
		case "Freight Adjustment" :
			appendix = "104";
			break;
			
		case "Final Invoice" :
			appendix = "105";
			break;
		case "Debit Note" :
			appendix = "105";
			break;
		case "Credit Note" :
			appendix = "105";
			break;	
		case "Demurrage":
			appendix = "105";
			break;	
		case "Despatch" :
			appendix = "105";
			break;	
		case "Freight" :
			appendix = "105";
			break;	
		case "Freight Prov Inv" :
			appendix = "105";
			break;	
		case "Freight Final Inv" :
			appendix = "105";
			break;
		default :
				throw new FinIntegrationInvTypeNotDefinedException();
		}
		
		ret = prefix+appendix;
		return ret;
	}
	
	public static String getDescription (InvPostingEntry d,ContractCost cc)//(String docType,Integer roleId, String resourceRef,String invType, String vessel) 
			throws FinIntegrationVesselNotDefinedException, 
			FinIntegrationResourceRefNotDefinedException, 
			FinIntegrationInvTypeNotDefinedException{
		String docType = d.getDocType();
		Integer roleId = d.getRoleId();  
		String invType = d.getInvType();
		String vessel = d.getVessel();
		Integer companyId = d.getCompanyId();
		String resourceRef = d.getResourceNo();
		Item costType = cc.getCostType();
		//first 2 components are fixed - Resource Ref + Vessel
		if (vessel == null || vessel.isEmpty()){
			vessel = " ";
			//throw new FinIntegrationVesselNotDefinedException();
		}
		if(resourceRef == null || resourceRef.isEmpty()){
			resourceRef = " ";
//			throw new FinIntegrationResourceRefNotDefinedException();
		}
		
		//generate Appendix A or Appendix B
		String appendixA = null;
		if(roleId==1){
			appendixA = "Imp";
		}else if(roleId ==2){
			appendixA = "Exp";
		}

		String appendixB = "";
		switch(invType){
		case "Provisional Invoice" :
			appendixB = "Prov Inv";
			break;
		case "Adjustment Invoice" :
			appendixB = "PA Inv";
			break;
		case "Final Invoice":
			appendixB = "Final Inv";
			break;
			
		default :
				//throw new FinIntegrationInvTypeNotDefinedException();
			appendixB = invType;
			break;
		}
		
		//Inv, Debit, Credit Note
		if(invType.equals(ItemEnum.getInstance().INV_TYPE_CREDIT_NOTE.getName()) || 
				invType.equals(ItemEnum.getInstance().INV_TYPE_DEBIT_NOTE.getName())){
			
			if(companyId == CompanyEnum.getInstance().COMMERCIAL_TRADER_VALE.getId()){
				//blank out appendix A
				appendixA = "";
				if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_QUALITY_ADJUSTMENT.getId()){
					appendixB = "Quality Adj";
				}else if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_PRICE_ADJUSTMENT.getId()){
					appendixB = "Price Adj";
				}else if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT_ADJUSTMENT.getId()){
					appendixB = "Freight Adj";
				}else if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT_DIFFERENTIAL.getId()){
					appendixB = "Freight Differential";
				}else if (costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT_REBATE.getId()){
					appendixB = "Freight Rebate";
				}
				
			}else{ // overwrite componentb 
				if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_DEMURRAGE.getId()){
					appendixB = "Dem";
				}else if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_DESPATCH.getId()){
					appendixB = "Des";
				}else if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT_DIFFERENTIAL.getId()){
					appendixB = "Freight Differential";
				}else if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_INSURANCE.getId()) {
					appendixA = "";
					appendixB = "Insurance fee";
				}else if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_INSPECTION_FEE.getId()) {
					appendixA = "";
					appendixB = "Inspection fee";
				}
			}		
			
			
			
			return  resourceRef+"-"+vessel+": "+appendixA+(appendixA.isEmpty()?"":" ")+appendixB;
		}
		
		// shipping invoice
		if(isShippingInv(d.getInvType())){
			//LC : clear appendixA  TT : TT
			if(cc.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_LC.getId()){
				appendixA = "";
			}else if(cc.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getId()){
				appendixA = "TT";
			}
			
			// construct appendixB
			if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT.getId()){
				appendixB = "Ini Freight Inv";
			}else if (costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT_BALANCE.getId()){
				appendixB = "Bal Freight Inv";
			}else if (costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT_INITIAL_REVISED.getId()){
				appendixB = "Rev Ini Freight Inv";
			}else if(d.getInvType().equalsIgnoreCase("")) {
				appendixB = "Freight Final Inv";
			}
			return  resourceRef+"-"+vessel+": "+appendixA+(appendixA.isEmpty()?"":" ")+appendixB;
		}
		
		String ret = resourceRef+"-"+vessel+": "+appendixA+" "+appendixB;
		
		return ret;
	}
	
	private static boolean isShippingInv(String invType){
		boolean ret =  false;
		
		if(invType.toUpperCase().contains("FREIGHT")){
			ret = true;
		}
		return ret ;
	}
	
	public static String getPayRecDescription(ContractPayment cp,Integer roleId, String resourceRef,String invType, String vessel, ContractInvoice ci) 
			throws FinIntegrationVesselNotDefinedException, 
			FinIntegrationResourceRefNotDefinedException, 
			FinIntegrationInvTypeNotDefinedException, 
			FinIntegrationDocTypeNotDefinedException,
			FinIntegrationDescriptionNotDefinedException{
		
		String docType = cp.getPayRole().getName();
		
		if (vessel == null || vessel.isEmpty()){
			vessel = "";
			//throw new FinIntegrationVesselNotDefinedException();
		}
		
		if(resourceRef == null || resourceRef.isEmpty()){
			resourceRef ="";
			//throw new FinIntegrationResourceRefNotDefinedException();
		}

		if(cp.getFinacePaymentTerm()==null) {
			cp.setFinacePaymentTerm(cp.getPaymentTerm());
		}
		
		//Receive
		if(docType.equals(ItemEnum.getInstance().PAYMENT_ROLE_AR.getName())){

			//PortCharge Return
			if(ci.getDetail()!=null && ci.getDetail().contains("PortCharge Retrun")) {
				return resourceRef+"-"+vessel+":"+"Port Charge Rebate";
			}
			
			//import/export TT
			if(cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TT.getId() 
					|| cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_TT.getId()){
				return resourceRef+"-"+vessel+":"+"Pymt Recd";
			}
			
			// export
			if(cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()
					|| cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_DADP.getId()
					|| cp.getFinacePaymentTerm().getId() == 395
					|| cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_AT_SIGHT.getId()
					|| cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_90_DAYS_AFTER_SIGHT.getId()
					|| cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_180_DAYS_AFTER_SIGHT.getId()){
				return resourceRef+"-"+vessel+":"+"Pymt Recd";
			}else if(cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_DISCOUNTED.getId()||
					cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_DADISCOUNTED.getId()) {
				return resourceRef+"-"+vessel+":"+"Disc Recd";
			}else{
				return resourceRef+"-"+vessel+":"+" Recd";
			}
			
		}
		
		//Pay
		if(docType.equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getName())){
			if(cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TT.getId()){
				return resourceRef+"-"+vessel+":"+"TT Pymt";
			}
			if(cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()){
				return resourceRef+"-"+vessel+":"+"TR";
			}
			if(cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_OFFSET.getId()){
				return resourceRef+"-"+vessel+":"+"Offset";
			}
			
			if(cp.getFinacePaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_MIX.getId()){
				return resourceRef+"-"+vessel+":"+"Mix";
			}
			
			return resourceRef+"-"+vessel+":"+cp.getPaymentTerm().getName();
		}

		throw new FinIntegrationDescriptionNotDefinedException();
		//return null;
	}
	
	public static String getTRTranDescription(ContractPayment cp,Integer roleId, String resourceRef,String invType, String vessel) 
			throws FinIntegrationVesselNotDefinedException, 
			FinIntegrationResourceRefNotDefinedException, 
			FinIntegrationInvTypeNotDefinedException, 
			FinIntegrationDocTypeNotDefinedException,
			FinIntegrationDescriptionNotDefinedException{
		
		return resourceRef+"-"+vessel+": TR Repay";
	}

	
	public static Integer getPhase(String invType) throws FinIntegrationInvTypeNotDefinedException{
		Integer ret = 0;
		
		switch(invType){
		
		case "Advance Invoice" :
			ret = 0;
			break;
		case "Provisional Invoice" :
			ret = 0;
			break;
		case "2nd Prov Invoice" :
			ret = 0;
			break;
		case "Commercial Invoice" :
			ret = 0;
			break;
		case "Adjustment Invoice" :
			ret = 1;
			break;
		case "Freight Adjustment" :
			ret = 1;
			break;
			
		case "Final Invoice" :
			ret = 2;
			break;
		case "Debit Note" :
			ret = 2;
			break;
		case "Credit Note" :
			ret = 2;
			break;	
		case "Demurrage":
			ret = 2;
			break;	
		case "Despatch" :
			ret = 2;
			break;	
		case "Freight" :
			ret = 2;
			break;	
		case "Freight Prov Inv" :
			ret = 2;
			break;	
		case "Freight Final Inv" :
			ret = 2;
			break;	
		default :
				throw new FinIntegrationInvTypeNotDefinedException();
		}
		return ret;
	}
	
	public static String getInvOppositeAccount(CommodityService commodityService, InvPostingEntry d,ContractCost cc, CompanyService companySvc, FinIntegrationInvOppositeAccountCodeService fiioaSvc) throws NoSuchMethodException, SecurityException, FinIntegrationOppositeAccountCodeNotDefinedException{
		String ret = null ;
		if(cc.getContractresource()==null||cc.getContractresource().getIncoterms()==null){
			return "";		
		}
		String incoterm = cc.getContractresource().getIncoterms().getName();
		String type = null;
		String buySell = d.getRoleId()==1?"Buy":"Sale";
		
		
		Commodity commodity = commodityService.findById(cc.getContractresource().getCommodityId());
		
		String brand = commodity.getGroup().getName();
		String comodityName = commodity.getName();
		
		if(brand.toUpperCase().startsWith("IRON ORE")){
			brand = "Iron Ore";
		}
		
		String settleCpc = companySvc.findById(d.getCompanyId()).getCompanyAddress();
		if(settleCpc==null){
			settleCpc = "Others";
		}else if(settleCpc.toUpperCase().contains("SINGAPORE")){
			settleCpc = "SG";
		}else{
			settleCpc = "Others";
		}
		
		String supplierCp = companySvc.findById(d.getCompanyId()).getCompanyCode();
		
		if(companySvc.findById(d.getCompanyId()).getCompanyCode().contains("CMP")){
			supplierCp = "CMP";
		}else if (companySvc.findById(d.getCompanyId()).getCompanyCode().contains("CSN")){
			supplierCp = "CSN";
		}
		
		String productOrigin = "";
		
		if(commodity!=null && commodity.getCountry()!=null){
			productOrigin = commodityService.findById(cc.getContractresource().getCommodityId()).getCountry().getName();
		}
		
		if(incoterm.equalsIgnoreCase("FOB")){ // freight invoices may be come under CFR. But it will be considered as commodity cost
			if(cc.getCostType().getItemGroup().getGroupName().equalsIgnoreCase("Commodity Cost Type")){
				type = "Commodity";
			}else{
				type = "Freight";
			}
		}else{
			type = "Commodity";
		}
		
		if(brand.toUpperCase().startsWith("IRON ORE")){
			brand = "Iron Ore";
		}else if(brand.contains("Coal")&&type == "Commodity"){
			//煤炭的商品费用单独分类
			if(comodityName.toUpperCase().contains("STEAM")) {
				brand = "Steaming Coal";
			}else if(comodityName.toUpperCase().contains("PCI")) {
				brand = "PCI Coal";
			}else {
				brand = "Coking Coal";
			}
		}else if(brand.contains("Coal")) {
			if(comodityName.toUpperCase().contains("HBI")) {
				brand = "HBI";
			}else if(comodityName.toUpperCase().contains("PIG")) {
				brand = "Pig Iron";
			}
		}
		
		List<FinIntegrationInvOppositeAccountCode> list = fiioaSvc.findAll();
		
		
		//sequence matters , the most exclusive condition goes first
		Method[] ms = {	FinIntegrationInvOppositeAccountCode.class.getMethod("getCostType"),
						FinIntegrationInvOppositeAccountCode.class.getMethod("getBuySell"),
						FinIntegrationInvOppositeAccountCode.class.getMethod("getIncoterm"),
						FinIntegrationInvOppositeAccountCode.class.getMethod("getBrand"),
						FinIntegrationInvOppositeAccountCode.class.getMethod("getSettlementCounterPartyCountry"),
						FinIntegrationInvOppositeAccountCode.class.getMethod("getSupplierCounterParty"),
						FinIntegrationInvOppositeAccountCode.class.getMethod("getBrandCountry")};
		String[] finds = {type,buySell,incoterm,brand,settleCpc,supplierCp,productOrigin};
		
		int cnt = 0;
		while (list.size()>0 && cnt<7){
			
			list = findResult(list,ms[cnt],finds[cnt]);
			
			cnt++;
		}
		if(list.size()==0){
			throw new FinIntegrationOppositeAccountCodeNotDefinedException();
		}else{
			ret = list.get(0).getAccountCode();
		}
		
		Item costType = cc.getCostType();
		
		if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_INSURANCE.getId()) {
			ret = "61010103";
		}else if(costType.getId() == ItemEnum.getInstance().OTHER_COST_TYPE_INSPECTION_FEE.getId()) {
			ret = "610103";
		}
		
		return ret;
	}
	
	private static List<FinIntegrationInvOppositeAccountCode> findResult(List<FinIntegrationInvOppositeAccountCode> source,Method method, String find){
		//trying to find exact match
		List<FinIntegrationInvOppositeAccountCode> temp = new ArrayList<FinIntegrationInvOppositeAccountCode>();
		source.stream().filter(x->{
			try {
				return method.invoke(x).toString().equalsIgnoreCase(find);
			} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
				e.printStackTrace();
				return false;
			}
		}).forEach(temp::add);

		//cannot find use exclusive wild card (*)
		if(temp.size()==0){
			List<FinIntegrationInvOppositeAccountCode> tempWildCart = new ArrayList<FinIntegrationInvOppositeAccountCode>();
			source.stream().filter(x->{
				try {
					return method.invoke(x).toString().equalsIgnoreCase(EXCLUSIVE_WILDCART);
				} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
					e.printStackTrace();
					return false;
				}
			}).forEach(tempWildCart::add);
			return tempWildCart;
		}else{
			return temp;
		}
		
	}
 
	public static BigDecimal getOriginalAmount(InvPostingEntry d, InvPostingEntry reversal){
		
		
		BigDecimal result = d.getOriginalAMT();
		int ciPaymentRole = d.getDocType().equalsIgnoreCase(ItemEnum.getInstance().PAYMENT_ROLE_AP.getName())? ItemEnum.getInstance().PAYMENT_ROLE_AP.getId():ItemEnum.getInstance().PAYMENT_ROLE_AR.getId();
		
		if (ciPaymentRole == ItemEnum.getInstance().PAYMENT_ROLE_AP.getId()){ // AP - negative
			result = result.negate();
		}
		
		BigDecimal offset = reversal.getOriginalAMT();
		int reversalPaymentRole = reversal.getDocType().equalsIgnoreCase(ItemEnum.getInstance().PAYMENT_ROLE_AP.getName())? ItemEnum.getInstance().PAYMENT_ROLE_AP.getId():ItemEnum.getInstance().PAYMENT_ROLE_AR.getId();
		if(reversalPaymentRole == ItemEnum.getInstance().PAYMENT_ROLE_AP.getId()){ // AP - negative
			offset = offset.negate();
		}
		result = result.add(offset);
	
		return result;
	}
}
