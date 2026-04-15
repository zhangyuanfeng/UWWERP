package com.bpt.service;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.repository.ReportRepository;
import com.bpt.ui.view.report.Position.PositionRequest;
import com.bpt.ui.view.report.remindtask.RemindTaskResponse;
import com.bpt.ui.view.report.vesselMovement.VesselLaycanResponse;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnBLResponse;
import com.bpt.ui.view.report.CompanyRisk.CompanyRiskResponse;
import com.bpt.ui.view.report.Index.IndexReportRespond;
import com.bpt.ui.view.report.MonthIndex.MonthIndexReportRespond;
import com.bpt.util.StringUtils;

@Repository
@Service("reportService")
public class ReportService {
	@Autowired
	private ReportRepository reportRepository;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;	
		
	/**
	 * sql语句存放路径
	 */
	private static final String PATH = Thread.currentThread().getContextClassLoader().getResource("").toString()
			.replace("file:", "") + File.separator;
	
	public String getSQL(String fileName){
		String path = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		return path;
	}
	
	public List<Map<String, Object>>  findMapObjBySQL(String SQL){
		return reportRepository.findMapObj(SQL);
	}

	public List<Map<String, Object>> findMapObj(String fileName) {
		String path = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		return reportRepository.findMapObj(path);
	}
	
	public List<RemindTaskResponse> findRemindTaskMapObj(String fileName){
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		RowMapper<RemindTaskResponse> rowMapper = new BeanPropertyRowMapper<>(RemindTaskResponse.class);
		return jdbcTemplate.query(sql,rowMapper);
	}
	
	public List<CompanyRiskResponse> findCompanyRiskMapObj(String fileName){
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		RowMapper<CompanyRiskResponse> rowMapper = new BeanPropertyRowMapper<>(CompanyRiskResponse.class);
		return jdbcTemplate.query(sql,rowMapper);
	}
	
	public List<Map<String, Object>> findMonthlyPNL(String fileName,String Month,String Year){
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");	
		sql = sql + "AND ( "+
				"((MONTH(crf.qp_end_time) = "+Month+" AND YEAR(crf.qp_end_time) = "+Year+") "+
				"		AND "+
				"		( sell.Sell_To is null OR sell.has_qp = 0 OR (MONTH(sell.qp_end_time) <= "+Month+" AND YEAR(sell.qp_end_time) = "+Year+")"+
				"			OR YEAR(sell.qp_end_time) < "+Year+")) "+
				"	OR "+
				"	(((MONTH(sell.qp_end_time) = "+Month+" AND YEAR(sell.qp_end_time) = "+Year+") OR "+
				"		(sell.has_qp = 0 AND MONTH(sell.Sell_Date) = "+Month+" AND YEAR(sell.Sell_Date) = "+Year+")) "+
				"		AND (crf.has_qp = 0 or (MONTH(crf.qp_end_time) <= "+Month+" AND YEAR(crf.qp_end_time) = "+Year+")"+
				"		OR YEAR(crf.qp_end_time) < "+Year+")) "+
				"	OR "+
				"	(crf.has_qp = 0 AND (sell.has_qp = 0 or sell.Sell_To is null ) AND (MONTH(IFNULL(bls.issue_date,contractresource.laycan_end_date)) = "+Month+" AND YEAR(IFNULL(bls.issue_date,contractresource.laycan_end_date)) = "+Year+")) "+
				")";
		System.out.println("SQL:"+sql);
		return reportRepository.findMapObj(sql);
	}

