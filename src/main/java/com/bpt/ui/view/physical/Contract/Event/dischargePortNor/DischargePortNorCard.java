package com.bpt.ui.view.physical.Contract.Event.dischargePortNor;

import java.util.Set;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.Port;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.PortService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class DischargePortNorCard extends CustomComponent {

	private TextField eventTypeLabel;
	private ComboBox portValue;
	private BeanItemContainer<Port> portContainer;
	private DateField movementTimeValue;
	private ERPPanel panel;

	private ContractShipmentEvent contractShipmentEvent;
	
	@Autowired
	private PortService portService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	
	private final Logger logger = LoggerFactory.getLogger(DischargePortNorCard.class);

	public DischargePortNorCard() {

	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		// 自定义容器
		panel = new ERPPanel();
		setCompositionRoot(panel);
		
		// 设置标题
		panel.setHeader("Vessel Movement");

		// 输入信息
		GridLayout infoLayout = buildInfoLayout();
		panel.addBodyContent(infoLayout);
	}
	
	private GridLayout buildInfoLayout() {
		portContainer = new BeanItemContainer<Port>(Port.class);
		portContainer.addAll(portService.findAll());
		
		GridLayout mainInfo = new GridLayout(2, 5);
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		
		Label eventType = new Label(StringConstants.Movement_Type);
		eventTypeLabel = new TextField();

		// port
		Label portLabel = new Label(StringConstants.PORT_NAME);
		portValue = new ComboBox();
		portValue.setRequired(true);
		portValue.setRequiredError(StringConstants.PORT_NAME + " can not be null.");
		portValue.setContainerDataSource(portContainer);
		portValue.setImmediate(true);
		portValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		portValue.setNewItemsAllowed(true);
		portValue.setItemCaptionPropertyId("name");

		// Movement Time
		Label movementTimeLabel = new Label(StringConstants.Movement_Time);
		movementTimeValue = new DateField();
		movementTimeValue.setDateFormat("yyyy-MM-dd");
		movementTimeValue.setRequired(true);
		movementTimeValue.setRequiredError(StringConstants.Movement_Time + " can not be null.");
		
		mainInfo.addComponent(eventType, 0, 0);
		mainInfo.addComponent(eventTypeLabel, 1, 0);
		mainInfo.addComponent(portLabel, 0, 1);
		mainInfo.addComponent(portValue, 1, 1);
		mainInfo.addComponent(movementTimeLabel, 0, 2);
		mainInfo.addComponent(movementTimeValue, 1, 2);
		
		return mainInfo;
	}

	private void initEvent() {

	}
	
	// 初始化数据
	public void initNewEvent() {
		contractShipmentEvent = new ContractShipmentEvent();
		
		contractShipmentEvent.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem());
		contractShipmentEvent.setSubeventType(ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getItem());
		
		eventTypeLabel.setValue(contractShipmentEvent.getSubeventType().getName());
		eventTypeLabel.setEnabled(false);
	}
	
	public void initEditEvent(ContractShipmentEvent movementEvent) {
		contractShipmentEvent = movementEvent;
	}
	
	public boolean checkSubmit() {
		try {
			portValue.validate();
			movementTimeValue.validate();
		} catch (InvalidValueException invalidValueException) {
			NotificationUtil.show(invalidValueException.getMessage());
			
			portValue.setValidationVisible(true);
			movementTimeValue.setValidationVisible(true);
			
			return false;
		}
		
		return true;
	}

	public void submit(ContractShipmentEvent event, Set<ContractEventFile> contractEventFileList) {

		ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
		getContractShipmentEvent();
		contractShipmentEvent.setDetail(this.contractShipmentEvent.getDetail());
		contractShipmentEvent.setLoadingPort(this.contractShipmentEvent.getLoadingPort());
		contractShipmentEvent.setUnloadingPort(this.contractShipmentEvent.getUnloadingPort());
		contractShipmentEvent.setEventTime(this.contractShipmentEvent.getEventTime());
		contractShipmentEvent.setVessel(this.contractShipmentEvent.getVessel());
		contractShipmentEvent.setEventId(this.contractShipmentEvent.getEventId());
		contractShipmentEvent.setSubeventType(this.contractShipmentEvent.getSubeventType());
		
		if(event.getContractresource().getCounterpartyResource()!=null){
			contractShipmentEvent.setContract(event.getContractresource().getCounterpartyResource().getContract());
			contractShipmentEvent.setContractresource(event.getContractresource().getCounterpartyResource());
		}else{
			contractShipmentEvent.setContract(event.getContract());
			contractShipmentEvent.setContractresource(event.getContractresource());
		}
		contractShipmentEvent.setCreateBy(event.getCreateBy());
		contractShipmentEvent.setEventName(event.getEventName());
		
		System.out.println("SaveNor:"+contractShipmentEvent.getContractresource().getResourceRef());
		
		contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);
	}
	
	private ContractShipmentEvent getContractShipmentEvent() {
		// Movement Type
		if (contractShipmentEvent.getDetail() == null) {
			contractShipmentEvent.setDetail(contractShipmentEvent.getSubeventType().getName());
		} else {
			StringBuffer buf = new StringBuffer(contractShipmentEvent.getDetail());
			buf.append("/" + contractShipmentEvent.getSubeventType().getName());
			contractShipmentEvent.setDetail(buf.toString());
		}

		// port
		if (portValue.getValue() == null || portValue.getValue().equals("")) {
			contractShipmentEvent.setLoadingPort(null);
			contractShipmentEvent.setUnloadingPort(null);
		}
		else {
			if (judgeMovementType())
				contractShipmentEvent.setLoadingPort((Port) portValue.getValue());
			else
				contractShipmentEvent.setUnloadingPort((Port) portValue.getValue());
		}

		// Movement Time
		if (movementTimeValue.getValue() != null)
			contractShipmentEvent.setEventTime(movementTimeValue.getValue());

		return contractShipmentEvent;
	}
	
	// 判断Movement Type的类型，Load 开头保存在 port_of_loading，Discharge 名字开头保存在
	// port_of_unloading
	private Boolean judgeMovementType() {
		Item eventType = contractShipmentEvent.getSubeventType();
		return eventType.getName().startsWith("Load");
	}
}
