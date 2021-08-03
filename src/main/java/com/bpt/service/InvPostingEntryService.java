package com.bpt.service;
import java.math.BigDecimal;
/**
 * Assumption Cost Type Under 1 Invoice is the same
 */
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.InvPostingEntry;
import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.Contractresource;
import com.bpt.entity.FinPostingLog;
import com.bpt.fin.integration.exception.FinIntegrationDocTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationInvTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationInvoiceOffsetLinkedInvoiceNullExpcetion;
import com.bpt.fin.integration.exception.FinIntegrationOppositeAccountCodeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationResourceRefNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationVesselNotDefinedException;
import com.bpt.repository.InvPostingEntryRepo;
import com.bpt.util.FinIntegrationUtil;
import com.constant.ItemEnum;
import com.constant.PostFlagConst;
import com.constant.PriceIndexEnum;
 
@Service
public class InvPostingEntryService {

	@Autowired
	private JdbcTemplate query;
	@Autowired 
	private InvPostingEntryRepo invPostingEntryRepo;
	@Autowired
	private CompanyService companySvc;
	@Autowired
	private ContractInvoiceService ciSvc;
	@Autowired
	private ContractInvoiceOffsetService cioSvc;
	@Autowired
	private ContractInvoiceDetailService cidSvc;
	@Autowired
	private CommodityService cs;
	@Autowired
	private ContractresourceService crSvc;
	@Autowired
	private FinIntegrationInvOppositeAccountCodeService fiioaSvc;
	private final Logger logger = LoggerFactory.getLogger(InvPostingEntryService.class);
	
	private String getSql(Date startDate, Date endDate,List<InvPostingEntry> list, Integer ... statusIds) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String action = " ";
		String statusCond = " ";
		
		if(statusIds==null || statusIds.length == 0){
			
		}else{
			// cancel | approved/completed ,should never mix
			if(statusIds[0] == ItemEnum.getInstance().INV_STATUS_Cancel.getId()){ // cancel
				action = ",'D' as action ";
			}else{
				action = ",'M' as action ";
			}
			StringJoiner conJoiner = new StringJoiner(",");
			for(Integer i : statusIds){
				conJoiner.add(i.toString());
			}
			statusCond = "and s.id in ("+conJoiner.toString()+") ";
		}
		
		
		
		String startDateCond = " ";
		String endDateCond = " ";
		if(startDate != null){
			startDateCond = " AND ci.update_time >= '"+sdf.format(startDate)+"' ";
		}
		if(endDate != null){
			endDateCond = " and ci.update_time <= '"+sdf.format(endDate)+"' ";
		}
		
		String listCond = " ";
		if(list!=null){
			StringJoiner sj = new StringJoiner(",","'","'");
			list.stream().map(x->x.getInvNo()).forEach(sj::add);
			
			listCond = " AND ci.invoice_ref in ("+sj.toString()+") ";
		}
		
		return "SELECT "+
			"'' as doc_type, "+
			"ci.create_time as inv_date, "+
			"ci.invoice_ref as inv_no, "+
			"res_ref.resource_ref as resource_no, "+
			"contractrole.role_id as role_id, "+
			"c.id as company_id, "+
			"case when contractrole.role_id = 1 then c.supplier_code else NULL end as vendor_code, "+
			//"case when res_ref.role_id = 2 then c.customer_code else null end as customer_code, "+
			"case when contractrole.role_id = 2 then (case when ccy.id =28 and c.id =2 then CONCAT(c.customer_code,'CNY') else c.customer_code end) else null end as customer_code, "+
			
