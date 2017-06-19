package com.bpt.fin.integration;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.Ladingbill;

@Service
public class InvPostingEntryService {
	@Autowired 
	private InvPostingEntryRepo invPostingEntryRepo;
	@Autowired
	private JdbcTemplate query;
	
	public void save(ArApIntegrationData data) {
		invPostingEntryRepo.save(data);
	}

	public Vector<ArApIntegrationData> findByInvDate(Date invDate){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Vector result = new Vector();
		String sql = "SELECT "+
						"ci.id, "+
						"pr.name, "+
						"ci.create_date, "+
						"ci.invoice_ref, "+
						"res_ref.resource_ref, "+
						"res_ref.role_id, "+
						"case when res_ref.role_id = 1 then c.supplier_code else NULL end as supplier, "+
						"case when res_ref.role_id = 2 then c.cutomer_code else null end as customer, "+
						"inv_type.name as inv_type, "+  
						// description generate by method"-- '' as description, -- todo "+
						"ccy.`name`, "+
						"1.0 as exchangeRate, "+
						"ci.amount as originalAMT, "+
						"0.00 as originalTaxAMT, "+
						"ci.amount as originalAMTExTax, "+
						"ci.amount as localAMT, "+
						"0.00 as localTaxAMT, "+
						"ci.amount as localAMTExTax, "+
						"ifnull(res_ref.blqty,0) as qty, "+
						//arapaccount generate by method "-- '' as arapacount, -- todo "+
						"'' as taxaccount, "+
						"null as oppositeaccount, "+
						//phase generate by method "-- ci.invoice_type_id as phase, -- todo "+
						"'' as exInvNo, "+
						"null as exinvamt, "+
						"'M' as action "+
						"FROM "+
						"contract_invoice ci "+ 
						"join item s on s.id = ci.invoice_status_id and s.`name` = 'Approved' "+
						"join item_group ig on s.group_id = ig.id and ig.group_name = 'Invoice Status' "+
						"join item pr on pr.id = ci.payment_role "+
						"left join (select ci.id,cr.resource_ref,contract.role_id,sum(lb.weight) as blqty from contract_invoice ci "+ 
						"join contract_invoice_detail cid on ci.id = cid.invoice_id "+
						"join contract_cost cc on cc.id = cid.cost_id "+
						"join contractresource cr on cr.id = cc.contractresource_id "+
						"join contract contract on contract.id = cr.contract_id "+
						"join item s on s.id = ci.invoice_status_id and s.`name` = 'Approved' "+
						"join item_group ig on s.group_id = ig.id and ig.group_name = 'Invoice Status' "+
						"left join bl_resource_mapping blm on blm.resource_id = cr.id "+
						"left join ladingbill lb on lb.id = blm.bl_id "+
						"group by ci.id,cr.resource_ref,contract.role_id) res_ref on res_ref.id = ci.id "+ 
						"join company c on c.id = ci.counterparty_id "+
						"-- currency "+
						"join item ccy on ccy.id = ci.currency "+
						"join item inv_type on inv_type.id = ci.invoice_type_id "+
						"where ci.create_date = '"+sdf.format(invDate)+"'";
		query.query
		return result;
	}

	private String getArApAccount(String docType, String invType){
		String ret = null;
		
		return ret;
	}
}
