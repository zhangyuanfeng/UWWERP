package com.bpt.ui.view.physical.insurance.requestrespond;

import java.text.SimpleDateFormat;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

@Service
public class InsurqnceRequest {
	
	@Autowired
	private JdbcTemplate query;
	
	private final Logger logger = LoggerFactory.getLogger(InsurqnceRequest.class);
		
	public List<InsuranceRespond> queryInsurance(InsuranceRespond insuranceRespond){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
	String sql=  "SELECT ir.id AS insuranceId,cr.id AS resourceId, "+
            "cr.resource_ref AS resourceRef, cr.resource_ref AS resource, "+
           " case isnull(cs.insurance_cover_id) when  1 then 'No'  else 'Yes' end as preInsurance, "+
           " itt.`name` as insuranceOver, "+
           " u.userid AS userName, "+
           " s.name AS shipName, "+
           " ie.name AS traderTerms, "+
           " sell.sellterm AS sellTerms, "+
           " com.company_code as counteryParty, "+
           " ir.issue_date AS issueDate, "+
           " ir.insurance_ref AS insuranceRef, "+
           " ir.insurance_ratio AS insuranceRatio, "+
           " ir.insurance_fee AS insuranceFee, "+
           " icc.amount, "+
           " ir.payment_date AS payDate, "+
           " ir.compensate_record AS compensateRecord, "+
           " icc.invoiceRef, "+
           " icc.amount, irs.name AS status, "+
           " co.contract_id as contractRef "+
  	"FROM  insurance  ir "+
  	"LEFT JOIN contract_cost cc ON cc.id = ir.insurance_cost_id "+
   "LEFT JOIN contractresource cr ON cr.id=cc.contractresource_id "+ 
  	"LEFT JOIN (select cr.counterparty_resource, GROUP_CONCAT(item.`name` SEPARATOR '/') sellterm from contractresource cr " + 
  	" LEFT JOIN item on cr.incoterms_id = item.id where counterparty_resource is not null group by cr.counterparty_resource) sell on sell.counterparty_resource = cr.id " +
   "LEFT JOIN (SELECT c.id,c.operation_user_id,c.contract_id,c.counterparty_id,c.profit_center_id FROM contract c) co ON co.id= cc.contract_id  "+
   "LEFT JOIN user u ON u.id=co.operation_user_id "+
   "LEFT JOIN (SELECT cse.contractresource_id,cse.vessel_id,cse.insurance_cover_id FROM contract_shipment_event  cse where cse.event_id=170) cs "+
   "       ON cs.contractresource_id = cr.id "+
   "LEFT JOIN item itt on itt.id= cs.insurance_cover_id "+
   "LEFT JOIN item irs on irs.id= ir.insurance_status "+
   "LEFT JOIN ship s ON s.id=cs.vessel_id "+
   "LEFT JOIN item ie on ie.id=cr.incoterms_id "+
   "LEFT JOIN company com on com.id=co.counterparty_id "+
   "LEFT JOIN (SELECT group_concat(ci.invoice_ref separator '#') as  invoiceRef,cs.id,cs.amount "+
	"						from contract_cost cs "+
       "     LEFT JOIN contract_invoice_detail cid  on cid.cost_id=cs.id "+
        "    LEFT JOIN contract_invoice  ci on ci.id=cid.invoice_id "+
             " group by cs.id ) as icc on icc.id=ir.insurance_cost_id ";
		
		sql += " where 1=1 ";
	
		//团队
		if(insuranceRespond.getCompanyTeamId()!=null) {
			sql += " AND  co.profit_center_id = " + insuranceRespond.getCompanyTeamId()+" ";
		}
		
		if(insuranceRespond.getResourceRef()!=null){
			sql+=" and  cr.resource_ref='"+insuranceRespond.getResourceRef()+"'";
		}
		if(insuranceRespond.getPreInsurance()!=null) {
			if(insuranceRespond.getPreInsurance().equals("Yes")){
				sql+=" and  isnull(cs.insurance_cover_id)=0";
			}else
				sql+=" and  isnull(cs.insurance_cover_id)=1";
		}
		if(insuranceRespond.getContractRef()!=null){
			sql+=" and  co.contract_id='"+insuranceRespond.getContractRef()+"'";
		}
		if(insuranceRespond.getShipName()!=null){
			sql+=" and  s.name='"+insuranceRespond.getShipName()+"'";
		}
		if(insuranceRespond.getTraderTerms()!=null){
			sql+=" and  ie.name='"+insuranceRespond.getTraderTerms()+"'";
		}
		if(insuranceRespond.getCounteryParty()!=null){
			sql+=" and com.company_code='"+insuranceRespond.getCounteryParty()+"'";
		}
		if(insuranceRespond.getInvoiceRef()!=null){
			sql+=" and icc.invoiceRef like'%"+insuranceRespond.getInvoiceRef()+"%'";
		}
		if(insuranceRespond.getUserName()!=null){
			sql+=" and u.userid ='"+insuranceRespond.getUserName()+"'";
		}
		if(insuranceRespond.getInsuranceRef()!=null){
			sql+=" and ir.insurance_ref ='"+insuranceRespond.getInsuranceRef()+"'";
		}
		
		if(insuranceRespond.getIssueDateFrom()!=null){
			sql+=" and ir.issue_date >='"+sdf.format(insuranceRespond.getIssueDateFrom())+"'";
		}
		if(insuranceRespond.getIssueDateTo()!=null){
			sql+=" and ir.issue_date <='"+sdf.format(insuranceRespond.getIssueDateTo())+"'";
		}
		if(insuranceRespond.getPayDateFrom()!=null){
			sql+=" and ir.payment_date >='"+sdf.format(insuranceRespond.getPayDateFrom())+"'";
		}
		if(insuranceRespond.getPaydateTo()!=null){
			sql+=" and ir.payment_date <='"+sdf.format(insuranceRespond.getPaydateTo())+"'";
		}
		
		
		

		RowMapper<InsuranceRespond> rm = new BeanPropertyRowMapper<InsuranceRespond>(InsuranceRespond.class);		
		//logger.debug(sql);
		
		return query.query(sql, rm);

		
	}
}
