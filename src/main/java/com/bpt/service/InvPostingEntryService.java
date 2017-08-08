package com.bpt.service;
import java.math.BigDecimal;
/**
 * Assumption Cost Type Under 1 Invoice is the same
 */
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArApIntegrationData;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.fin.integration.exception.FinIntegrationDocTypeNotDefinedException;
import com.bpt.fin.integration.exception.FinIntegrationInvTypeNotDefinedException;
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
	private ContractCostService ccSvc;
	@Autowired
	private ContractInvoiceDetailService cidSvc;
	@Autowired
	private FinIntegrationInvOppositeAccountCodeService fiioaSvc;
	
	private String getSql() {
		return "SELECT "+
			"pr.name as doc_type, "+
			"ci.create_date as inv_date, "+
			"ci.invoice_ref as inv_no, "+
			"res_ref.resource_ref as resource_no, "+
			"res_ref.role_id as role_id, "+
			"c.id as company_id, "+
			"case when res_ref.role_id = 1 then c.supplier_code else NULL end as vendor_code, "+
			"case when res_ref.role_id = 2 then c.customer_code else null end as customer_code, "+
			"inv_type.name as inv_type,    "+
			"res_ref.vessel as vessel, "+
			"null as description, "+
			"ccy.`name` as ccy, "+
			"1.0 as exchangeRate, "+
			"ci.amount as originalAMT, "+
			"0.00 as originalTaxAMT, "+
			"ci.amount as originalAMTExTax, "+
			"ci.amount as localAMT, "+
			"0.00 as localTaxAMT, "+
			"ci.amount as localAMTExTax, "+
			"0 as bl_quantity, "+ // bl_quantity will be overwritten in the later part. quantity will be the dmt qty used to generate the invoice
			"'' as arap_account, "+
			"null as tax_account, "+
			"null as opposite_account, "+
			"null as phase, "+
			"'' as ex_inv_no, "+
			"null as ex_inv_amt, "+
			"'M' as action "+
			"FROM "+
			"contract_invoice ci "+ 
			"join item s on s.id = ci.invoice_status_id and s.`name` = 'Approved' "+
			"join item_group ig on s.group_id = ig.id and ig.group_name = 'Invoice Status' "+
			"join item pr on pr.id = ci.payment_role "+
			"left join (select ci.id,cr.resource_ref,contract.role_id "+
			",ship.name as vessel "+
//			",sum(lb.weight) as blqty "+
			", CAST( ifnull(rc.`value`,cc.quantity)as DECIMAL(18,8)) as blqty "+
			"from contract_invoice ci "+ 
			"join contract_invoice_detail cid on ci.id = cid.invoice_id "+
			"join contract_cost cc on cc.id = cid.cost_id "+
			"join contractresource cr on cr.id = cc.contractresource_id "+
			"join contract contract on contract.id = cr.contract_id "+
			"join item s on s.id = ci.invoice_status_id and s.`name` = 'Approved' "+
			"join item_group ig on s.group_id = ig.id and ig.group_name = 'Invoice Status' "+
//			"left join bl_resource_mapping blm on blm.resource_id = cr.id "+
//			"left join ladingbill lb on lb.id = blm.bl_id "+
			"left join resource_component rc on rc.contractresource_id = cr.id and rc.component_name = cc.quantity_period_name and rc.component_id = "+PriceIndexEnum.getInstance().DMT.getId()+" "+
			"left join contract_shipment_event cse on cse.contract_id = cr.contract_id and cr.id = cse.contractresource_id and event_name = 'Vessel Nomination' "+
			"left join ship on ship.id = cse.vessel_id "+
			"group by ci.id,cr.resource_ref,contract.role_id,ship.name "+
			") res_ref on res_ref.id = ci.id  "+
			"join company c on c.id = ci.counterparty_id "+
			"join item ccy on ccy.id = ci.currency "+
			"join item inv_type on inv_type.id = ci.invoice_type_id ";
	}
	
	public void save(ArApIntegrationData data) {
		invPostingEntryRepo.save(data);
	}
	
	public List<ArApIntegrationData> findByPostFlag(Integer ... x){
		List<ArApIntegrationData> ret = new ArrayList<ArApIntegrationData>();
		for(Integer y :x){
			ret.addAll(invPostingEntryRepo.findByPostFlag(y));
		}
		return ret;
	}
	
	public List<ArApIntegrationData> findByInvDate(Date startDate, Date endDate){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		List<ArApIntegrationData> result = new ArrayList<ArApIntegrationData>();
		String qSql = getSql()+
					"where ci.create_date >= '"+sdf.format(startDate)+"' "+
					"and ci.create_date <= '"+sdf.format(endDate)+"' ";
		RowMapper<ArApIntegrationData> rm = new BeanPropertyRowMapper<ArApIntegrationData>(ArApIntegrationData.class);
		System.out.println(getSql());
		result = query.query(getSql(),rm);
		
		//result.addAll(invPostingEntryRepo.findby)
		for(ArApIntegrationData d : result){
			ContractInvoice ci = ciSvc.findByApprovedInvoiceRef(d.getInvNo());
			List<ContractInvoiceDetail> cidList = cidSvc.findByContractInvoice(ci);
			
			//find all the contract cost under the inovice
			List<ContractCost> ccList = cidList.stream().map(i -> i.getContractCost()).distinct().collect(Collectors.toList());
			//find the first cost type
			//Item costType = ccList.stream().map(cc -> cc.getCostType()).findFirst().get();
			ContractCost cc = ccList.stream().findFirst().get();
			
			try {
				d.setPhase(FinIntegrationUtil.getPhase(d.getInvType()));
				d.setArapAccount(FinIntegrationUtil.getArApAccount(d.getDocType(), d.getInvType()));
				d.setDescription(FinIntegrationUtil.getDescription(d,cc)); //(d.getDocType(),d.getRoleId(), d.getResourceNo(), d.getInvType(), d.getVessel()));
				d.setOppositeAccount(FinIntegrationUtil.getInvOppositeAccount(d, cc, companySvc, fiioaSvc));
				// adjust amount by looking at the linked invoice - finance require linked invoice amount to be added.
				BigDecimal original = FinIntegrationUtil.getOriginalAmount(ci, ciSvc, cioSvc);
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
				d.setPostFlag(PostFlagConst.Pending_File_Gen);
			} catch (FinIntegrationVesselNotDefinedException | FinIntegrationResourceRefNotDefinedException
					| FinIntegrationInvTypeNotDefinedException | FinIntegrationDocTypeNotDefinedException | FinIntegrationOppositeAccountCodeNotDefinedException e) {
				d.setPostFlag(e.getErrorCode());
			} catch (NoSuchMethodException | SecurityException ex){
				d.setPostFlag(PostFlagConst.UNDEFINED);
			}
			try{
				invPostingEntryRepo.save(d);
			}catch(DataIntegrityViolationException de){
				de.printStackTrace();
			}
			
		}
		
		return result;
	}
		
	/**
	 * find the arap integration data by inv id
	 * */
	public List<ArApIntegrationData> findByInvId(Integer ... ids){
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		List<ArApIntegrationData> result = new ArrayList<ArApIntegrationData>();
		String qSql = getSql()+
					"where ci.id in ("+converInvIdQueryStr(ids)+")";
		
		RowMapper<ArApIntegrationData> rm = new BeanPropertyRowMapper<ArApIntegrationData>(ArApIntegrationData.class);
		result = query.query(getSql(),rm);
		for(ArApIntegrationData d : result){
			ContractInvoice ci = ciSvc.findByApprovedInvoiceRef(d.getInvNo());
			List<ContractInvoiceDetail> cidList = cidSvc.findByContractInvoice(ci);
			
			//find all the contract cost under the inovice
			List<ContractCost> ccList = cidList.stream().map(i -> i.getContractCost()).distinct().collect(Collectors.toList());
			//find the first cost type
			//Item costType = ccList.stream().map(cc -> cc.getCostType()).findFirst().get();
			ContractCost cc = ccList.stream().findFirst().get();
			try {
				d.setPhase(FinIntegrationUtil.getPhase(d.getInvType()));
				d.setArapAccount(FinIntegrationUtil.getArApAccount(d.getDocType(), d.getInvType()));
				d.setDescription(FinIntegrationUtil.getDescription(d,cc));//(d.getDocType(),d.getRoleId(), d.getResourceNo(), d.getInvType(), d.getVessel()));
			} catch (FinIntegrationVesselNotDefinedException | FinIntegrationResourceRefNotDefinedException
					| FinIntegrationInvTypeNotDefinedException | FinIntegrationDocTypeNotDefinedException e) {
				d.setPostFlag(e.getErrorCode());
			}
		}
		return result;
	}
	
	

	public List<ArApIntegrationData> updateInfo(List<ArApIntegrationData> updateList){
		List<ArApIntegrationData> ret = updateList;
		for(ArApIntegrationData ds : ret){
			String qSql = getSql()+
					"where ci.invoice_ref = '"+ds.getInvNo()+"' ";
			RowMapper<ArApIntegrationData> rm = new BeanPropertyRowMapper<ArApIntegrationData>(ArApIntegrationData.class);
	//		System.out.println(sql);
			List<ArApIntegrationData> result = query.query(getSql(),rm);
			if(result.size()>0){
				ArApIntegrationData d = result.get(0);
				ContractInvoice ci = ciSvc.findByApprovedInvoiceRef(d.getInvNo());
				List<ContractInvoiceDetail> cidList = cidSvc.findByContractInvoice(ci);
				
				//find all the contract cost under the inovice
				List<ContractCost> ccList = cidList.stream().map(i -> i.getContractCost()).distinct().collect(Collectors.toList());
				//find the first cost type
				//Item costType = ccList.stream().map(cc -> cc.getCostType()).findFirst().get();
				ContractCost cc = ccList.stream().findFirst().get();
				
				try {
					ds.setPhase(FinIntegrationUtil.getPhase(d.getInvType()));
					ds.setArapAccount(FinIntegrationUtil.getArApAccount(d.getDocType(), d.getInvType()));
					ds.setDescription(FinIntegrationUtil.getDescription(d,cc)); //(d.getDocType(),d.getRoleId(), d.getResourceNo(), d.getInvType(), d.getVessel()));
					
					ds.setPostFlag(PostFlagConst.Pending_File_Gen);
				} catch (FinIntegrationVesselNotDefinedException | FinIntegrationResourceRefNotDefinedException
						| FinIntegrationInvTypeNotDefinedException | FinIntegrationDocTypeNotDefinedException e) {
					ds.setPostFlag(e.getErrorCode());
				}
				try{
					invPostingEntryRepo.save(d);
				}catch(DataIntegrityViolationException de){
					de.printStackTrace();
				}
			}
		}
		
		return ret;
	}

	private String converInvIdQueryStr(Integer ... list){
		String ret ="";
		for(Integer i : list){
			ret = ret +""+i+",";
		}
		if(ret.isEmpty()){
			
		}else{
			ret.substring(0,ret.length());
		}
		return ret;
	}
	
	private String converInvNoQueryStr(List<ArApIntegrationData> list){
		String ret ="";
		for(ArApIntegrationData d : list){
			ret = ret +"'"+d.getInvNo()+"',";
		}
		if(ret.isEmpty()){
			
		}else{
			ret.substring(0,ret.length());
		}
		return ret;
	}
}
