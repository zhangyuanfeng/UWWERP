package com.bpt;

import java.util.HashMap;
import java.util.Map;

import org.activiti.engine.HistoryService;
import org.activiti.engine.ManagementService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
public class ErpApplicationTests {
	@Autowired
	private HistoryService historyService;
	@Autowired
	private ManagementService managementService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private RuntimeService runtimeService;

	@Test
	public void contextLoads() {
		Map<String, Object> variables = new HashMap<>();
		variables.put("eventType", "Cost");
		variables.put("eventValue", "250");
		variables.put("costCenter", "Test");
		ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("CostApprove", variables);
		System.out.println(processInstance.getProcessInstanceId());

		/*
		 * Task task =
		 * taskService.createTaskQuery().processInstanceId(processInstance.
		 * getProcessInstanceId()) .singleResult(); Map<String, String>
		 * variables2 = new HashMap<>(); variables2.put("ApproveAction",
		 * "Reject"); variables2.put("ApproveCmmt", "Test Task");
		 * 
		 * Map<String, String> variables3 = new HashMap<>();
		 * variables3.put("result", "Reject3"); variables3.put("memo", "Test3");
		 * // taskService.setVariables(task.getId(), variables); //
		 * taskService.setVariable(task.getId(), "ApproveAction", "Reject"); //
		 * taskService.setVariable(task.getId(), "ApproveCmmt", "est Task");
		 * taskService.setVariables(task.getId(), variables2);
		 * taskService.setVariablesLocal(task.getId(), variables3);
		 * taskService.complete(task.getId());
		 */

	}

}
