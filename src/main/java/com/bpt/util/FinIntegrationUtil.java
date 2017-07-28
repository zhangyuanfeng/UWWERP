package com.bpt.util;

import com.bpt.entity.ArApIntegrationData;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.TrustReceipt;
import com.bpt.fin.integration.exception.FinIntegrationBankAccountNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationDescriptionNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationDocTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationInvTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationResourceRefNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationTRNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationVesselNotDefinedException;
import com.constant.CompanyEnum;
import com.constant.ItemEnum;

public class FinIntegrationUtil {
	
	public static String getPayRecDocType(ContractPayment cp, ContractInvoice ci){
		
		String ret = null;
		if(cp.getPayRole().getId() == ItemEnum.getInstance().PAYMENT_ROLE_AR.getId()){
			if(ci.getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_ADVANCE.getId()){
				ret = "ADR";
			}else{
				ret = "R";
			}
		}else if(cp.getPayRole().getId() == ItemEnum.getInstance().PAYMENT_ROLE_AP.getId()){
			if(ci.getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_ADVANCE.getId()){
				ret = "ADP";
			}else{
				ret = "P";
			}
		}
		return ret;
	}
	
	public static String getPayRecAccount(ContractPayment cp,TrustReceipt tr) throws FinIntegrationTRNotDefinedException,FinIntegrationBankAccountNotDefinedException,FinIntegrationDocTypeNotDefinedException, FinIntegrationInvTypeNotDefinedException{
		String ret = "";
		//import
		if(cp.getPaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TT.getId()
				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()){
	
			if(tr==null){
				throw new FinIntegrationTRNotDefinedException();
			}
			
			if(tr.getBankAccount()==null){
				throw new FinIntegrationBankAccountNotDefinedException();
			}
			ret = tr.getBankAccount().getAccountNo();
		}
		//export
		if(cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_DISCOUNTED.getId()
				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_AT_SIGHT.getId()
				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_90_DAYS_AFTER_SIGHT.getId()
				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_180_DAYS_AFTER_SIGHT.getId()
				|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_TT.getId()){
			ret = cp.getBankAccount().getAccountNo();
		}
		
		return ret;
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
		case "Advance Invoice" :
			appendix = "103";
			break;
		case "Provision Invoice" :
			appendix = "103";
			break;
		case "Adjustment Invoice" :
			appendix = "104";
			break;
		case "Final Invoice":
			appendix = "105";
			break;
		default :
				throw new FinIntegrationInvTypeNotDefinedException();
		}
		
		ret = prefix+appendix;
		return ret;
	}
	
	public static String getDescription (ArApIntegrationData d,ContractCost cc)//(String docType,Integer roleId, String resourceRef,String invType, String vessel) 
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
			throw new FinIntegrationVesselNotDefinedException();
		}
		if(resourceRef == null || resourceRef.isEmpty()){
			throw new FinIntegrationResourceRefNotDefinedException();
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
		case "Provision Invoice" :
			appendixB = "Prov Inv";
			break;
		case "Adjustment Invoice" :
			appendixB = "PF Inv";
			break;
		case "Final Invoice":
			appendixB = "Final Inv";
			break;
		default :
				throw new FinIntegrationInvTypeNotDefinedException();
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
				}
			}		
			
			return  resourceRef+"-"+vessel+":"+appendixA+(appendixA.isEmpty()?"":" ")+appendixB;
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
			}
			return  resourceRef+"-"+vessel+":"+appendixA+(appendixA.isEmpty()?"":" ")+appendixB;
		}
		
		String ret = resourceRef+"-"+vessel+":"+appendixA+" "+appendixB;
		
		return ret;
	}
	
	private static boolean isShippingInv(String invType){
		boolean ret =  false;
		
		if(invType.toUpperCase().contains("FREIGHT")){
			ret = true;
		}
		return ret ;
	}
	
	public static String getPayRecDescription(ContractPayment cp,Integer roleId, String resourceRef,String invType, String vessel) 
			throws FinIntegrationVesselNotDefinedException, 
			FinIntegrationResourceRefNotDefinedException, 
			FinIntegrationInvTypeNotDefinedException, 
			FinIntegrationDocTypeNotDefinedException,
			FinIntegrationDescriptionNotDefinedException{
		
		String docType = cp.getPayRole().getName();
		
		if (vessel == null || vessel.isEmpty()){
			throw new FinIntegrationVesselNotDefinedException();
		}
		if(resourceRef == null || resourceRef.isEmpty()){
			throw new FinIntegrationResourceRefNotDefinedException();
		}

		//Receive
		if(docType.equals(ItemEnum.getInstance().PAYMENT_ROLE_AR.getName())){
			
			//import/export TT
			if(cp.getPaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TT.getId() 
					|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_TT.getId()){
				return resourceRef+"-"+vessel+":"+"TT Pymt Recd";
			}
			
			// export
			if(cp.getPaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()
					|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_DISCOUNTED.getId()
					|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_AT_SIGHT.getId()
					|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_90_DAYS_AFTER_SIGHT.getId()
					|| cp.getPaymentTerm().getId() == ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_180_DAYS_AFTER_SIGHT.getId()){
				return resourceRef+"-"+vessel+":"+"Pymt Recd";
			}
			
		}
		
		//Pay
		if(docType.equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getName())){
			if(cp.getPaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TT.getId()){
				return resourceRef+"-"+vessel+":"+"TT Pymt Imp Prov Inv";
			}
			if(cp.getPaymentTerm().getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()){
				return resourceRef+"-"+vessel+":"+"TR Repay";
			}
		}

		throw new FinIntegrationDescriptionNotDefinedException();
		//return null;
	}
	
	public static Integer getPhase(String invType) throws FinIntegrationInvTypeNotDefinedException{
		Integer ret = 0;
		switch(invType){
		case "Advance Invoice" :
			ret = 0;
			break;
		case "Provision Invoice" :
			ret = 0;
			break;
		case "Adjustment Invoice" :
			ret = 1;
			break;
		case "Final Invoice":
			ret = 2;
			break;
		default :
				throw new FinIntegrationInvTypeNotDefinedException();
		}
		return ret;
	}
}