	public List<VesselLaycanResponse> findLaycanMapObj(String fileName,String status) {
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		StringBuffer whereSql = new StringBuffer("");
		if(status!=null && status.equalsIgnoreCase("Pending")){
			whereSql.append(" where report_completed.key_comment is null ");
		}else if(status!=null && status.equalsIgnoreCase("Confirmed")){
			whereSql.append(" where report_completed.key_comment = 'Completed' ");
		}
		RowMapper<VesselLaycanResponse> rowMapper = new BeanPropertyRowMapper<>(VesselLaycanResponse.class);
		return jdbcTemplate.query(sql+whereSql.toString(),rowMapper);
	}
	
	
	public List<Map<String, Object>> findPositionMapObj(String fileName,PositionRequest positionRequest) {
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		StringBuffer whereSql = new StringBuffer("");
		if (positionRequest != null) {
			if(positionRequest.getCommodity()!=null&&positionRequest.getCommodity().size()>0){
				StringBuffer ids=new StringBuffer("");
				int flag=0;
				for(Commodity c:positionRequest.getCommodity()){
					if(flag==positionRequest.getCommodity().size()-1){
						ids.append(c.getId());
					}else{
						ids.append(c.getId()+",");
					}
					flag++;
				}
				whereSql.append(" AND cr.commodity_id in ("+ids+") ");
			}
			if(positionRequest.getCommodityGroup()!=null&&positionRequest.getCommodityGroup().size()>0){
				StringBuffer ids=new StringBuffer("");
				int flag=0;
				for(Item c:positionRequest.getCommodityGroup()){
					if(flag==positionRequest.getCommodityGroup().size()-1){
						ids.append(c.getId());
					}else{
						ids.append(c.getId()+",");
					}
					flag++;
				}
				whereSql.append(" AND cr.group_id in ("+ids+") ");
			}
			if(positionRequest.getCounterpartyBuyer()!=null&&positionRequest.getCounterpartyBuyer().size()>0){
				StringBuffer ids=new StringBuffer("");
				int flag=0;
				for(Company c:positionRequest.getCounterpartyBuyer()){
					if(flag==positionRequest.getCounterpartyBuyer().size()-1){
						ids.append(c.getId());
					}else{
						ids.append(c.getId()+",");
					}
					flag++;
				}
				whereSql.append(" AND cr.buyer in ("+ids+") ");
			}
			if(positionRequest.getCounterpartySeller()!=null&&positionRequest.getCounterpartySeller().size()>0){
				StringBuffer ids=new StringBuffer("");
				int flag=0;
				for(Company c:positionRequest.getCounterpartySeller()){
					if(flag==positionRequest.getCounterpartySeller().size()-1){
						ids.append(c.getId());
					}else{
						ids.append(c.getId()+",");
					}
					flag++;
				}
				whereSql.append(" AND cr.seller in ("+ids+") ");
			}
			if(positionRequest.getProfitCenter()!=null&&positionRequest.getProfitCenter().size()>0){
				StringBuffer ids=new StringBuffer("");
				int flag=0;
				for(CompanyTeam c:positionRequest.getProfitCenter()){
					if(flag==positionRequest.getProfitCenter().size()-1){
						ids.append(c.getId());
					}else{
						ids.append(c.getId()+",");
					}
					flag++;
				}
				whereSql.append(" AND cr.group_id in ("+ids+") ");
			}
			if(positionRequest.getQpMonthStart()!=null){
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				whereSql.append(" AND crf.qp_start_time >= '"+ formatter.format(positionRequest.getQpMonthStart())+"' ");
			}
			if(positionRequest.getQpMonthEnd()!=null){
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				whereSql.append(" AND crf.qp_start_time <= '"+ formatter.format(positionRequest.getQpMonthEnd())+"' ");
			}

		}
		return reportRepository.findMapObj(sql+whereSql.toString()+" ORDER BY qpDate DESC");
	}
	
	public List<Map<String, Object>> findIndexObj(String fileName, IndexReportRespond indexReportRespond) {
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		if(indexReportRespond.getStartDate()!=null){
			String yymmdd = sdf.format(indexReportRespond.getStartDate());
			sql = sql + " and market_element_data.element_date >= str_to_date('"+yymmdd+"','%Y-%m-%d')";
		}
		if(indexReportRespond.getEndDate()!=null){
			
			String yymmdd = sdf.format(indexReportRespond.getEndDate());
			sql = sql + " and market_element_data.element_date <= str_to_date('"+yymmdd+"','%Y-%m-%d')";
		}
		return reportRepository.findIndexObj(sql,indexReportRespond);
	}
	
