package com.bpt.ui.view.activiti.image;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.activiti.bpmn.model.BpmnModel;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.history.HistoricActivityInstance;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.impl.interceptor.Command;
import org.activiti.engine.impl.interceptor.CommandContext;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.pvm.PvmTransition;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.image.impl.DefaultProcessDiagramGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.google.common.collect.Lists;

/**
 * 用来生成流程实例执行过程的图片
 * 
 * @author 宋永
 *
 */
@Component
@Scope("prototype")
public class ProcessInstanceImage implements Command<InputStream> {

	@Autowired
	private RuntimeService runtimeService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private HistoryService historyService;

	// 流程实例id
	private String processInstanceId;

	public ProcessInstanceImage(String processInstanceId) {
		this.processInstanceId = processInstanceId;

	}

	/**
	 * 根据流程实例生成相应流程图的主逻辑
	 */
	@Override
	public InputStream execute(CommandContext context) {
		// Activiti分为运行期和历史期，一旦流程实例执行完毕就会由运行期变成历史期。 可以先从运行期入手，命中率、效率较高。

		// 流程定义id
		String processDefinitionId = null;
		// 获取高亮任务
		List<String> activeActivities = Lists.newArrayList();

		ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
				.processInstanceId(processInstanceId).singleResult();
		if (processInstance == null) {
			HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
					.processInstanceId(processInstanceId).singleResult();
			if (historicProcessInstance == null) {
				return null;
			} else {
				processDefinitionId = historicProcessInstance.getProcessDefinitionId();
				activeActivities.add(historyService.createHistoricActivityInstanceQuery()
						.processInstanceId(processInstanceId).activityType("endEvent").singleResult().getActivityId());
			}
		} else {
			processDefinitionId = processInstance.getProcessDefinitionId();
			activeActivities = runtimeService.getActiveActivityIds(processInstance.getProcessInstanceId());
		}

		// 获取流程定义
		ProcessDefinitionEntity processDefinition = (ProcessDefinitionEntity) repositoryService
				.getProcessDefinition(processDefinitionId);
		// 获取流程图模型
		BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinition.getId());

		// 获取高亮执行流
		List<String> highLightedFlows = getHighLightedFlows(processDefinition, processInstanceId);

		// 动态生成流程实例执行流程图
		InputStream inputStream = new DefaultProcessDiagramGenerator().generateDiagram(bpmnModel, "png",
				activeActivities, highLightedFlows);

