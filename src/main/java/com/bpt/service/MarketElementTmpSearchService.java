package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.ui.view.excel.market.search.MarketElementTmpRequest;
import com.bpt.ui.view.excel.market.search.MarketElementTmpResponse;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Service
public class MarketElementTmpSearchService {

	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private UserMemeberService userMemeberService;
	@Autowired
	private ItemService itemService ;

	public List<MarketElementTmpResponse> findMarketElementTmpBySql(MarketElementTmpRequest marketElementTmpRequest, User user) {

		// 航       运
		Item itemShipping =  itemService.findById(ItemConstants.ITEM_SHIPPING_MANAGER);
		// 市       场
		Item itemMarketing = itemService.findById(ItemConstants.ITEM_ITEM_MARKETING_MANAGER);
        // 航运权限
		Integer shippingCount = userMemeberService.countByUserAndRole(user,  itemShipping);
        // 市场权限
		Integer marketingCount = userMemeberService.countByUserAndRole(user, itemMarketing);
        
		/*
		if(shippingCount==0 &&  marketingCount==0){
			return  new ArrayList<MarketElementTmpResponse>();
		}
		*/
		
		String condition = "";
		/*
		if(shippingCount > 0){
			condition += " and p.pdf_file_name is not null ";
		}
		if(marketingCount > 0){
			condition += " and p.pdf_file_name is null ";
		}
		if(shippingCount > 0 && marketingCount > 0){
			condition= "";
		}
		 */
		RowMapper<MarketElementTmpResponse> rowMappernew = 
				new BeanPropertyRowMapper<MarketElementTmpResponse>(MarketElementTmpResponse.class);

		String sql = "SELECT tmp.id elementId, tmp.element_value elementValue, tmp.element_date elementDate, "
				+ "p.index_code componentCode, p.index_name componentName "
				+ " FROM market_element_tmp tmp"
				+ " LEFT JOIN price_index p ON p.id=tmp.element_id "
				+ " WHERE 1=1 ";
		
		// 加上权限控制
		sql += condition;

		// 添加搜索条件
		if (marketElementTmpRequest != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-DD");

			if (marketElementTmpRequest.getComponentCode() != null)
				sql += "and lower(p.index_code) like '%"+ StringUtils.trimSpaces(marketElementTmpRequest.getComponentCode()).toLowerCase() +"%' ";

			if (marketElementTmpRequest.getComponentName() != null)
				sql += "and lower(p.index_name) like '%"+ StringUtils.trimSpaces(marketElementTmpRequest.getComponentName()).toLowerCase() +"%' ";

			if (marketElementTmpRequest.getElementValueMax() != null)
				sql += "and tmp.element_value <= "+ marketElementTmpRequest.getElementValueMax() +" ";

			if (marketElementTmpRequest.getElementValueMin() != null)
				sql += "and tmp.element_value >= "+ marketElementTmpRequest.getElementValueMin() +" ";

			if (marketElementTmpRequest.getElementDateStart() != null)
				sql += "and DATE_FORMAT(tmp.element_value, '%Y-%m-%d') >= "+ sdf.format(marketElementTmpRequest.getElementDateStart()) +" ";

			if (marketElementTmpRequest.getElementDateEnd() != null)
				sql += "and DATE_FORMAT(tmp.element_value, '%Y-%m-%d') <= "+ sdf.format(marketElementTmpRequest.getElementDateEnd()) +" ";
		}


		return jdbcTemplate.query(sql, rowMappernew);
	}

}