	public List<Map<String, Object>> findIndexObj(String fileName, MonthIndexReportRespond indexReportRespond) {
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		if(indexReportRespond.getStartDate()!=null){
			String yymmdd = sdf.format(indexReportRespond.getStartDate());
			sql = sql + " and market_element_data.element_date >= str_to_date('"+yymmdd+"','%Y-%m-%d')";
		}
		if(indexReportRespond.getEndDate()!=null){
			GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
			gcLast.setTime(indexReportRespond.getEndDate());
			gcLast.add(Calendar.MONTH, 1);
			gcLast.set(Calendar.DAY_OF_MONTH, 1);
			String yymmdd = sdf.format(gcLast.getTime());
			sql = sql + " and market_element_data.element_date < str_to_date('"+yymmdd+"','%Y-%m-%d')";
		}
		sql = sql + " GROUP BY DATE_FORMAT(market_element_data.element_date,'%Y-%m'),price_index.index_code ";
		System.out.println(sql);
		return reportRepository.findIndexObj(sql,indexReportRespond);
	}

	public List<String> findIndexDesc() {
		String sql=" SELECT DISTINCT"+
				" (price_index.index_desc) AS 'index_desc'"+
				" FROM"+
				" price_index"+
				" WHERE"+
				" price_index.index_type_id = 14"+
				" AND price_index.index_desc IS NOT NULL"+
				" AND price_index.index_desc != ''";
		return reportRepository.findIndexDesc(sql);
	}
	
	public List<String> findCommodityIndexDesc(List<Commodity> commodityList) {
		if(commodityList.size() > 0) {
			String commodityId = "(";
			for(Commodity com:commodityList) {
				commodityId = commodityId + com.getId() + ",";
			}
			
			//去掉最后一个，
			commodityId = commodityId.substring(0,commodityId.length()-1);
			commodityId = commodityId + ")";
			
			String sql = "select distinct pri.index_code from commodity c " + 
					"LEFT JOIN commodity_typical_value ctv on c.id = ctv.commodity_id " + 
					"LEFT JOIN price_index pri on pri.id = ctv.parameter_code_id WHERE pri.index_code is not null  " ;
			sql = sql + " AND c.id in "+commodityId +" order by pri.index_type_id,pri.id ";
			
			System.out.println("SQL"+sql);
			
			return jdbcTemplate.queryForList(sql,String.class);
		}else {
			return new Vector();
		}
	}

	public List<Map<String, Object>> findCommodityIndexObj(List<Commodity> commodityList) {
		if(commodityList.size() > 0) {
			String commodityId = "(";
			for(Commodity com:commodityList) {
				commodityId = commodityId + com.getId() + ",";
			}
			
			//去掉最后一个，
			commodityId = commodityId.substring(0,commodityId.length()-1);
			commodityId = commodityId + ")";
			
			String sql = "select c.cn_name,pri.index_code,ctv.min_value,ctv.max_value,ctv.standard_value,lp.lp_value,dp.dp_value from commodity c " + 
					"LEFT JOIN commodity_typical_value ctv on c.id = ctv.commodity_id " + 
					"LEFT JOIN price_index pri on pri.id = ctv.parameter_code_id " + 
					"LEFT JOIN (select cr.commodity_id,rc.component_id,ROUND(AVG(rc.`value`),4) lp_value from resource_component rc  " + 
					"LEFT JOIN contractresource cr on rc.contractresource_id = cr.id " + 
					"where rc.component_value_stage like '%Load%' AND rc.`value` is not null GROUP BY cr.commodity_id,rc.component_id) lp on lp.commodity_id = c.id and lp.component_id = ctv.parameter_code_id " + 
					"LEFT JOIN (select cr.commodity_id,rc.component_id,ROUND(AVG(rc.`value`),4) dp_value from resource_component rc " + 
					"LEFT JOIN contractresource cr on rc.contractresource_id = cr.id " + 
					"where rc.component_value_stage like '%Disport%' AND rc.`value` is not null GROUP BY cr.commodity_id,rc.component_id) dp on dp.commodity_id = c.id and dp.component_id = ctv.parameter_code_id ";
			sql = sql + " where pri.index_code is not null AND c.id in "+commodityId;
			
			return reportRepository.findMapObj(sql);
		}else {
			return new ArrayList<Map<String, Object>>();
		}
	}
	
