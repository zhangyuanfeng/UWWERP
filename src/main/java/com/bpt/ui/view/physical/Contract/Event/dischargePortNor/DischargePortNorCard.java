package com.bpt.ui.view.physical.Contract.Event.dischargePortNor;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class DischargePortNorCard extends CustomComponent {

	private DateField movementTimeValue;
	private ComboBox portValue;
	private BeanItemContainer<Item> movementTypeContainer;
	private BeanItemContainer<Port> portContainer;
	private ERPPanel panel;

	private ContractShipmentEvent contractShipmentEvent;
	
	@Autowired
	private ItemService itemService;
	@Autowired
	private ItemGroupService itemGroupService;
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
		movementTypeContainer = new BeanItemContainer<Item>(Item.class);
		ItemGroup movementTypeGroup = itemGroupService.findByName(ItemGroupConst.Vessel_Movement_Type);
		movementTypeContainer.addAll(itemService.findByItemGroup(movementTypeGroup));
		
		portContainer = new BeanItemContainer<Port>(Port.class);
		portContainer.addAll(portService.findAll());
		
		GridLayout mainInfo = new GridLayout(2, 5);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);

		// port
		Label portLabel = new Label(StringConstants.PORT_NAME);
		portLabel.addStyleName("erp-form-label");
		portValue = new ComboBox();
		portValue.setRequired(true);
		portValue.setRequiredError(StringConstants.PORT_NAME + " can not be null.");
		portValue.addStyleName("erp-form-control");
		portValue.setContainerDataSource(portContainer);
		portValue.setImmediate(true);
		portValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		portValue.setNewItemsAllowed(true);
		portValue.setItemCaptionPropertyId("name");
		portValue.addStyleName("erp-form-control");

		// Movement Time
		Label movementTimeLabel = new Label(StringConstants.Movement_Time);
		movementTimeLabel.addStyleName("erp-form-label");
		movementTimeValue = new DateField();
		movementTimeValue.setRequired(true);
		movementTimeValue.setRequiredError(StringConstants.Movement_Time + " can not be null.");
		movementTimeValue.addStyleName("erp-form-control");
		
		mainInfo.addComponent(portLabel, 0, 0);
		mainInfo.addComponent(portValue, 1, 0);
		mainInfo.addComponent(movementTimeLabel, 0, 1);
		mainInfo.addComponent(movementTimeValue, 1, 1);
		
		return mainInfo;
	}

	private void initEvent() {

	}
	
	// 初始化数据
	public void initNewEvent() {
		contractShipmentEvent = new ContractShipmentEvent();
		
		contractShipmentEvent.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem());
		contractShipmentEvent.setSubeventType(ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getItem());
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

	public void submit(ContractShipmentEvent event) {
		ContractShipmentEvent contractShipmentEvent = getContractShipmentEvent();
		
		contractShipmentEvent.setContract(event.getContract());
		contractShipmentEvent.setContractresource(event.getContractresource());
		contractShipmentEvent.setCreateBy(event.getCreateBy());
		contractShipmentEvent.setEventName(event.getEventName());
		
		contractShipmentEventService.save(contractShipmentEvent);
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