			"inv_type.name as inv_type,    "+
			"res_ref.vessel as vessel, "+
			"null as description, "+
			"ccy.`name` as ccy, "+
			"1.0 as exchangeRate, "+
			"res_ref.inv_amount as originalAMT, "+
			"0.00 as originalTaxAMT, "+
			"res_ref.inv_amount as originalAMTExTax, "+
			"res_ref.inv_amount as localAMT, "+
			"0.00 as localTaxAMT, "+
			"res_ref.inv_amount as localAMTExTax, "+
			"res_ref.blqty as bl_quantity, "+ // bl_quantity will be overwritten in the later part. quantity will be the dmt qty used to generate the invoice
			"'' as arap_account, "+
			"null as tax_account, "+
			"null as opposite_account, "+
			"null as phase, "+
			"'' as ex_inv_no, "+
			"null as ex_inv_amt "+
			action+
			"FROM "+
			"contract_invoice ci "+ 
			"join item s on s.id = ci.invoice_status_id "+statusCond+
			"join item_group ig on s.group_id = ig.id and ig.group_name = 'Invoice Status' "+
			" LEFT JOIN (SELECT distinct cid.invoice_id,contract.role_id from contract_invoice_detail cid "+
			" join contract_cost cc on cc.id = cid.cost_id join contract on contract.id = cc.contract_id ) contractrole on contractrole.invoice_id = ci.id "+
//			"join item pr on pr.id = ci.payment_role "+
			"left join (select ci.id, "+
			//"cr.resource_ref, "+ 
			"case when contract.role_id = 1 then cr.resource_ref else cr.counterparty_resource end as resource_ref, "+ 
			"contract.role_id "+
			",ship.name as vessel "+
			", sum(case when cc.cost_type in ("+ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getId()+","+ItemEnum.getInstance().COST_TYPE_PRICE_ADJUSTMENT.getId()+","+ItemEnum.getInstance().COST_TYPE_2nd_PROVISIONAL.getId()+","+ItemEnum.getInstance().COST_TYPE_FINAL.getId()+") then cc.quantity else 0 end) as blqty "+
			", abs(sum(case when cc.payment_role = "+ItemEnum.getInstance().PAYMENT_ROLE_AP.getId()+" then cid.amount*-1 else cid.amount end)) as inv_amount "+
			"from contract_invoice ci "+ 
			"join contract_invoice_detail cid on ci.id = cid.invoice_id "+
			"join contract_cost cc on cc.id = cid.cost_id "+
			"left join contractresource cr on cr.id = cc.contractresource_id "+
			"join contract contract on contract.id = cc.contract_id "+
			"join item s on s.id = ci.invoice_status_id "+statusCond+
			"join item_group ig on s.group_id = ig.id and ig.group_name = 'Invoice Status' "+
			"left join resource_component rc on rc.contractresource_id = cr.id and rc.component_value_stage = cc.quantity_period_name and rc.component_id = "+PriceIndexEnum.getInstance().DMT.getId()+" "+
			//"left join contract_shipment_event cse on cse.contract_id = cr.contract_id and cr.id = cse.contractresource_id and event_name = 'Vessel Nomination' and cse.event_id = "+ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getId() +" "+
			
			"left join (select DISTINCT cse.contract_id,cse.vessel_id from contract_shipment_event cse where event_name = 'Vessel Nomination' AND cse.event_id = "+ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getId()+") vn on vn.contract_id = cr.contract_id "+" "+
//			"left join ship on ship.id = cse.vessel_id "+
			"left join ship on ship.id = vn.vessel_id "+

