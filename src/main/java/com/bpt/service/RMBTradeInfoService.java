package com.bpt.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contractresource;
import com.bpt.entity.RMBTradeInfo;
import com.bpt.entity.RMBUSD;
import com.bpt.repository.RMBTradeInfoRepository;
import com.bpt.repository.RMBUSDRepository;
import com.bpt.repositorySHARE.RMBUSDShareRepository;
import com.bpt.ui.view.excel.tradeinfo.TradeInfoResponse;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.util.ObjectUtils;

@Service
public class RMBTradeInfoService {

	
	@Autowired
	private RMBTradeInfoRepository rmbTradeInfoRepository;

	@Autowired
	private JdbcTemplate query;
	
	public RMBTradeInfo findById(int id) {
		return rmbTradeInfoRepository.findById(id);
	}

	public RMBTradeInfo save(RMBTradeInfo rmbTradeInfo) {

		return rmbTradeInfoRepository.save(rmbTradeInfo);
	}

	public void save(List<RMBTradeInfo> tmpList) {
		rmbTradeInfoRepository.save(tmpList);
	}
	
	public void delete(RMBTradeInfo rmbTradeInfo) {
		rmbTradeInfoRepository.delete(rmbTradeInfo);
	}
	
	public List<RMBTradeInfo> findAll() {
		return rmbTradeInfoRepository.findAll();
	}

	public	List<RMBTradeInfo> findByTradeDate(Date date) {
		return rmbTradeInfoRepository.findByTradeDate(date);
	}

	public RMBTradeInfo findByResourceAndTradeDateAndBuyerAndPortAndPrice(Contractresource resource,Date tradeDate,String buyer,String port,BigDecimal price) {
		return rmbTradeInfoRepository.findByResourceAndTradeDateAndBuyerAndPortAndPrice(resource, tradeDate, buyer, port, price);
	}
	
	public List<TradeInfoResponse> queryTradeInfo() {
		RowMapper<TradeInfoResponse> rm = new BeanPropertyRowMapper<TradeInfoResponse>(TradeInfoResponse.class);
		
		String sql = "select rti.id, ct.team_name profitCenter,cr.resource_ref resourceRef, " + 
				"rti.buyer,rti.`port`,rti.trade_date tradeDate, commodity.cn_name commodityName, " + 
				"rti.price rmbPrice,rmb_usd.middle_rate rate ,ROUND(((rti.price-IFNULL(port_charge.port_charge,30))/1.13)*100/rmb_usd.middle_rate,4) usd_price, " + 
				"crf.final_unit_price importPrice ,rti.qty, IFNULL(lq.value,dx.`value`) water," + 
				"ROUND((ROUND(((rti.price- IFNULL(port_charge.port_charge,30))/1.13)*100/rmb_usd.middle_rate,4) - crf.final_unit_price*(100- IFNULL(lq.value,dx.`value`))/100 - IFNULL(crf.freight_unit_price,0))* rti.qty,2) AS profit " + 
				"from rmb_trade_info rti  " + 
				"LEFT JOIN contractresource cr on cr.id = rti.resource_id " + 
				"LEFT JOIN port_charge on port_charge.port_name = rti.port " +
				"LEFT JOIN commodity on commodity.id = cr.commodity_id "+
				"LEFT JOIN contract c on c.id = cr.contract_id " + 
				"LEFT JOIN company_team ct on ct.id = c.profit_center_id " + 
				"LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = rti.resource_id " + 
				"LEFT JOIN rmb_usd on rmb_usd.date = rti.trade_date " + 
				"LEFT JOIN (select component_id,`value`,rc.contractresource_id from  " + 
				"	resource_component rc WHERE rc.component_value_stage LIKE '%|Load|%' " + 
				"	AND rc.component_id = 9 GROUP BY rc.contractresource_id) lq ON lq.contractresource_id = rti.resource_id " + 
				"LEFT JOIN (select component_id,`value`,rc.contractresource_id from  " + 
				"	resource_component rc WHERE rc.component_value_stage LIKE 'Contract Value' " + 
				"	AND rc.component_id = 9 GROUP BY rc.contractresource_id) dx ON dx.contractresource_id = rti.resource_id";
		
	
		return query.query(sql, rm);
	}
	
	public List<TradeInfoResponse> queryRGLTradeInfo() {
		RowMapper<TradeInfoResponse> rm = new BeanPropertyRowMapper<TradeInfoResponse>(TradeInfoResponse.class);
		
		String sql =" select rti.id, ct.team_name profitCenter,cr.resource_ref resourceRef,   "+
				" rti.buyer,rti.`port`,rti.trade_date tradeDate, commodity.cn_name commodityName,   "+
				" rti.price rmbPrice,rmb_usd.middle_rate rate ,ROUND(((rti.price-IFNULL(port_charge.port_charge,30))/1.13)*100/rmb_usd.middle_rate,4) usd_price,  "+
				" crf.final_unit_price importPrice ,rti.qty, IFNULL(lq.value,dx.`value`) water,  "+
				" ROUND((ROUND(((rti.price- IFNULL(port_charge.port_charge,30))/1.13)*100/rmb_usd.middle_rate,4) - crf.final_unit_price*(100- IFNULL(lq.value,dx.`value`))/100 - IFNULL(crf.freight_unit_price,0))* rti.qty,2) AS profit "+ 
				" from contractresource cr  "+
				" LEFT JOIN contractresource scr on scr.counterparty_resource = cr.id "+
				" LEFT JOIN contract sc on sc.id = scr.contract_id "+
				" LEFT JOIN rmb_trade_info rti on cr.id = rti.resource_id "+
				" LEFT JOIN port_charge on port_charge.port_name = rti.port  "+
				" LEFT JOIN commodity on commodity.id = cr.commodity_id "+
				" LEFT JOIN contract c on c.id = cr.contract_id   "+
				" LEFT JOIN company_team ct on ct.id = c.profit_center_id  "+
				" LEFT JOIN contract_resource_forcast crf on crf.contract_resource_id = rti.resource_id "+  
				" LEFT JOIN rmb_usd on rmb_usd.date = rti.trade_date  "+ 
				" LEFT JOIN (select component_id,`value`,rc.contractresource_id from  "+  
				" 	resource_component rc WHERE rc.component_value_stage LIKE '%|Load|%' "+  
				" 	AND rc.component_id = 9 GROUP BY rc.contractresource_id) lq ON lq.contractresource_id = rti.resource_id "+ 
				" LEFT JOIN (select component_id,`value`,rc.contractresource_id from    "+
				" 	resource_component rc WHERE rc.component_value_stage LIKE 'Contract Value'   "+
				" 	AND rc.component_id = 9 GROUP BY rc.contractresource_id) dx ON dx.contractresource_id = rti.resource_id "+
				" WHERE sc.counterparty_id in (2,2249,2457,2632,2573,2720,74,369,2628,2649,2758) and (cr.resource_ref like 'P19%' OR cr.resource_ref like 'P20%' ) "+
				" AND sc.status_id NOT IN ('8','9','10','11','12','13','24','1','3','7')";
		
	
		return query.query(sql, rm);
	}
}
