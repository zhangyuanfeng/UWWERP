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

import com.bpt.entity.ArApIntegrationData;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.Contractresource;
import com.bpt.fin.integration.exception.FinIntegrationDocTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationInvTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationOppositeAccountCodeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationResourceRefNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationReveralInvNotPostedBeforeException;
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
	private ContractCostService ccSvc;
	@Autowired
	private ContractInvoiceDetailService cidSvc;

	@Autowired
	private ContractresourceService crSvc;
	@Autowired
	private FinIntegrationInvOppositeAccountCodeService fiioaSvc;
	@Autowired
	private ResourceComponentService rcSvc;
	
	private final Logger logger = LoggerFactory.getLogger(InvPostingEntryService.class);
	
	private String getSql(Date startDate, Date endDate,List<ArApIntegrationData> list, Integer ... statusIds) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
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
			"pr.name as doc_type, "+
			"ci.create_date as inv_date, "+
			"ci.invoice_ref as inv_no, "+
			"res_ref.resource_ref as resource_no, "+
			"res_ref.role_id as role_id, "+
			"c.id as company_id, "+
			"case when res_ref.role_id = 1 then c.supplier_code else NULL end as vendor_code, "+
			//"case when res_ref.role_id = 2 then c.customer_code else null end as customer_code, "+
			"case when res_ref.role_id = 2 then (case when ccy.id =28 and c.id =2 then CONCAT(c.customer_code,'CNY') else c.customer_code end) else null end as customer_code, "+
			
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
			"join item pr on pr.id = ci.payment_role "+
			"left join (select ci.id, "+
			//"cr.resource_ref, "+ 
			"case when contract.role_id = 1 then cr.resource_ref else cr.counterparty_resource end as resource_ref, "+ 
			"contract.role_id "+
			",ship.name as vessel "+
			", sum(case when cc.cost_type in ("+ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getId()+","+ItemEnum.getInstance().COST_TYPE_PRICE_ADJUSTMENT.getId()+","+ItemEnum.getInstance().COST_TYPE_FINAL.getId()+") then cc.quantity else 0 end) as blqty "+
			", abs(sum(case when cc.payment_role = "+ItemEnum.getInstance().PAYMENT_ROLE_AP.getId()+" then cc.amount*-1 else cc.amount end)) as inv_amount "+
			"from contract_invoice ci "+ 
			"join contract_invoice_detail cid on ci.id = cid.invoice_id "+
			"join contract_cost cc on cc.id = cid.cost_id "+
			"join contractresource cr on cr.id = cc.contractresource_id "+
			"join contract contract on contract.id = cr.contract_id "+
			"join item s on s.id = ci.invoice_status_id "+statusCond+
			"join item_group ig on s.group_id = ig.id and ig.group_name = 'Invoice Status' "+
			"left join resource_component rc on rc.contractresource_id = cr.id and rc.component_value_stage = cc.quantity_period_name and rc.component_id = "+PriceIndexEnum.getInstance().DMT.getId()+" "+
			"left join contract_shipment_event cse on cse.contract_id = cr.contract_id and cr.id = cse.contractresource_id and event_name = 'Vessel Nomination' and cse.event_id = "+ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getId() +" "+
			"left join ship on ship.id = cse.vessel_id "+
			"group by ci.id,cr.resource_ref,contract.role_id,ship.name "+
			") res_ref on res_ref.id = ci.id  "+
			"join company c on c.id = ci.counterparty_id "+
			"join item ccy on ccy.id = ci.currency "+
			"join item inv_type on inv_type.id = ci.invoice_type_id "+
			"where ci.id>=0 "+ //redundent to format the following and conditions
			startDateCond+
			endDateCond +
			listCond;
	}
	
	public void save(ArApIntegrationData data) {
		invPostingEntryRepo.save(data);
	}
	
	public void save(List<ArApIntegrationData> data) {
		invPostingEntryRepo.save(data);
	}
	
	public List<ArApIntegrationData> findByPostFlag(Integer ... x){
		List<ArApIntegrationData> ret = new ArrayList<ArApIntegrationData>();
		for(Integer y :x){
			ret.addAll(invPostingEntryRepo.findByPostFlag(y));
		}
		return ret;
	}
	
	public List<ArApIntegrationData> findByPostFlagFailed(){
		return invPostingEntryRepo.findByPostFlagFailed();
	}
	
	public List<ArApIntegrationData> findByInvDate(Date startDate, Date endDate,List<ArApIntegrationData> list, Integer ... statusIds){

		
		List<ArApIntegrationData> result = new ArrayList<ArApIntegrationData>();
		String qSql = getSql(startDate,endDate,list,statusIds);
		RowMapper<ArApIntegrationData> rm = new BeanPropertyRowMapper<ArApIntegrationData>(ArApIntegrationData.class);
		result = query.query(qSql,rm);
		logger.debug(qSql);
		for(ArApIntegrationData d : result){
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
				
//				String qtyPName = cc.getQuantityPeriodName();
//				if(qtyName == null){
//					qtyName = "Contract Value";
//				}
//				rcSvc.findByContractresourceAndComponentNameAndPriceComponent(cr, componentName, PriceIndexEnum.getInstance().DMT.)
//				d.setBlQuantity();
				
				d.setPhase(FinIntegrationUtil.getPhase(d.getInvType()));
				d.setArapAccount(FinIntegrationUtil.getArApAccount(d.getDocType(), d.getInvType()));
				d.setDescription(FinIntegrationUtil.getDescription(d,cc)); //(d.getDocType(),d.getRoleId(), d.getResourceNo(), d.getInvType(), d.getVessel()));
				d.setOppositeAccount(FinIntegrationUtil.getInvOppositeAccount(d, cc, companySvc, fiioaSvc));
				
				// get the posted record that need to be reversed
				List<ContractInvoiceOffset> linkedInvs = cioSvc.findByContractInvoice(ci);
				
				if(linkedInvs.size()>0){ // has reversal
					
					ContractInvoiceOffset invReversal = null;
					if(linkedInvs.stream().filter(x->x.getLinkContractInvoice().getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId()).count()>0){
						linkedInvs.stream().filter(x->x.getLinkContractInvoice().getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId()).findFirst().get();
					}
					if(invReversal == null){ // not found - look for provisional else using adjustment invoice
						if(linkedInvs.stream().filter(x->x.getLinkContractInvoice().getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()).count()>0){
							invReversal = linkedInvs.stream().filter(x->x.getLinkContractInvoice().getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()).findFirst().get();
						}
						
					}
					
					if(invReversal!=null){
						ArApIntegrationData reversalData = invPostingEntryRepo.findByInvNoAndAction(invReversal.getLinkContractInvoice().getInvoiceRef(), "M");
						if(reversalData!=null){
							d.setExInvNo(reversalData.getInvNo());
							d.setExInvAmt(reversalData.getOriginalAMT());
							
							// adjust amount by looking at the linked invoice - finance require linked invoice amount to be added.
							BigDecimal original = FinIntegrationUtil.getOriginalAmount(d, reversalData);
							
							if(original.compareTo(new BigDecimal("0"))<0){ // negative
								d.setDocType(ItemEnum.getInstance().PAYMENT_ROLE_AP.getName());
								BigDecimal originalPos = original.negate();
								d.setOriginalAMT(originalPos);
								d.setOriginalAMTExTax(originalPos);
								d.setLocalAMT(originalPos);
								d.setLocalAMTExTax(originalPos);
							}else{
								d.setDocType(ItemEnum.getInstance().PAYMENT_ROLE_AR.getName());
								d.setOriginalAMT(original);
								d.setOriginalAMTExTax(original);
								d.setLocalAMT(original);
								d.setLocalAMTExTax(original);
							}
						}else{
							//possible that the reversal data is not recorded in the system yet.
							throw new FinIntegrationReveralInvNotPostedBeforeException();
						}
						
					}else{
						throw new FinIntegrationReveralInvNotPostedBeforeException();
					}
				}
				
				d.setPostFlag(PostFlagConst.Pending_File_Gen);
				
			} catch (FinIntegrationVesselNotDefinedException | FinIntegrationResourceRefNotDefinedException
					| FinIntegrationReveralInvNotPostedBeforeException
					| FinIntegrationInvTypeNotDefinedException | FinIntegrationDocTypeNotDefinedException | FinIntegrationOppositeAccountCodeNotDefinedException e) {
				d.setPostFlag(e.getErrorCode());
			} catch (NoSuchMethodException | SecurityException ex){
				d.setPostFlag(PostFlagConst.UNDEFINED);
			}
//			try{
//				invPostingEntryRepo.save(d);
//			}catch(DataIntegrityViolationException de){
//				de.printStackTrace();
//			}
			
		}
		
		return result;
	}
		
	public ArApIntegrationData findByInvNoAndAction(String invNo,String action){
		return invPostingEntryRepo.findByInvNoAndAction(invNo,action);

	}

}
