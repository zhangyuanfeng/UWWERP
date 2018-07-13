package com.bpt.service;

import java.util.List;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.ui.view.physical.Contract.log.HistoricProcessInstanceImpl;

@Service
public class LogService {

	@Autowired
	@Qualifier("activitiJdbcTemplate")
	private JdbcTemplate activitiJdbcTemplate;

	@Autowired
	private HistoryService historyService;

	/**
	 * 通过JDBC API 查询审批流程
	 * 
	 * @param processDefinitionKey
	 * @param eventType
	 * @param eventId
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<HistoricProcessInstanceImpl> findByProcessDefinitionKeyAndEnventTypeAndEventId(
			String processDefinitionKey, String eventType, String eventId) {
		String sql = "SELECT "
				+ "	p.ID_ AS id, p.START_TIME_ AS startTime, p.END_TIME_ AS endTime, pd.KEY_ AS processDefinitionKey, uv.TEXT_ AS userName "
				+ "FROM " + "	act_hi_procinst p "
				+ "INNER JOIN act_re_procdef pd ON  pd.ID_ = p.PROC_DEF_ID_ AND pd.KEY_ = ? "
				+ "INNER JOIN act_hi_varinst tv ON tv.PROC_INST_ID_ = p.PROC_INST_ID_ AND (tv.NAME_ = 'eventType' AND tv.TEXT_ = ?) "
				+ "INNER JOIN act_hi_varinst iv ON iv.PROC_INST_ID_ = p.PROC_INST_ID_ AND (iv.NAME_ = 'eventId' AND iv.TEXT_ = ?) "
				+ "LEFT JOIN act_hi_varinst uv ON uv .PROC_INST_ID_ = p.PROC_INST_ID_ AND (uv.NAME_ = 'eventUser' ) "
				+ "GROUP BY p.ID_";
		// System.out.println(sql);
		return activitiJdbcTemplate.query(sql, new Object[] { processDefinitionKey, eventType, eventId },
				new BeanPropertyRowMapper(HistoricProcessInstanceImpl.class));
	}

	/**
	 * 通过Activiti API查询审批流程
	 * 
	 * @param processDefinitionKey
	 * @param eventType
	 * @param eventId
	 * @return
	 */
	private List<HistoricProcessInstance> queryAllByProcessDefinitionKeyAndEnventTypeAndEventId(
			String processDefinitionKey, String eventType, String eventId) {

		return historyService.createHistoricProcessInstanceQuery()
				// 流程定义名称
				.processDefinitionKey(processDefinitionKey)
				// 数据类型
				.variableValueEquals("eventType", eventType)
				// 数据主键
				.variableValueEquals("eventId", eventId).list();
	}
}
