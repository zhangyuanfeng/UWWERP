package com.bpt.activiti.delegate;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.service.ContractService;
import com.bpt.service.LCResourceService;
import com.bpt.service.ResourceComponentService;
import com.constant.ItemConstants;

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
	private ContractService contractService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ResourceComponentService resourceComponentService;

	@Override
	public void execute(DelegateExecution execution) throws Exception {
		System.out.println("ContractRemindServiceDelegate...");

		// 关闭昨天未完成的任务
		List<Task> tasks = taskService.createTaskQuery().processDefinitionKey("RemindTask").list();
		for (Task task : tasks) {
			taskService.complete(task.getId());
		}

		// 封装需要生成的任务
		Map<Contract, ContractInfo> map = new HashMap<>();

		// 获取所有合同
		List<Contract> contracts = contractService.findAll();
		// LC Issued状态
		Item lcStatus = new Item();
		lcStatus.setId(ItemConstants.ITEM_Bank_Issued);

		for (Contract contract : contracts) {
			boolean needIssuedLC = checkNeedIssuedLC(contract);
			boolean needUpdateCIQ = checkNeedUpdateCIQ(contract);
			if (needIssuedLC == true || needUpdateCIQ == true) {
				map.put(contract, new ContractInfo(needIssuedLC, needUpdateCIQ));
			}
		}

		// 开启新的任务
		ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionKey("RemindTask").latestVersion().singleResult();
		for (Entry<Contract, ContractInfo> entry : map.entrySet()) {
			Map<String, String> variables = new HashMap<String, String>();
			variables.put("eventId", entry.getKey().getId().toString());
			variables.put("costCenter", entry.getKey().getCostCenter().getCostCenterCode());
			variables.put("needIssuedLC", entry.getValue().getNeedIssuedLC().toString());
			variables.put("needUpdateCIQ", entry.getValue().getNeedUpdateCIQ().toString());
			formService.submitStartFormData(processDefintition.getId(), variables);
		}

	}

	private boolean checkNeedUpdateCIQ(Contract contract) {
		Item paymentTerm = contract.getPaymentTermId();
		if (!paymentTerm.getId().equals(ItemConstants.ITEM_PAYMENT_LC)) {
			return false;
		}
		// 只有在PaymentTemrs 为L/C的时候才需要进行处理
		String paymentDueDate = contract.getPaymentDueDate();

		if (paymentDueDate.startsWith("CD")) {
			// after Contract，取合同签订日期后几天

		} else if (paymentDueDate.startsWith("LD")) {
			//  after B/L Issue，取最早提单事件日期后几天
			
		} else if (paymentDueDate.startsWith("DD")) {
			//Determine the date，取准确日期
			
		} else if (paymentDueDate.startsWith("SD")) {
			// after Vessel Pass SG，取经过新加坡的船移动事件后几天			

		} else if (paymentDueDate.startsWith("DC")) {
			// after Custom Declaration，取报关事件后几天

		}
		return true;
	}

	private boolean checkNeedIssuedLC(Contract contract) {
		Integer ciqDueDate = contract.getCiqDueDate();
		//CIQ事件：Disport Results NOR事件，Discharge Port nor类型的船移动事件
		return false;
	}

	class ContractInfo {
		private Boolean needIssuedLC;
		private Boolean needUpdateCIQ;

		public Boolean getNeedIssuedLC() {
			return needIssuedLC;
		}

		public void setNeedIssuedLC(Boolean needIssuedLC) {
			this.needIssuedLC = needIssuedLC;
		}

		public Boolean getNeedUpdateCIQ() {
			return needUpdateCIQ;
		}

		public void setNeedUpdateCIQ(Boolean needUpdateCIQ) {
			this.needUpdateCIQ = needUpdateCIQ;
		}

		public ContractInfo(Boolean needIssuedLC, Boolean needUpdateCIQ) {
			super();
			this.needIssuedLC = needIssuedLC;
			this.needUpdateCIQ = needUpdateCIQ;
		}

	}

}
