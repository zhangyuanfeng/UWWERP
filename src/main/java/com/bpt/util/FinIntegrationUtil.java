package com.bpt.util;

import com.bpt.entity.ArApIntegrationData;
import com.bpt.fin.integration.exception.FinIntegrationDocTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationInvTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationResourceRefNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationVesselNotDefinedException;

import com.bpt.entity.ArApIntegrationData;
import com.bpt.entity.Item;

public class FinIntegrationUtil {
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
	public static String getDescription (ArApIntegrationData d,Item costType)//(String docType,Integer roleId, String resourceRef,String invType, String vessel) 
			throws FinIntegrationVesselNotDefinedException, 
			FinIntegrationResourceRefNotDefinedException, 
			FinIntegrationInvTypeNotDefinedException{
		String docType = d.getDocType();
		Integer roleId = d.getRoleId();
		String resourceRef = d.getResourceNo();
		String invType = d.getInvType();
		String vessel = d.getVessel();
		Integer companyId = d.getCompanyId();

		//Inv, Debit, Credit Note
		d.getInvType();
		
		if (vessel == null || vessel.isEmpty()){
			throw new FinIntegrationVesselNotDefinedException();
		}
		if(resourceRef == null || resourceRef.isEmpty()){
			throw new FinIntegrationResourceRefNotDefinedException();
		}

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
		
		String ret = resourceRef+"-"+vessel+":"+appendixA+" "+appendixB;
		
		return ret;
	}
	
	public static String getPayRecDescription(String docType,Integer roleId, String resourceRef,String invType, String vessel) throws FinIntegrationVesselNotDefinedException, FinIntegrationResourceRefNotDefinedException, FinIntegrationInvTypeNotDefinedException, FinIntegrationDocTypeNotDefinedException{
		if (vessel == null || vessel.isEmpty()){
			throw new FinIntegrationVesselNotDefinedException();
		}
		if(resourceRef == null || resourceRef.isEmpty()){
			throw new FinIntegrationResourceRefNotDefinedException();
		}
		
		String appendixA = null;
		if(docType.equalsIgnoreCase("AR")){
			appendixA = "Pymt Recd";
		}else if(docType.equalsIgnoreCase("AP")){
			appendixA = "Pymt Paid";
		}else{
			throw new FinIntegrationDocTypeNotDefinedException();
		}
		
		String appendixB = null;
		if(roleId==1){
			appendixB = "Imp";
		}else if(roleId ==2){
			appendixB = "Exp";
		}

		String appendixC = "";
		switch(invType){
		case "Provision Invoice" :
			appendixC = "Prov";
			break;
		case "Adjustment Invoice" :
			appendixC = "PF";
			break;
		case "Final Invoice":
			appendixC = "Final";
			break;
		default :
				throw new FinIntegrationInvTypeNotDefinedException();
		}
		
		String ret = resourceRef+"-"+vessel+":"+appendixA+" "+appendixB+" "+appendixC;
		
		return ret;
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
