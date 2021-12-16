package com.bpt.ui.view.report.Resource.Search;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.User;
import com.bpt.repository.ReportRepository;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.report.Resource.resourceResponse;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;

@Service
public class ResourceReportRequest {

	@Autowired
	private ReportRepository reportRepository;
	
	@Autowired
	private JdbcTemplate query;

	private static final String PATH = Thread.currentThread().getContextClassLoader().getResource("").toString()
			.replace("file:", "") + File.separator;
	
	public List<resourceResponse> queryResponseContract(ResourceReportRespond resourceReportRespond) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat sdfYYMM = new SimpleDateFormat("yyMM");
		String fileName = StringConstants.ResourceDebug_Report_Query;
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");

		sql = sql + " where 1=1 AND (contractresource.resource_ref  LIKE 'P1%' OR contractresource.resource_ref  LIKE 'P2%' "
				+ "OR contractresource.resource_ref  LIKE 'BP1%' OR contractresource.resource_ref  LIKE 'BP2%' )";

		sql += " and contractall.profit_center_id != 41 and contractall.profit_center_id != 42 and ( " + getCurrentUser().getId()
				+ " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = contractall.profit_center_id or team_id = contractall.cost_center ) ) ";

		RowMapper<resourceResponse> rm = new BeanPropertyRowMapper<resourceResponse>(resourceResponse.class);
		
		if (resourceReportRespond == null) {
			return query.query(sql, rm);
		}

		if (resourceReportRespond.getContractRef() != null) {
			sql = sql + " and (cpidTocsid.contract_id like '" + resourceReportRespond.getContractRef()
					+ "%' or contractall.contract_id like '" + resourceReportRespond.getContractRef() + "%')";
		}

		if (resourceReportRespond.getContractResourceRef() != null) {
			sql = sql + " and contractresource.resource_ref like '" + resourceReportRespond.getContractResourceRef()
					+ "%'";
		}

		if (resourceReportRespond.getCommodity() != null) {
			sql = sql + " and commodity.group_id = " + resourceReportRespond.getCommodity().getId();
		}

		if (resourceReportRespond.getCommodityGroup() != null) {
			sql = sql + " and commodity.description = '" + resourceReportRespond.getCommodityGroup() + "'";
		}

		if (resourceReportRespond.getCounterParty() != null) {
			sql = sql + " and (cpidTocsid.counterparty_id = " + resourceReportRespond.getCounterParty().getId()
					+ "  or contractall.counterparty_id = " + resourceReportRespond.getCounterParty().getId() + " )";
		}

		if (resourceReportRespond.getRegardAs() != null) {
			sql = sql + " and (cpidTocsid.regard_counterparty_id = " + resourceReportRespond.getRegardAs().getId()
					+ "  or contractall.regard_counterparty_id = " + resourceReportRespond.getRegardAs().getId() + " )";
		}

		if (resourceReportRespond.getOperationUser() != null) {
			sql = sql + " and (cpidTocsid.operation_user_id = " + resourceReportRespond.getOperationUser().getId()
					+ "  or contractall.operation_user_id = " + resourceReportRespond.getOperationUser().getId() + " )";
		}

		if (resourceReportRespond.getPorfitCenter() != null) {
			sql = sql + " and (cpidTocsid.profit_center_id = " + resourceReportRespond.getPorfitCenter().getId()
					+ "  or contractall.profit_center_id = " + resourceReportRespond.getPorfitCenter().getId() + " )";
		}

		if (resourceReportRespond.getSold() != null) {
			if (resourceReportRespond.getSold().equals("Sold")) {
				sql = sql + " and cpidTocsid.id is not null";
			} else {
				sql = sql + " and cpidTocsid.id is null";
			}
		}

