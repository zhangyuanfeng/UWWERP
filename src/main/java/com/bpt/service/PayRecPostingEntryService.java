package com.bpt.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
//import com.bpt.entity.ArApIntegrationData;
import com.bpt.entity.PayRecIntegrationData;
import com.bpt.entity.Ship;
import com.bpt.fin.integration.exception.FinIntegrationDescriptionNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationDocTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationInvTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationResourceRefNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationVesselNotDefinedException;
import com.bpt.repository.PayRecPostingEntryRepo;
import com.bpt.util.FinIntegrationUtil;
import com.constant.ItemGroupConst;
import com.constant.ItemStrConst;
import com.constant.PostFlagConst;

@Service
public class PayRecPostingEntryService {

	@Autowired
	private JdbcTemplate query;
	@Autowired 
	private PayRecPostingEntryRepo payRecPostingEntryRepo;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractPaymentService ctrPymtSvc;
	@Autowired
	private ItemService itemSvc;
	@Autowired
	private ItemGroupService itemGrpSvc;
	@Autowired
	private ContractPaymentDetailService cpdSvc;
	@Autowired
	private ContractInvoiceService ciSvc;
	@Autowired
	private ContractInvoiceDetailService cidSvc;
	@Autowired
	private ContractShipmentEventService cseSvc;
	@Autowired
	private TrustReceiptService trSvc;

	public void save(PayRecIntegrationData data) {
		payRecPostingEntryRepo.save(data);
	}
	
	public List<PayRecIntegrationData> findByPostFlag(Integer ... x){
		List<PayRecIntegrationData> ret = new ArrayList<PayRecIntegrationData>();
		for(Integer y :x){
			ret.addAll(payRecPostingEntryRepo.findByPostFlag(y));
		}
		return ret;
	}

	
	public List<PayRecIntegrationData> findByInvDate(Date startDate, Date endDate){
		
		List<PayRecIntegrationData> result = new ArrayList<PayRecIntegrationData>();
		
		List<Item> statusList = itemSvc.findByItemGroupAndNames(itemGrpSvc.findByName(ItemGroupConst.Payment_Status), ItemStrConst.Payment_Approved);
		
//		List<Integer> statusList = items.stream().map(o -> o.getId()).collect(Collectors.toList());
		
		List<ContractPayment> cps = ctrPymtSvc.findByPaymentDateRangeStatus(startDate, endDate, statusList.toArray(new Item[statusList.size()]));
		
		for(ContractPayment cp : cps){
			// payment could be not linked with any invoice  
			
			ContractInvoice ci = cpdSvc.findByPayment(cp).get(0).getContractInvoice();
			
			String ccy = null;
			if(cp.getCurrency()!=null){
				ccy = cp.getCurrency().getName();
			}else{
				// to do - fix payment currency problem - if not registered any currency use invoice currency.,
				ccy = ci.getCurrency().getName();
			}
			
			PayRecIntegrationData data = new PayRecIntegrationData(cp.getPayRole().getName(),cp.getCreateTime(),cp.getPaymentRef(),ccy,1.0,cp.getAmount(),cp.getAmount(),"M");
			
//			resourceNo;
//			contract roleId;
//			customerCode;
//			vendorCode;
//			invType;
//			vessel;
//			description;
//			account;
//			oppositeAccount;
			
			//get the first corresponding cost
			
			ContractCost cc = cidSvc.findByContractInvoice(ci).get(0).getContractCost();
			String resourceNo =cc.getContractresource().getResourceRef();
			Company c = cp.getCounterparty();
			Item contractRole = cc.getContract().getRoleId();
			String customerCode = null;
			String vendorCode = null;
			if(contractRole.getName().equalsIgnoreCase(ItemStrConst.Contract_Buy)){
				vendorCode = c.getSupplierCode(); 
			}else{
				customerCode = c.getCutomerCode();
			}
			
			String invType = ci.getInvoiceType().getName();
			String vessel = null;
			ContractShipmentEvent cse = cseSvc.findByContractAndEventName(cc.getContract(), ItemStrConst.Vessel_Nomination);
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
			data.setOppositeAccount(null);
			data.setInvType(invType);
			
			try{
				trSvc.findByLetterOfCredit(cp.getLc());
				data.setAccount(FinIntegrationUtil.getPayRecAccount(cp    ));
				
				data.setDescription(FinIntegrationUtil.getPayRecDescription(cp, contractRole.getId(), resourceNo, invType, vessel));
				
				data.setPostFlag(PostFlagConst.Pending_File_Gen);
		
			} catch (FinIntegrationVesselNotDefinedException | FinIntegrationResourceRefNotDefinedException
					| FinIntegrationInvTypeNotDefinedException | FinIntegrationDocTypeNotDefinedException 
					| FinIntegrationDescriptionNotDefinedException e ) {
				data.setPostFlag(e.getErrorCode());
			}
			try{
				save(data);
			}catch(DataIntegrityViolationException de){
				de.printStackTrace();
			}
			
			result.add(data);
		}

		return result;
	}

}
