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
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;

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
			List<ContractInfo> contractInfos = new ArrayList<>();
			// 获取所有合同
			List<Contract> contracts = contractService.findAll();
			for (Contract contract : contracts) {
				Result lcResult = getLcStatusByContract(contract);
				Result ciqResult = getCiqStatusByContract(contract);
				String vessel = getVesselByContract(contract);
				if (isNeedRemind(lcResult.getStatus(), ciqResult.getStatus())) {
					contractInfos.add(new ContractInfo(contract, lcResult, ciqResult, vessel));
				}
			}

			// 开启新的任务
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("RemindTask").latestVersion().singleResult();
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			for (ContractInfo contractInfo : contractInfos) {
				Map<String, String> variables = new HashMap<String, String>();
				variables.put("eventId", contractInfo.getContract().getId().toString());
				variables.put("costCenter", contractInfo.getContract().getCostCenter().getCostCenterCode());
				variables.put("lcStatus", contractInfo.getLcResult().getStatus());
				variables.put("lcDueDate", contractInfo.getLcResult().getDueDate() == null ? null
						: dateFormat.format(contractInfo.getLcResult().getDueDate()));
				variables.put("ciqStatus", contractInfo.getCiqResult().getStatus());
				variables.put("ciqDueDate", contractInfo.getCiqResult().getDueDate() == null ? null
						: dateFormat.format(contractInfo.getCiqResult().getDueDate()));
				variables.put("vessel", contractInfo.getVessel() == null ? "" : contractInfo.getVessel());
				formService.submitStartFormData(processDefintition.getId(), variables);
			}
			logger.info("新增任务：" + contractInfos.size());
		} catch (Exception e) {
			e.printStackTrace();
		}

		long end = System.currentTimeMillis();
		logger.info(format.format(new Date(end)) + ":ContractRemindServiceDelegate...END");
		logger.info("ContractRemindServiceDelegate耗时：" + (end - start) / 1000 + "s");
	}

	private String getVesselByContract(Contract contract) {
		List<ContractShipmentEvent> nominationEvents = new ArrayList<>();
		List<Contractresource> resources = contractresourceService.findByContract(contract);
		for (Contractresource resource : resources) {
			Contractresource buyResource = resource.getCounterpartyResource() == null ? resource
					: resource.getCounterpartyResource();
			List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(
					buyResource, ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
			nominationEvents.addAll(events);
		}

		StringBuffer vessel = new StringBuffer();
		for (ContractShipmentEvent event : nominationEvents) {
			if (event.getVessel() != null) {
				vessel.append("/").append(event.getVessel().getName());
			}
		}
		if (vessel.length() == 0) {
			return null;
		} else {
			// 从索引为1的位置开始取子字符串。
			return vessel.substring(1).toString();
		}
	}

	private boolean isNeedRemind(String lcStatus, String ciqStatus) {
		// 都是正常状态，或者都是超期但完成状态，或是这两种状态的组合：不需要提醒
		if ((lcStatus.equals(StringConstants.NORMAL) && ciqStatus.equals(StringConstants.NORMAL))
				|| (lcStatus.equals(StringConstants.NORMAL) && ciqStatus.equals(StringConstants.PAST_DUE_COMPLETED))
				|| (lcStatus.equals(StringConstants.PAST_DUE_COMPLETED) && ciqStatus.equals(StringConstants.NORMAL))
				|| (lcStatus.equals(StringConstants.PAST_DUE_COMPLETED)
						&& ciqStatus.equals(StringConstants.PAST_DUE_COMPLETED))) {
			return false;
		}

		return true;
	}

	private Result getLcStatusByContract(Contract contract) {
		Item paymentTerm = contract.getPaymentTermId();

		// 只有在PaymentTemrs 为L/C的时候才需要进行处理
		if (paymentTerm == null || paymentTerm.getId() != ItemConstants.ITEM_PAYMENT_LC) {
			return new Result(StringConstants.NORMAL, null);
		}

		String paymentDueDate = contract.getPaymentDueDate();
		if (paymentDueDate == null || paymentDueDate.length() <= 2) {
			return new Result(StringConstants.NORMAL, null);
		}

		if (paymentDueDate.startsWith("CD")) {
			// after Contract，取合同签订日期后几天

			Integer days = null;
			try {
				days = Integer.parseInt(paymentDueDate.substring(2));
			} catch (Exception e) {
				return new Result(StringConstants.NORMAL, null);
			}

			Calendar lastTime = Calendar.getInstance();
			lastTime.setTime(contract.getContractDate());
			lastTime.add(Calendar.DAY_OF_YEAR, days);

			String status = getLcResultByContract(lastTime, contract);
			return new Result(status, lastTime.getTime());

		} else if (paymentDueDate.startsWith("LD")) {
			// after B/L Issue，取最早提单事件日期后几天
			Integer days;
			try {
				days = Integer.parseInt(paymentDueDate.substring(2));
			} catch (Exception e) {
				logger.error("LD Number Format Error.");
				return new Result(StringConstants.NORMAL, null);
			}
			Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);

			List<ContractShipmentEvent> events = contractShipmentEventService
					.findByContractAndEventIdOrderByEventTime(contract, eventType);
			if (events.size() == 0) {
				return new Result(StringConstants.NORMAL, null);
			}
			ContractShipmentEvent event = events.get(0);

			Calendar lastTime = Calendar.getInstance();
			lastTime.setTime(event.getEventTime());
			lastTime.add(Calendar.DAY_OF_YEAR, days);

			String status = getLcResultByContract(lastTime, contract);
			return new Result(status, lastTime.getTime());

		} else if (paymentDueDate.startsWith("DD")) {
			// Determine the date，取准确日期
			Calendar lastTime = Calendar.getInstance();
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			try {
				Date date = format.parse(paymentDueDate.substring(2));
				lastTime.setTime(date);
			} catch (ParseException e) {
				return new Result(StringConstants.NORMAL, null);
			}

			String status = getLcResultByContract(lastTime, contract);
			return new Result(status, lastTime.getTime());

		} else if (paymentDueDate.startsWith("SD")) {
			// after Vessel Pass SG，取经过新加坡的船移动事件后几天
			Integer days;
			try {
				days = Integer.parseInt(paymentDueDate.substring(2));
			} catch (Exception e) {
				logger.error("SD Number Format Error.");
				return new Result(StringConstants.NORMAL, null);
			}

			Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
			List<ContractShipmentEvent> events = contractShipmentEventService
					.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
			if (events.size() == 0) {
				return new Result(StringConstants.NORMAL, null);
			}
			ContractShipmentEvent event = events.get(0);

			Calendar lastTime = Calendar.getInstance();
			lastTime.setTime(event.getEventTime());
			lastTime.add(Calendar.DAY_OF_YEAR, days);

			String status = getLcResultByContract(lastTime, contract);
			return new Result(status, lastTime.getTime());

		} else if (paymentDueDate.startsWith("DC")) {
			// after Custom Declaration，取报关事件后几天

			Integer days;
			try {
				days = Integer.parseInt(paymentDueDate.substring(2));
			} catch (Exception e) {
				logger.error("DC Number Format Error.");
				return new Result(StringConstants.NORMAL, null);
			}
			Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);

			List<ContractShipmentEvent> events = contractShipmentEventService
					.findByContractAndEventIdOrderByEventTime(contract, eventType);
			if (events.size() == 0) {
				return new Result(StringConstants.NORMAL, null);
			}
			ContractShipmentEvent event = events.get(0);

			Calendar lastTime = Calendar.getInstance();
			lastTime.setTime(event.getEventTime());
			lastTime.add(Calendar.DAY_OF_YEAR, days);

			String status = getLcResultByContract(lastTime, contract);
			return new Result(status, lastTime.getTime());
		}
		return new Result(StringConstants.NORMAL, null);
	}

	private String getLcResultByContract(Calendar lastTime, Contract contract) {
		Calendar eventTime = null;
		List<Letterofcredit> lcs = lcResourceService.findIssuedLCByContractOrderByLcDate(contract);
		if (lcs.size() > 0) {
			eventTime = Calendar.getInstance();
			eventTime.setTime(lcs.get(0).getRequestDate());
		}
		return getResulteByLastTime(lastTime, eventTime);
	}

	private Result getCiqStatusByContract(Contract contract) {
		// CIQ事件：Disport Results NOR事件，Discharge Port nor类型的船移动事件

		// 时间差,为空的话，没有意义，视为正常
		Integer ciqDueDate = contract.getCiqDueDate();
		if (ciqDueDate == null) {
			return new Result(StringConstants.NORMAL, null);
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

		// 如果为空，没有参考异议，视为正常
		if (movementEvents.size() == 0) {
			return new Result(StringConstants.NORMAL, null);
		}

		movementEvents.sort(new Comparator<ContractShipmentEvent>() {
			@Override
			public int compare(ContractShipmentEvent arg0, ContractShipmentEvent arg1) {
				return arg0.getEventTime().compareTo(arg1.getEventTime());
			}
		});

		// 取最早的一条船移动事件作为参照
		ContractShipmentEvent moventEvent = movementEvents.get(0);
		// 截至时间
		Calendar lastTime = Calendar.getInstance();
		lastTime.setTime(moventEvent.getEventTime());
		lastTime.add(Calendar.DAY_OF_YEAR, ciqDueDate);

		// 获取CIQ事件
		Item disportResultsType = new Item(ItemConstants.ITEM_DISPORT_RESULTS);
		List<ContractShipmentEvent> disportResultsEvents = contractShipmentEventService
				.findByContractAndEventIdOrderByEventTime(contract, disportResultsType);
		Calendar eventTime = null;
		if (disportResultsEvents.size() > 0) {
			eventTime = Calendar.getInstance();
			eventTime.setTime(disportResultsEvents.get(0).getEventTime());
		}

		String status = getResulteByLastTime(lastTime, eventTime);
		return new Result(status, lastTime.getTime());
	}

	private String getResulteByLastTime(Calendar lastTime, Calendar eventTime) {
		// lastTime：最后日期，最后日期属于正常日期的范畴；如果超过该日期，哪怕只有一天都将视为非法日期。
		initCalendar(lastTime);

		// 非法日期，最后日期的天数加1。
		Calendar errorTime = Calendar.getInstance();
		errorTime.setTime(lastTime.getTime());
		errorTime.add(Calendar.DAY_OF_YEAR, 1);
		initCalendar(errorTime);

		// 提前7天
		Calendar sevenBeforeLastTime = Calendar.getInstance();
		sevenBeforeLastTime.setTime(lastTime.getTime());
		sevenBeforeLastTime.add(Calendar.DAY_OF_YEAR, -7);

		// 当前时间
		Calendar currentTime = Calendar.getInstance();
		initCalendar(currentTime);

		// 事件特定时间
		initCalendar(eventTime);

		if (currentTime.before(sevenBeforeLastTime)) {
			// 为进入前7天
			return StringConstants.NORMAL;
		} else if (currentTime.before(errorTime)) {
			// 前7天到最后一天，&& eventTime.before(errorTime)
			if (eventTime != null) {
				// 如果有就正常
				return StringConstants.NORMAL;
			} else {
				// 没有就是警告
				return StringConstants.SOON_DUE;
			}
		} else {
			// 超过最后日期
			if (eventTime != null) {
				if (eventTime.before(errorTime)) {
					return StringConstants.NORMAL;
				} else {
					return StringConstants.PAST_DUE_COMPLETED;
				}
			} else {
				return StringConstants.PAST_DUE;
			}
		}
	}

	// 清空:时，分，秒，毫秒
	private static void initCalendar(Calendar calendar) {
		if (calendar == null)
			return;
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
	}

	class Result {
		private String status;
		private Date dueDate;

		public Result(String status, Date dueDate) {
			super();
			this.status = status;
			this.dueDate = dueDate;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public Date getDueDate() {
			return dueDate;
		}

		public void setDueDate(Date dueDate) {
			this.dueDate = dueDate;
		}

	}

	class ContractInfo {

		private Contract contract;

		private Result lcResult;

		private Result ciqResult;

		private String vessel;

		public ContractInfo(Contract contract, Result lcResult, Result ciqResult, String vessel) {
			super();
			this.contract = contract;
			this.lcResult = lcResult;
			this.ciqResult = ciqResult;
			this.vessel = vessel;
		}

		public Contract getContract() {
			return contract;
		}

		public void setContract(Contract contract) {
			this.contract = contract;
		}

		public Result getLcResult() {
			return lcResult;
		}

		public void setLcResult(Result lcResult) {
			this.lcResult = lcResult;
		}

		public Result getCiqResult() {
			return ciqResult;
		}

		public void setCiqResult(Result ciqResult) {
			this.ciqResult = ciqResult;
		}

		public String getVessel() {
			return vessel;
		}

		public void setVessel(String vessel) {
			this.vessel = vessel;
		}

	}

}