		// 以下有点特殊，如果输入了资源月份的起始或者截至日期，则只搜索进口资源，因为出口资源没有月份标识。
		if (resourceReportRespond.getResourceMonthStart() != null) {
			String resourceMonthStart = sdfYYMM.format(resourceReportRespond.getResourceMonthStart());
			sql = sql + " and contractall.role_id = 1 and SUBSTR(contractresource.resource_ref FROM 2 FOR 4) >= '"
					+ resourceMonthStart + "'";
		}

		if (resourceReportRespond.getResourceMonthEnd() != null) {
			String resourceMonthEnd = sdfYYMM.format(resourceReportRespond.getResourceMonthEnd());
			sql = sql + " and contractall.role_id = 1 and SUBSTR(contractresource.resource_ref FROM 2 FOR 4) <= '"
					+ resourceMonthEnd + "'";
		}

		if (resourceReportRespond.getLaycanFromDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getLaycanFromDate());
			sql = sql + " and contractresource.laycan_start_date >= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getLaycanToDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getLaycanToDate());
			sql = sql + " and contractresource.laycan_start_date <= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getBlFromDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getBlFromDate());
			sql = sql + " and bls.issue_date  >= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getBlToDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getBlToDate());
			sql = sql + " and bls.issue_date  <= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getDeclearDisport() != null) {
			if (resourceReportRespond.getDeclearDisport().equalsIgnoreCase("Decleared")) {
				sql = sql + " and ddinfo.info is not null ";
			} else {
				sql = sql + " and ddinfo.info is null ";
			}
		}

		
		return query.query(sql, rm);
	}

	public List<Map<String, Object>> queryContract(ResourceReportRespond resourceReportRespond) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat sdfYYMM = new SimpleDateFormat("yyMM");
		String fileName = StringConstants.Resource_Report_Query;
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");

		sql = sql + " where 1=1 AND (contractresource.resource_ref  LIKE 'P1%' OR contractresource.resource_ref  LIKE 'P2%' "
				+ "OR contractresource.resource_ref  LIKE 'BP1%' OR contractresource.resource_ref  LIKE 'BP2%' )";

		sql += " and contractall.profit_center_id != 41 and contractall.profit_center_id != 42 and ( " + getCurrentUser().getId()
				+ " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = contractall.profit_center_id or team_id = contractall.cost_center ) ) ";

		if (resourceReportRespond == null) {
			return reportRepository.findMapObj(sql);
		}

		if (resourceReportRespond.getContractRef() != null) {
			sql = sql + " and (cpidTocsid.contract_id like '" + resourceReportRespond.getContractRef()
					+ "%' or contractall.contract_id like '" + resourceReportRespond.getContractRef() + "%')";
		}

		if (resourceReportRespond.getContractResourceRef() != null) {
			sql = sql + " and contractresource.resource_ref like '" + resourceReportRespond.getContractResourceRef()
					+ "%'";
		}

		if (resourceReportRespond.getCommodity() != null) {
			sql = sql + " and commodity.group_id = " + resourceReportRespond.getCommodity().getId();
		}

		if (resourceReportRespond.getCommodityGroup() != null) {
			sql = sql + " and commodity.description = '" + resourceReportRespond.getCommodityGroup() + "'";
		}

		if (resourceReportRespond.getCounterParty() != null) {
			sql = sql + " and (cpidTocsid.counterparty_id = " + resourceReportRespond.getCounterParty().getId()
					+ "  or contractall.counterparty_id = " + resourceReportRespond.getCounterParty().getId() + " )";
		}

		if (resourceReportRespond.getRegardAs() != null) {
			sql = sql + " and (cpidTocsid.regard_counterparty_id = " + resourceReportRespond.getRegardAs().getId()
					+ "  or contractall.regard_counterparty_id = " + resourceReportRespond.getRegardAs().getId() + " )";
		}

		if (resourceReportRespond.getOperationUser() != null) {
			sql = sql + " and (cpidTocsid.operation_user_id = " + resourceReportRespond.getOperationUser().getId()
					+ "  or contractall.operation_user_id = " + resourceReportRespond.getOperationUser().getId() + " )";
		}

		if (resourceReportRespond.getPorfitCenter() != null) {
			sql = sql + " and (cpidTocsid.profit_center_id = " + resourceReportRespond.getPorfitCenter().getId()
					+ "  or contractall.profit_center_id = " + resourceReportRespond.getPorfitCenter().getId() + " )";
		}

		if (resourceReportRespond.getSold() != null) {
			if (resourceReportRespond.getSold().equals("Sold")) {
				sql = sql + " and cpidTocsid.id is not null";
			} else {
				sql = sql + " and cpidTocsid.id is null";
			}
		}

		// 以下有点特殊，如果输入了资源月份的起始或者截至日期，则只搜索进口资源，因为出口资源没有月份标识。
		if (resourceReportRespond.getResourceMonthStart() != null) {
			String resourceMonthStart = sdfYYMM.format(resourceReportRespond.getResourceMonthStart());
			sql = sql + " and contractall.role_id = 1 and SUBSTR(contractresource.resource_ref FROM 2 FOR 4) >= '"
					+ resourceMonthStart + "'";
		}

		if (resourceReportRespond.getResourceMonthEnd() != null) {
			String resourceMonthEnd = sdfYYMM.format(resourceReportRespond.getResourceMonthEnd());
			sql = sql + " and contractall.role_id = 1 and SUBSTR(contractresource.resource_ref FROM 2 FOR 4) <= '"
					+ resourceMonthEnd + "'";
		}

		if (resourceReportRespond.getLaycanFromDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getLaycanFromDate());
			sql = sql + " and contractresource.laycan_start_date >= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getLaycanToDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getLaycanToDate());
			sql = sql + " and contractresource.laycan_start_date <= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getBlFromDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getBlFromDate());
			sql = sql + " and bls.issue_date  >= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getBlToDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getBlToDate());
			sql = sql + " and bls.issue_date  <= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getDeclearDisport() != null) {
			if (resourceReportRespond.getDeclearDisport().equalsIgnoreCase("Decleared")) {
				sql = sql + " and ddinfo.info is not null ";
			} else {
				sql = sql + " and ddinfo.info is null ";
			}
		}

		return reportRepository.findMapObj(sql);

	}

	public List<Map<String, Object>> queryAllContract(ResourceReportRespond resourceReportRespond) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat sdfYYMM = new SimpleDateFormat("yyMM");
		String fileName = StringConstants.AllResource_Report_Query;
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");

		sql = sql + " where 1=1 AND (contractresource.resource_ref  LIKE 'P1%' OR contractresource.resource_ref  LIKE 'P2%' "
				+ "OR contractresource.resource_ref  LIKE 'BP1%' OR contractresource.resource_ref  LIKE 'BP2%' )";

		sql += " and contractall.profit_center_id != 41 and contractall.profit_center_id != 42 and ( " + getCurrentUser().getId() 
				+ " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = contractall.profit_center_id or team_id = contractall.cost_center ) ) ";

		if (resourceReportRespond == null) {
			return reportRepository.findMapObj(sql);
		}

		if (resourceReportRespond.getContractRef() != null) {
			sql = sql + " and (cpidTocsid.contract_id like '" + resourceReportRespond.getContractRef()
					+ "%' or contractall.contract_id like '" + resourceReportRespond.getContractRef() + "%')";
		}

		if (resourceReportRespond.getContractResourceRef() != null) {
			sql = sql + " and contractresource.resource_ref like '" + resourceReportRespond.getContractResourceRef()
					+ "%'";
		}

		if (resourceReportRespond.getCommodity() != null) {
			sql = sql + " and commodity.group_id = " + resourceReportRespond.getCommodity().getId();
		}

		if (resourceReportRespond.getCommodityGroup() != null) {
			sql = sql + " and commodity.description = '" + resourceReportRespond.getCommodityGroup() + "'";
		}

		if (resourceReportRespond.getCounterParty() != null) {
			sql = sql + " and (cpidTocsid.counterparty_id = " + resourceReportRespond.getCounterParty().getId()
					+ "  or contractall.counterparty_id = " + resourceReportRespond.getCounterParty().getId() + " )";
		}

		if (resourceReportRespond.getRegardAs() != null) {
			sql = sql + " and (cpidTocsid.regard_counterparty_id = " + resourceReportRespond.getRegardAs().getId()
					+ "  or contractall.regard_counterparty_id = " + resourceReportRespond.getRegardAs().getId() + " )";
		}

		if (resourceReportRespond.getOperationUser() != null) {
			sql = sql + " and (cpidTocsid.operation_user_id = " + resourceReportRespond.getOperationUser().getId()
					+ "  or contractall.operation_user_id = " + resourceReportRespond.getOperationUser().getId() + " )";
		}

		if (resourceReportRespond.getPorfitCenter() != null) {
			sql = sql + " and (cpidTocsid.profit_center_id = " + resourceReportRespond.getPorfitCenter().getId()
					+ "  or contractall.profit_center_id = " + resourceReportRespond.getPorfitCenter().getId() + " )";
		}

		if (resourceReportRespond.getSold() != null) {
			if (resourceReportRespond.getSold().equals("Sold")) {
				sql = sql + " and cpidTocsid.id is not null";
			} else {
				sql = sql + " and cpidTocsid.id is null";
			}
		}

		// 以下有点特殊，如果输入了资源月份的起始或者截至日期，则只搜索进口资源，因为出口资源没有月份标识。
		if (resourceReportRespond.getResourceMonthStart() != null) {
			String resourceMonthStart = sdfYYMM.format(resourceReportRespond.getResourceMonthStart());
			sql = sql + " and contractall.role_id = 1 and SUBSTR(contractresource.resource_ref FROM 2 FOR 4) >= '"
					+ resourceMonthStart + "'";
		}

		if (resourceReportRespond.getResourceMonthEnd() != null) {
			String resourceMonthEnd = sdfYYMM.format(resourceReportRespond.getResourceMonthEnd());
			sql = sql + " and contractall.role_id = 1 and SUBSTR(contractresource.resource_ref FROM 2 FOR 4) <= '"
					+ resourceMonthEnd + "'";
		}

		if (resourceReportRespond.getLaycanFromDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getLaycanFromDate());
			sql = sql + " and contractresource.laycan_start_date >= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getLaycanToDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getLaycanToDate());
			sql = sql + " and contractresource.laycan_start_date <= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getBlFromDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getBlFromDate());
			sql = sql + " and bls.issue_date  >= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getBlToDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getBlToDate());
			sql = sql + " and bls.issue_date  <= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getDeclearDisport() != null) {
			if (resourceReportRespond.getDeclearDisport().equalsIgnoreCase("Decleared")) {
				sql = sql + " and ddinfo.info is not null ";
			} else {
				sql = sql + " and ddinfo.info is null ";
			}
		}

		return reportRepository.findMapObj(sql);

	}
	
	public List<Map<String, Object>> queryAllContractWithRMB(ResourceReportRespond resourceReportRespond) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat sdfYYMM = new SimpleDateFormat("yyMM");
		String fileName = StringConstants.AllResource_Report_Query;
		String sql = StringUtils.file2String(new File(PATH + fileName), "UTF-8");

		sql = sql + " where 1=1 AND (contractresource.resource_ref  LIKE 'P1%' OR contractresource.resource_ref  LIKE 'P2%' "
				+ "OR contractresource.resource_ref  LIKE 'BP1%' OR contractresource.resource_ref  LIKE 'BP2%' )";

		sql += " and ( " + getCurrentUser().getId() 
				+ " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = contractall.profit_center_id or team_id = contractall.cost_center ) ) ";

		if (resourceReportRespond == null) {
			return reportRepository.findMapObj(sql);
		}

		if (resourceReportRespond.getContractRef() != null) {
			sql = sql + " and (cpidTocsid.contract_id like '" + resourceReportRespond.getContractRef()
					+ "%' or contractall.contract_id like '" + resourceReportRespond.getContractRef() + "%')";
		}

		if (resourceReportRespond.getContractResourceRef() != null) {
			sql = sql + " and contractresource.resource_ref like '" + resourceReportRespond.getContractResourceRef()
					+ "%'";
		}

		if (resourceReportRespond.getCommodity() != null) {
			sql = sql + " and commodity.group_id = " + resourceReportRespond.getCommodity().getId();
		}

		if (resourceReportRespond.getCommodityGroup() != null) {
			sql = sql + " and commodity.description = '" + resourceReportRespond.getCommodityGroup() + "'";
		}

		if (resourceReportRespond.getCounterParty() != null) {
			sql = sql + " and (cpidTocsid.counterparty_id = " + resourceReportRespond.getCounterParty().getId()
					+ "  or contractall.counterparty_id = " + resourceReportRespond.getCounterParty().getId() + " )";
		}

		if (resourceReportRespond.getRegardAs() != null) {
			sql = sql + " and (cpidTocsid.regard_counterparty_id = " + resourceReportRespond.getRegardAs().getId()
					+ "  or contractall.regard_counterparty_id = " + resourceReportRespond.getRegardAs().getId() + " )";
		}

		if (resourceReportRespond.getOperationUser() != null) {
			sql = sql + " and (cpidTocsid.operation_user_id = " + resourceReportRespond.getOperationUser().getId()
					+ "  or contractall.operation_user_id = " + resourceReportRespond.getOperationUser().getId() + " )";
		}

		if (resourceReportRespond.getPorfitCenter() != null) {
			sql = sql + " and (cpidTocsid.profit_center_id = " + resourceReportRespond.getPorfitCenter().getId()
					+ "  or contractall.profit_center_id = " + resourceReportRespond.getPorfitCenter().getId() + " )";
		}

		if (resourceReportRespond.getSold() != null) {
			if (resourceReportRespond.getSold().equals("Sold")) {
				sql = sql + " and cpidTocsid.id is not null";
			} else {
				sql = sql + " and cpidTocsid.id is null";
			}
		}

		// 以下有点特殊，如果输入了资源月份的起始或者截至日期，则只搜索进口资源，因为出口资源没有月份标识。
		if (resourceReportRespond.getResourceMonthStart() != null) {
			String resourceMonthStart = sdfYYMM.format(resourceReportRespond.getResourceMonthStart());
			sql = sql + " and contractall.role_id = 1 and SUBSTR(contractresource.resource_ref FROM 2 FOR 4) >= '"
					+ resourceMonthStart + "'";
		}

		if (resourceReportRespond.getResourceMonthEnd() != null) {
			String resourceMonthEnd = sdfYYMM.format(resourceReportRespond.getResourceMonthEnd());
			sql = sql + " and contractall.role_id = 1 and SUBSTR(contractresource.resource_ref FROM 2 FOR 4) <= '"
					+ resourceMonthEnd + "'";
		}

		if (resourceReportRespond.getLaycanFromDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getLaycanFromDate());
			sql = sql + " and contractresource.laycan_start_date >= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getLaycanToDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getLaycanToDate());
			sql = sql + " and contractresource.laycan_start_date <= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getBlFromDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getBlFromDate());
			sql = sql + " and bls.issue_date  >= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getBlToDate() != null) {
			String yymmdd = sdf.format(resourceReportRespond.getBlToDate());
			sql = sql + " and bls.issue_date  <= str_to_date('" + yymmdd + "','%Y-%m-%d')";
		}

		if (resourceReportRespond.getDeclearDisport() != null) {
			if (resourceReportRespond.getDeclearDisport().equalsIgnoreCase("Decleared")) {
				sql = sql + " and ddinfo.info is not null ";
			} else {
				sql = sql + " and ddinfo.info is null ";
			}
		}

		return reportRepository.findMapObj(sql);

	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