	public List<Map<String, Object>> findWorkLoad(Date start,Date end){
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		
		String startDay = sdf.format(start);
		
		String endDay = sdf.format(end);
		
		String sql = "select distinct u.userid,impC.amount as impC, expC.amount as expC, expiC.amount as expIC, ilc.amount iLC, elc.amount as eLC, eilc.amount as eiLC, da.amount as da, ii.amount as iI, ei.amount as eI, eii.amount as eiI from `user` u " + 
				"LEFT JOIN user_memeber um on um.user_id = u.id   " + 
				"LEFT JOIN (select operation_user_id,count(c.id) amount from contract c left join contract_status cs on cs.id = c.status_id " + 
				"where c.role_id = 1 and cs.active_resource_flag >= 0 and c.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and c.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')  " + 
				"group by operation_user_id) impC on impC.operation_user_id = u.id " + 
				"LEFT JOIN (select operation_user_id,count(c.id) amount from contract c left join contract_status cs on cs.id = c.status_id " + 
				"where c.role_id = 2 and cs.active_resource_flag >= 0 and c.counterparty_id not in (2,1245,74,409,11,2332,2202,2632,2457,2928,2943) and c.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and c.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')  " + 
				"group by operation_user_id) expC on expC.operation_user_id = u.id " + 
				"LEFT JOIN (select operation_user_id,count(c.id) amount from contract c left join contract_status cs on cs.id = c.status_id " + 
				"where c.role_id = 2 and cs.active_resource_flag >= 0 and c.counterparty_id in (2,1245,74,409,11,2332,2202,2632,2457,2928,2943) and c.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and c.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')  " + 
				"group by operation_user_id) expiC on expiC.operation_user_id = u.id " + 
				"LEFT JOIN (select lc.create_by,count(id) as amount from letterofcredit lc  " + 
				"where lc.status_id != 123 and lc.imported = 'Import' and lc.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and lc.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')  " + 
				"GROUP BY lc.create_by ) ilc on ilc.create_by = u.id " + 
				"LEFT JOIN (select lc.create_by,count(id) as amount from letterofcredit lc  " + 
				"where lc.status_id != 123 and lc.imported = 'Export' and lc.counterparty_id not in (2,1245,74,409,11,2332,2202,2632,2457,2928,2943)  and lc.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and lc.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')  " + 
				"GROUP BY lc.create_by ) elc on elc.create_by = u.id " + 
				"LEFT JOIN (select lc.create_by,count(id) as amount from letterofcredit lc  " + 
				"where lc.status_id != 123 and lc.imported = 'Export' and lc.counterparty_id in (2,1245,74,409,11,2332,2202,2632,2457,2928,2943)  and lc.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and lc.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')  " + 
				"GROUP BY lc.create_by ) eilc on eilc.create_by = u.id " + 
				"LEFT JOIN (select update_by, count(1) as amount from contract_payment cp " + 
				"where cp.payment_term in (395,527) and cp.payment_status = 38 and cp.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and cp.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')   " + 
				"GROUP BY update_by) da on da.update_by = u.id " + 
				"LEFT JOIN (select ci.create_by,count(distinct ci.contract_id,ci.invoice_type_id) as amount from contract_invoice ci LEFT JOIN contract c on ci.contract_id = c.id " + 
				"where ci.invoice_status_id in (62,63,64,65) and c.role_id = 1 AND ci.invoice_type_id in (140,141,155,156) and ci.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and ci.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')   " + 
				"GROUP BY ci.create_by) ii on ii.create_by = u.id " + 
				"LEFT JOIN (select ci.create_by,count(distinct ci.contract_id,ci.invoice_type_id) as amount from contract_invoice ci LEFT JOIN contract c on ci.contract_id = c.id " + 
				"where ci.invoice_status_id in (62,63,64,65) and c.role_id = 2 AND ci.invoice_type_id in (140,141,155,156) and c.counterparty_id not in (2,1245,74,409,11,2332,2202,2632,2457,2928,2943) and ci.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and ci.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')   " + 
				"GROUP BY ci.create_by) ei on ei.create_by = u.id " + 
				"LEFT JOIN (select ci.create_by,count(distinct ci.contract_id,ci.invoice_type_id) as amount from contract_invoice ci LEFT JOIN contract c on ci.contract_id = c.id " + 
				"where ci.invoice_status_id in (62,63,64,65) and c.role_id = 2 AND ci.invoice_type_id in (140,141,155,156) and c.counterparty_id in (2,1245,74,409,11,2332,2202,2632,2457,2928,2943) and ci.create_time > STR_TO_DATE('"+startDay+"','%d/%m/%Y') and ci.create_time < STR_TO_DATE('"+endDay+"','%d/%m/%Y')   " + 
				"GROUP BY ci.create_by) eii on eii.create_by = u.id " + 
				"where ((um.team_id = 23 and um.role_id = 51) or u.id = 129 or u.id = 130 ) and u.is_actived = 1";
		
		System.out.println("SQL:"+sql);
		
		return reportRepository.findMapObj(sql);
	}
	
