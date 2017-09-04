package com.bpt.activiti.delegate;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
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
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractresourceService contractresourceService;

	private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	final Logger logger = LoggerFactory.getLogger(ContractRemindServiceDelegate.class);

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
			// 封装需要生成的任务的基础信息
			Map<Contract, ContractInfo> map = new HashMap<>();

			// 获取所有合同
			List<Contract> contracts = contractService.findAll();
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
			logger.info("新增任务：" + map.size());
		} catch (Exception e) {
			e.printStackTrace();
		}

		long end = System.currentTimeMillis();
		logger.info(format.format(new Date(end)) + ":ContractRemindServiceDelegate...END");
		logger.info("ContractRemindServiceDelegate耗时：" + (end - start) / 1000 + "s");
	}

	private boolean checkNeedIssuedLC(Contract contract) {
		Item paymentTerm = contract.getPaymentTermId();

		// 只有在PaymentTemrs 为L/C的时候才需要进行处理
		if (paymentTerm == null || paymentTerm.getId() != ItemConstants.ITEM_PAYMENT_LC) {
			return false;
		}

		String paymentDueDate = contract.getPaymentDueDate();
		if (paymentDueDate == null || paymentDueDate.length() <= 2) {
			return false;
		}

		Calendar calendar = Calendar.getInstance();
		Date currentTime = new Date();

		if (paymentDueDate.startsWith("CD")) {
			// after Contract，取合同签订日期后几天
			Integer days;
			try{
				days = Integer.parseInt(paymentDueDate.substring(2));
			}catch(Exception e){
				logger.error("DD Number Format Error.");
				return false;
			}

			calendar.setTime(contract.getContractDate());
			calendar.add(Calendar.DAY_OF_YEAR, days);
			if (calendar.getTime().after(currentTime)) {
				return false;
			}

			if (lcResourceService.findIssuedLCByContractAndRequestDateBefore(contract, calendar.getTime()).size() > 7) {
				return false;
			}

		} else if (paymentDueDate.startsWith("LD")) {
			// after B/L Issue，取最早提单事件日期后几天
			Integer days;
			try{
				days = Integer.parseInt(paymentDueDate.substring(2));
			}catch(Exception e){
				logger.error("LD Number Format Error.");
				return false;
			}
			Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);

			List<ContractShipmentEvent> events = contractShipmentEventService
					.findByContractAndEventIdOrderByEventTime(contract, eventType);
			if (events.size() == 0) {
				return false;
			}
			ContractShipmentEvent event = events.get(0);
			calendar.setTime(event.getEventTime());
			calendar.add(Calendar.DAY_OF_YEAR, days);
			if (calendar.getTime().after(currentTime)) {
				return false;
			}

			if (lcResourceService.findIssuedLCByContractAndRequestDateBefore(contract, calendar.getTime()).size() > 7) {
				return false;
			}

		} else if (paymentDueDate.startsWith("DD")) {
			// Determine the date，取准确日期
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			try {
				Date date = format.parse(paymentDueDate.substring(2));
				calendar.setTime(date);
				if (calendar.getTime().after(currentTime)) {
					return false;
				}
				if (lcResourceService.findIssuedLCByContractAndRequestDateBefore(contract, date).size() > 7) {
					return false;
				}
			} catch (ParseException e) {
				e.printStackTrace();
				return false;
			}

		} else if (paymentDueDate.startsWith("SD")) {
			// after Vessel Pass SG，取经过新加坡的船移动事件后几天
			Integer days;
			try{
				days = Integer.parseInt(paymentDueDate.substring(2));
			}catch(Exception e){
				logger.error("SD Number Format Error.");
				return false;
			}

			Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
			List<ContractShipmentEvent> events = contractShipmentEventService
					.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
			if (events.size() == 0) {
				return false;
			}
			ContractShipmentEvent event = events.get(0);
			calendar.setTime(event.getEventTime());
			calendar.add(Calendar.DAY_OF_YEAR, days);
			if (calendar.getTime().after(currentTime)) {
				return false;
			}

			if (lcResourceService.findIssuedLCByContractAndRequestDateBefore(contract, calendar.getTime()).size() > 7) {
				return false;
			}

		} else if (paymentDueDate.startsWith("DC")) {
			// after Custom Declaration，取报关事件后几天

			Integer days;
			try{
				days = Integer.parseInt(paymentDueDate.substring(2));
			}catch(Exception e){
				logger.error("DC Number Format Error.");
				return false;
			}
			Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);

			List<ContractShipmentEvent> events = contractShipmentEventService
					.findByContractAndEventIdOrderByEventTime(contract, eventType);
			if (events.size() == 0) {
				return false;
			}
			ContractShipmentEvent event = events.get(0);
			calendar.setTime(event.getEventTime());
			calendar.add(Calendar.DAY_OF_YEAR, days);
			if (calendar.getTime().after(currentTime)) {
				return false;
			}

			if (lcResourceService.findIssuedLCByContractAndRequestDateBefore(contract, calendar.getTime()).size() > 7) {
				return false;
			}
		}
		return true;
	}

	private boolean checkNeedUpdateCIQ(Contract contract) {
		// CIQ事件：Disport Results NOR事件，Discharge Port nor类型的船移动事件
		// 时间差
		Integer ciqDueDate = contract.getCiqDueDate();
		if (ciqDueDate == null) {
			return false;
		}

		List<ContractShipmentEvent> movementEvents = new ArrayList<>();
		Item vesselMovementType = new Item(ItemConstants.ITEM_Discharge_Port_Nor);

		// 当前出口合同的所有资源
		List<Contractresource> contractResourcelist = contractresourceService.findByContract(contract);
		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) { // 出口
			for (Contractresource contractResource : contractResourcelist) {
				// 查询已经存在相同对手 且意向相反的合同
				if (contractResource.getCounterpartyResource() == null) {
					continue;
				}
				// 添加进口的船动事件
				movementEvents
						.addAll(contractShipmentEventService.findByContractresourceAndSubeventTypeOrderByEventTime(
								contractResource.getCounterpartyResource(), vesselMovementType));
			}
		} else {
			for (Contractresource contractResource : contractResourcelist) {
				// 添加进口的船动事件
				movementEvents.addAll(contractShipmentEventService
						.findByContractresourceAndSubeventTypeOrderByEventTime(contractResource, vesselMovementType));
			}
		}

		if (movementEvents.size() == 0) {
			return false;
		}

		movementEvents.sort(new Comparator<ContractShipmentEvent>() {
			@Override
			public int compare(ContractShipmentEvent arg0, ContractShipmentEvent arg1) {
				return arg0.getEventTime().compareTo(arg1.getEventTime());
			}
		});

		// 取最早的一条船移动事件作为参照
		ContractShipmentEvent moventEvent = movementEvents.get(0);

		Date currentTime = new Date();
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(moventEvent.getEventTime());
		calendar.add(Calendar.DAY_OF_YEAR, ciqDueDate);
		// 这里需要跟当前时间进行比较，如果晚于当前时间才有必要进行后续验证
		if (calendar.getTime().after(currentTime)) {
			return false;
		}

		Item disportResultsType = new Item(ItemConstants.ITEM_DISPORT_RESULTS);
		List<ContractShipmentEvent> disportResultsEvents = contractShipmentEventService
				.findByContractAndEventIdAndEventTimeBefore(contract, disportResultsType, calendar.getTime());
		if (disportResultsEvents.size() > 0) {
			return false;
		}

		return true;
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