			"group by ci.id,contract.role_id,ship.name "+
			") res_ref on res_ref.id = ci.id  "+
			"join company c on c.id = ci.counterparty_id "+
			"join item ccy on ccy.id = ci.currency "+
			"join item inv_type on inv_type.id = ci.invoice_type_id "+
			"where ci.id>=0 "+ //redundent to format the following and conditions
			startDateCond+
			endDateCond +
			listCond;
	}
	
	public void save(InvPostingEntry data) {
		invPostingEntryRepo.save(data);
	}
	
	public void save(List<InvPostingEntry> data) {
		invPostingEntryRepo.save(data);
	}
	
	public List<InvPostingEntry> findByPostFlag(Integer ... x){
		List<InvPostingEntry> ret = new ArrayList<InvPostingEntry>();
		for(Integer y :x){
			ret.addAll(invPostingEntryRepo.findByPostFlag(y));
		}
		return ret;
	}
	
	public List<InvPostingEntry> findByPostFlagFailed(){
		return invPostingEntryRepo.findByPostFlagFailed();
	}
	
	public List<InvPostingEntry> findByInvDate(FinPostingLog log,Date startDate, Date endDate,List<InvPostingEntry> list, Integer ... statusIds){

		
		List<InvPostingEntry> result = new ArrayList<InvPostingEntry>();
		String qSql = getSql(startDate,endDate,list,statusIds);
		RowMapper<InvPostingEntry> rm = new BeanPropertyRowMapper<InvPostingEntry>(InvPostingEntry.class);
		result = query.query(qSql,rm);
		logger.debug(qSql);
		for(InvPostingEntry d:result){
			//set Log id
			d.setLog(log);
			
			ContractInvoice ci = ciSvc.findByInvoiceRefAndStatus(d.getInvNo(),statusIds);
			
			List<ContractInvoiceDetail> cidList = cidSvc.findByContractInvoice(ci);
			
			//find all the contract cost under the inovice
			List<ContractCost> ccList = cidList.stream().map(i -> i.getContractCost()).distinct().collect(Collectors.toList());
			//canceled might without any invoice - draft -> cancel
			if(ccList.size()==0){
				continue; // draft-> cancel shouldn't be processed;
			}
			ContractCost cc = ccList.stream().findFirst().get();
			
			try {
				if(d.getRoleId()==2){ //  sale - get the counterparty_resource
					//skipping records that does not have matching counter party resource - from the old migrating records , this will phase out automatically.
					if(d.getResourceNo()!=null){
						Contractresource cr= crSvc.findById(Integer.parseInt(d.getResourceNo()));
						if(cr!=null){
							d.setResourceNo(cr.getResourceRef());
						}
					}
					 // Counter party resource number
				}
				
				if(d.getRoleId()==1){//buy
					d.setDocType("AP");
				}else{//sell
					d.setDocType("AR");
				}
				
				
				d.setPhase(FinIntegrationUtil.getPhase(d.getInvType()));
				d.setArapAccount(FinIntegrationUtil.getArApAccount(d.getDocType(), d.getInvType()));
				d.setDescription(FinIntegrationUtil.getDescription(d,cc)); //(d.getDocType(),d.getRoleId(), d.getResourceNo(), d.getInvType(), d.getVessel()));
				
				d.setOppositeAccount(FinIntegrationUtil.getInvOppositeAccount(cs, d, cc, companySvc, fiioaSvc));
				
				// get the posted record that need to be reversed
				List<ContractInvoiceOffset> linkedInvs = cioSvc.findByContractInvoice(ci);
				List<ContractInvoiceOffset> rmInvs = new ArrayList<ContractInvoiceOffset> ();
				if(linkedInvs.size()>0){ // has reversal
					// reversal are the ones need to fill in the exinvno and exinvamt
					for(ContractInvoiceOffset offsetInv : linkedInvs){
						
						offsetInv.getLinkContractInvoice();
						//if the invoice at this level appeared at any further deeper level, should be removed
						List<ContractInvoice> otherLinkedInvs = new ArrayList<ContractInvoice>();
						otherLinkedInvs = linkedInvs.stream().filter(x->!x.getId().equals(offsetInv.getId())).map(x->x.getLinkContractInvoice()).collect(Collectors.toList());
						
						boolean chk = false;
						for(ContractInvoice other : otherLinkedInvs){
							
							if(offsetInv.getLinkContractInvoice()== null) {
								throw new FinIntegrationInvoiceOffsetLinkedInvoiceNullExpcetion();
							}
							chk = chk||checkIfAppearInOthers(offsetInv.getLinkContractInvoice(), other);
						}
						if(chk){
							rmInvs.add(offsetInv);
						}else if(offsetInv.getLinkContractInvoice().getContract().getId().intValue()!=offsetInv.getContractInvoice().getContract().getId().intValue()) {
							rmInvs.add(offsetInv);
						}
						
					}
					
					// remove invoices -  the offset is only apply to the latest invoice
					linkedInvs.removeAll(rmInvs);
				}
				
				if(linkedInvs.size()>0){
				
					String[] exInvsNo = new String[linkedInvs.size()];
					
					BigDecimal[] exInvsAmt = new BigDecimal[linkedInvs.size()];
					
				
					for(int i = 0; i< linkedInvs.size();i++){
						exInvsNo[i]=linkedInvs.get(i).getLinkContractInvoice().getInvoiceRef();
					
						BigDecimal amt = getOffsetAmt(linkedInvs.get(i));
						
						exInvsAmt[i] = amt.abs();	
					
					}
					StringJoiner invNoSj = new StringJoiner(";");
					StringJoiner amtNoSj = new StringJoiner(";");
					for(String invRef : exInvsNo){
						invNoSj.add(invRef);
					}
					
					for(BigDecimal amt : exInvsAmt){
						amtNoSj.add(amt.toString());
					}
					
					d.setExInvNo(invNoSj.toString());
					d.setExInvAmt(amtNoSj.toString());
					
				}
					
				
				d.setPostFlag(PostFlagConst.Pending_File_Gen);
				
				if(d.getVessel()!=null)
					d.setVessel(d.getVessel().replaceAll("'", ""));
				
				if(d.getResourceNo()==null && d.getCompanyId()!=null) {
					Company company = companySvc.findById(d.getCompanyId());
					if(company!=null && company.getComments()!=null && company.getComments().startsWith("BR")) {
						d.setResourceNo(company.getComments());
					}
				}
				
			} catch (FinIntegrationVesselNotDefinedException | FinIntegrationResourceRefNotDefinedException
					//| FinIntegrationReveralInvNotPostedBeforeException
					| FinIntegrationInvTypeNotDefinedException | FinIntegrationDocTypeNotDefinedException | FinIntegrationOppositeAccountCodeNotDefinedException | FinIntegrationInvoiceOffsetLinkedInvoiceNullExpcetion e) {
				d.setPostFlag(e.getErrorCode());
			} catch (NoSuchMethodException | SecurityException ex){
				d.setPostFlag(PostFlagConst.UNDEFINED);
			}
			
		}
		
		return result;
	}
	
	private BigDecimal getOffsetAmt(ContractInvoiceOffset cio){
		BigDecimal amt = new BigDecimal("0");
		ContractInvoice ci = cio.getLinkContractInvoice();
		
		List<ContractInvoiceDetail> subOffset = cidSvc.findByContractInvoice(ci);
		for(ContractInvoiceDetail sub : subOffset){
			if(sub.getContractCost().getPaymentRole().getId().intValue() == ci.getPaymentRole().getId().intValue())
				amt = amt.add(sub.getContractCost().getAmount());
			else
				amt = amt.subtract(sub.getContractCost().getAmount());
		}

		return amt;
	
	}
	
	
	private boolean checkIfAppearInOthers(ContractInvoice searchInvoice, ContractInvoice otherInvs){
		boolean ret = false;
		if(searchInvoice.getId().equals(otherInvs.getId())){
			ret = true;
		}else if(cioSvc.findByContractInvoice(otherInvs).size()==0){
			ret = false;
		}else{
			for(ContractInvoice s :cioSvc.findByContractInvoice(otherInvs).stream().map(x->x.getLinkContractInvoice()).collect(Collectors.toList())){
				ret = ret||checkIfAppearInOthers(searchInvoice,s);
			}
		}
		
		return ret;
	}
	

	
	public List<InvPostingEntry> findByInvNoAndPostFlag(String invNo,Integer postFlag){
		return invPostingEntryRepo.findByInvNoAndPostFlag(invNo,postFlag);

	}

}
