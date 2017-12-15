package com.bpt.service;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
import com.bpt.ui.view.report.Index.IndexReportRespond;
import com.bpt.util.StringUtils;

@Repository
@Service("reportService")
public class ReportService {
	@Autowired
	private ReportRepository reportRepository;
//	@Autowired
//	private JdbcTemplate jdbcTemplate;	
	
	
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
}