		return inputStream;
	}

	private List<String> getHighLightedFlows(ProcessDefinitionEntity processDefinition, String processInstanceId) {

		List<String> highLightedFlows = new ArrayList<String>();

		// List<HistoricActivityInstance> historicActivityInstances =
		// historyService.createHistoricActivityInstanceQuery()
		// .processInstanceId(processInstanceId)
		// //order by startime asc is not correct. use default order is correct.
		// //.orderByHistoricActivityInstanceStartTime().asc()/*.orderByActivityId().asc()*/
		// .list();
		// 上面注释掉的代码是官方的rest方法中提供的方案，可是我在实际测试中有Bug出现，所以做了一下修改。注意下面List内容的排序会影响流程走向红线丢失的问题
		List<HistoricActivityInstance> historicActivityInstances = historyService.createHistoricActivityInstanceQuery()
				.processInstanceId(processInstanceId).orderByHistoricActivityInstanceStartTime()
				.orderByHistoricActivityInstanceEndTime().asc().list();
		LinkedList<HistoricActivityInstance> hisActInstList = new LinkedList<HistoricActivityInstance>();
		hisActInstList.addAll(historicActivityInstances);

		getHighlightedFlows(processDefinition.getActivities(), hisActInstList, highLightedFlows);

		return highLightedFlows;
	}

	/**
	 * getHighlightedFlows
	 * <p/>
	 * code logic: 1. Loop all activities by id asc order; 2. Check each
	 * activity's outgoing transitions and eventBoundery outgoing transitions,
	 * if outgoing transitions's destination.id is in other executed
	 * activityIds, add this transition to highLightedFlows List; 3. But if
	 * activity is not a parallelGateway or inclusiveGateway, only choose the
	 * earliest flow.
	 *
	 * @param activityList
	 * @param hisActInstList
	 * @param highLightedFlows
	 */
	private void getHighlightedFlows(List<ActivityImpl> activityList,
			LinkedList<HistoricActivityInstance> hisActInstList, List<String> highLightedFlows) {

		// check out startEvents in activityList
		List<ActivityImpl> startEventActList = new ArrayList<ActivityImpl>();
		Map<String, ActivityImpl> activityMap = new HashMap<String, ActivityImpl>(activityList.size());
		for (ActivityImpl activity : activityList) {

			activityMap.put(activity.getId(), activity);

			String actType = (String) activity.getProperty("type");
			if (actType != null && actType.toLowerCase().indexOf("startevent") >= 0) {
				startEventActList.add(activity);
			}
		}

		// These codes is used to avoid a bug:
		// ACT-1728 If the process instance was started by a callActivity, it
		// will be not have the startEvent activity in ACT_HI_ACTINST table
		// Code logic:
		// Check the first activity if it is a startEvent, if not check out the
		// startEvent's highlight outgoing flow.
		HistoricActivityInstance firstHistActInst = hisActInstList.getFirst();
		String firstActType = (String) firstHistActInst.getActivityType();
		if (firstActType != null && firstActType.toLowerCase().indexOf("startevent") < 0) {
			PvmTransition startTrans = getStartTransaction(startEventActList, firstHistActInst);
			if (startTrans != null) {
				highLightedFlows.add(startTrans.getId());
			}
		}

		while (!hisActInstList.isEmpty()) {
			HistoricActivityInstance histActInst = hisActInstList.removeFirst();
			ActivityImpl activity = activityMap.get(histActInst.getActivityId());
			if (activity != null) {
				boolean isParallel = false;
				String type = histActInst.getActivityType();
				if ("parallelGateway".equals(type) || "inclusiveGateway".equals(type)) {
					isParallel = true;
				} else if ("subProcess".equals(histActInst.getActivityType())) {
					getHighlightedFlows(activity.getActivities(), hisActInstList, highLightedFlows);
				}

				List<PvmTransition> allOutgoingTrans = new ArrayList<PvmTransition>();
				allOutgoingTrans.addAll(activity.getOutgoingTransitions());
				allOutgoingTrans.addAll(getBoundaryEventOutgoingTransitions(activity));
				List<String> activityHighLightedFlowIds = getHighlightedFlows(allOutgoingTrans, hisActInstList,
						isParallel);
				highLightedFlows.addAll(activityHighLightedFlowIds);
			}
		}
	}

	/**
	 * Check out the outgoing transition connected to firstActInst from
	 * startEventActList
	 *
	 * @param startEventActList
	 * @param firstActInst
	 * @return
	 */
	private PvmTransition getStartTransaction(List<ActivityImpl> startEventActList,
			HistoricActivityInstance firstActInst) {
		for (ActivityImpl startEventAct : startEventActList) {
			for (PvmTransition trans : startEventAct.getOutgoingTransitions()) {
				if (trans.getDestination().getId().equals(firstActInst.getActivityId())) {
					return trans;
				}
			}
		}
		return null;
	}

	/**
	 * getBoundaryEventOutgoingTransitions
	 *
	 * @param activity
	 * @return
	 */
	private List<PvmTransition> getBoundaryEventOutgoingTransitions(ActivityImpl activity) {
		List<PvmTransition> boundaryTrans = new ArrayList<PvmTransition>();
		for (ActivityImpl subActivity : activity.getActivities()) {
			String type = (String) subActivity.getProperty("type");
			if (type != null && type.toLowerCase().indexOf("boundary") >= 0) {
				boundaryTrans.addAll(subActivity.getOutgoingTransitions());
			}
		}
		return boundaryTrans;
	}

	/**
	 * find out single activity's highlighted flowIds
	 *
	 * @param pvmTransitionList
	 * @param hisActInstList
	 * @param isParallel
	 * @return
	 */
	private List<String> getHighlightedFlows(List<PvmTransition> pvmTransitionList,
			LinkedList<HistoricActivityInstance> hisActInstList, boolean isParallel) {

		List<String> highLightedFlowIds = new ArrayList<String>();

		PvmTransition earliestTrans = null;
		HistoricActivityInstance earliestHisActInst = null;

		for (PvmTransition pvmTransition : pvmTransitionList) {

			String destActId = pvmTransition.getDestination().getId();
			HistoricActivityInstance destHisActInst = findHisActInst(hisActInstList, destActId);
			if (destHisActInst != null) {
				if (isParallel) {
					highLightedFlowIds.add(pvmTransition.getId());
				} else if (earliestHisActInst == null
						|| (earliestHisActInst.getId().compareTo(destHisActInst.getId()) > 0)) {
					earliestTrans = pvmTransition;
					earliestHisActInst = destHisActInst;
				}
			}
		}

		if ((!isParallel) && earliestTrans != null) {
			highLightedFlowIds.add(earliestTrans.getId());
		}

		return highLightedFlowIds;
	}

	private HistoricActivityInstance findHisActInst(LinkedList<HistoricActivityInstance> hisActInstList, String actId) {
		for (HistoricActivityInstance hisActInst : hisActInstList) {
			if (hisActInst.getActivityId().equals(actId)) {
				return hisActInst;
			}
		}
		return null;
	}

}
