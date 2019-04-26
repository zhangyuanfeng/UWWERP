package com.bpt.activiti.delegate;

import java.io.File;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.util.StringUtils;

@Configuration
public class ContractRemindServiceDelegate implements JavaDelegate, Serializable {

	private static final long serialVersionUID = 6336969398678552912L;

	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	final Logger logger = LoggerFactory.getLogger(ContractRemindServiceDelegate.class);

	private static final String PATH = Thread.currentThread().getContextClassLoader().getResource("").toString()
			.replace("file:", "") + File.separator;

	@Override
	public void execute(DelegateExecution execution) throws Exception {

		long start = System.currentTimeMillis();
		logger.info(format.format(new Date(start)) + ":ContractRemindServiceDelegate...START");

		try {
			// 关闭昨天未完成的任务，因为接下来又会重新来创建任务
			List<Task> tasks = taskService.createTaskQuery().processDefinitionKey("RemindTask").list();
			for (Task task : tasks) {
				taskService.complete(task.getId());
			}
			logger.info("清空任务：" + tasks.size());

//			// 封装需要生成的任务的基础信息
//			String sql = StringUtils
//					.file2String(new File(PATH + "reportSql" + File.separator + "REMIND_TASK_ACTIVITI.sql"), "UTF-8");
//			RowMapper<ContractInfo> rowMapper = new BeanPropertyRowMapper<>(ContractInfo.class);
//			List<ContractInfo> contractInfos = jdbcTemplate.query(sql, rowMapper);
//
//			// 开启新的任务
//			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
//					.processDefinitionKey("RemindTask").latestVersion().singleResult();
//			for (ContractInfo contractInfo : contractInfos) {
//				Map<String, String> variables = new HashMap<String, String>();
//				variables.put("eventId", contractInfo.getContractId());
//				variables.put("costCenter", contractInfo.getCostCenterCode());
//				variables.put("contractRef", contractInfo.getContractRef());
//				variables.put("lcStatus", contractInfo.getLcStatus());
//				variables.put("lcDueDate", contractInfo.getLcDueDate());
//				variables.put("ciqStatus", contractInfo.getCiqStatus());
//				variables.put("ciqDueDate", contractInfo.getCiqDueDate());
//				variables.put("ivStatus", contractInfo.getIvStatus());
//				variables.put("ivDueDate", contractInfo.getIvDueDate());
//				variables.put("vessel", contractInfo.getVessel());
//				formService.submitStartFormData(processDefintition.getId(), variables);
//			}
//
//			logger.info("新增任务：" + contractInfos.size());

		} catch (Exception e) {
			e.printStackTrace();
		}

		long end = System.currentTimeMillis();
		logger.info(format.format(new Date(end)) + ":ContractRemindServiceDelegate...END");
		logger.info("ContractRemindServiceDelegate耗时：" + (end - start) / 1000 + "s");
	}

}
