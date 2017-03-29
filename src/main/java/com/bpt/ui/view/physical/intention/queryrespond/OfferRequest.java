package com.bpt.ui.view.physical.intention.queryrespond;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

@Service
public class OfferRequest {

	@Autowired
	private JdbcTemplate query;

	public List<OfferRespond> queryOffer(OfferRespond respondOffer) {
		String sql = "select c.id as contractId, " + " cr.id as contractResourceId, "
				+ " c.contract_id as contractRef, " + " cs.status_name as statusName,"
				+ " u.userid as operationUser," + " cr.resource_ref as contractResourceRef,"
				+ " co.company_code as offerCounterparty," + " i.name as commodity,  " + " cr.quantity,"
				+ " cr.unit_price as price, " + " c.offer_date as offerDate" + " from contract c "
				+ " left join contractresource cr on c.id=cr.contract_id"
				+ " left join contract_status cs on cs.id=c.status_id"
				+ " left join `user` u on u.id=c.operation_user_id"
				+ " left join  company  co on co.id=c.offer_counterparty_id"
				+ " left join commodity cm on cm.id=cr.commodity_id "
				+ " left join item i on i.id=cm.group_id "
			    + " where  cs.status_name like 'Offer%' ";
		
		if(respondOffer!=null){

			if(respondOffer.getStatusName()!=null){
				sql=sql+"and cs.status_name='"+respondOffer.getStatusName()+"'";
			}

			if(respondOffer.getContractRef()!=null){
				sql=sql+"and c.contract_id='"+respondOffer.getContractRef()+"'";
			}

			if(respondOffer.getContractResourceRef()!=null){
				sql=sql+"and cr.resource_ref='"+respondOffer.getContractResourceRef()+"'";
			}

			if(respondOffer.getOfferCounterparty()!=null){
				sql=sql+"and co.company_code='"+respondOffer.getOfferCounterparty()+"'";				
			}

			if(respondOffer.getOperationUser()!=null){
				sql=sql+"and u.userid ='"+respondOffer.getOperationUser()+"'";	
			}
			if(respondOffer.getCommodity()!=null){
				sql=sql+"and i.name ='"+respondOffer.getCommodity()+"'";	
			}
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			if(respondOffer.getFormdate()!=null){
				sql=sql+"and c.offer_date >='"+sdf.format(respondOffer.getFormdate())+"'";	
			}
			if(respondOffer.getToDate()!=null){
				sql=sql+"and c.offer_date <='"+sdf.format(respondOffer.getToDate())+"'";	
			}
			
	}
		
        System.out.println(sql);
		RowMapper<OfferRespond> rm = new BeanPropertyRowMapper<OfferRespond>(OfferRespond.class);
		return query.query(sql, rm);
	}

}