	public List<Map<String, Object>>  findMapObjByTTOutstanding(String SQL){
		List<Map<String, Object>> datas = reportRepository.findMapObj(SQL);
		
		for(Map<String, Object> obj:datas) {
			Date updateTime = (Date) obj.get("update_time");
			String description = (String) obj.get("description");
			String invoiceType = (String) obj.get("name");
			if (updateTime == null) {
				continue;
			}
			
			int dayadd = 0;
			
			if(description == null) {
				dayadd = 0 ; 
			}else if(description.equalsIgnoreCase("VALE巴西")||
					description.equalsIgnoreCase("BHP澳洲")) {
				dayadd = 30 ; 
			}else if(description.equalsIgnoreCase("ATLAS澳洲")||
					description.equalsIgnoreCase("CSN巴西")||
					description.equalsIgnoreCase("印尼铁矿")) {
				if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
					dayadd = 0 ; 
				}else {
					dayadd = 30 ; 
				}
			}else if(description.equalsIgnoreCase("力拓澳洲")) {
				dayadd = 7 ; 
			}else if(description.equalsIgnoreCase("南非KBH")||
					description.equalsIgnoreCase("卡拉拉澳洲")||
					description.equalsIgnoreCase("印度球团")||
					description.equalsIgnoreCase("铬矿")) {
				if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
					dayadd = 0 ; 
				}else {
					dayadd = 7 ; 
				}
			}else if(description.equalsIgnoreCase("PMI澳洲")||
					description.equalsIgnoreCase("磁铁矿")) {
				if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
					dayadd = 0 ; 
				}else {
					dayadd = 9 ; 
				}
			}else if(description.equalsIgnoreCase("英美资源")||
					description.equalsIgnoreCase("煤炭")||
					description.equalsIgnoreCase("印度粉块")||
					description.equalsIgnoreCase("乌克兰铁矿")) {
				if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
					dayadd = 0 ; 
				}else {
					dayadd = 10 ; 
				}
			}else if(description.equalsIgnoreCase("智利铁矿")||
					description.equalsIgnoreCase("PMC南非")||
					description.equalsIgnoreCase("锰矿")||
					description.equalsIgnoreCase("sedibeng南非")) {
				if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
					dayadd = 0 ; 
				}else {
					dayadd = 14 ; 
				}
			}else if(description.equalsIgnoreCase("托克巴西")) {
				if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
					dayadd = 7 ; 
				}else {
					dayadd = 5 ; 
				}
			}else if(description.equalsIgnoreCase("加拿大铁矿")) {
				if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
					dayadd = 14 ; 
				}else {
					dayadd = 9 ; 
				}
			}else if(description.equalsIgnoreCase("FMG澳洲")) {
				if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
					dayadd = 20 ; 
				}else {
					dayadd = 14 ; 
				}
			}else if(description.equalsIgnoreCase("ROY澳洲")) {
				dayadd = 20 ; 
			}
			
			Calendar c = Calendar.getInstance();
			c.setTime(updateTime);
			c.add(Calendar.DATE, dayadd);  // number of days to add
			obj.put("update_time",c.getTime());
		}
		
		return datas;
	}
	
	
}
