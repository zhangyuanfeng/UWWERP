package com.bpt.ui.view.physical.Contract.Event;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.message.EmailDataSourceHelper;
import com.bpt.ui.view.message.SendEmailWindow;
import com.bpt.ui.view.message.SendEmailWindow.EmailDataSource;
import com.bpt.ui.view.physical.Contract.ContractTabRefresh;
import com.bpt.ui.view.physical.Contract.Event.Laytime.BrowseLaytimeView;
import com.bpt.ui.view.physical.Contract.Event.Laytime.EditLayTimeWindow;
import com.bpt.ui.view.physical.Contract.Event.LoadingQuantity.BrowseLoadingQuantityWindow;
import com.bpt.ui.view.physical.Contract.Event.LoadingQuantity.EditLoadingQuantityWindow;
import com.bpt.ui.view.physical.Contract.Event.VesselMovement.BrowseVesselMovementView;
import com.bpt.ui.view.physical.Contract.Event.VesselMovement.EditVesselMoveMentWindow;
import com.bpt.ui.view.physical.Contract.Event.VesselNomination.BrowseVesselNominationView;
import com.bpt.ui.view.physical.Contract.Event.VesselNomination.EditVesselNominationWindow;
import com.bpt.ui.view.physical.Contract.Event.disportDeclaration.BrowseDisportDeclarationEventView;
import com.bpt.ui.view.physical.Contract.Event.disportDeclaration.EditDisportDeclarationEvent;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailEventView extends CustomComponent implements ContractTabRefresh {

	private Contract contract;
	private Table table;
	private ERPPanel panel;
	private Button addEvent;
	private BeanItemContainer<ContractShipmentEvent> container;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private EmailDataSourceHelper emailDataSourceHelper;

	private List<ContractShipmentEvent> list = new ArrayList<>();

	private final Logger logger = LoggerFactory.getLogger(ContractDetailEventView.class);

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		addEvent.addClickListener(e -> {
			// 如果当前合同没有资源的话，则不允许添加任何事件
			if (contractresourceService.findByContract(contract).size() == 0) {
				NotificationUtil.error("Current contract have not add any one resource!");
				return;
			}
			AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
			addContractEventWindow.setCaption(StringConstants.New_Event);
			addContractEventWindow.initNewEvent(contract);
			UI.getCurrent().addWindow(addContractEventWindow);
		});
	}

	public void initUI() {
		contract = new Contract();
		setCaption(StringConstants.Contract_Event);

		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");

		// 自定义容器
		panel = new ERPPanel();
		panel.setWidth("100%");
		panel.setHeight("");
		panel.setHeader("Contract Reference:");
		mainLayout.addComponent(panel);

		// 按钮
		addEvent = new Button(StringConstants.New_Event);
		addEvent.addStyleName("erp-btn erp-primary");

		panel.addHeaderComponents(addEvent);

		// 表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<ContractShipmentEvent>(ContractShipmentEvent.class);
		table.setContainerDataSource(container);
		table.setPageLength(12);

		table.setColumnHeader("eventType", StringConstants.Event_Type);
		table.setColumnHeader("eventName", StringConstants.Event_Name);
		table.setColumnHeader("eventTime", StringConstants.Event_Time);
		table.setColumnHeader("locationName", StringConstants.Location);
		table.setColumnHeader("Vessel", StringConstants.Vessel);
		table.setColumnHeader("VesselMovement", StringConstants.Vessel_Movement);
		table.setColumnHeader("Resource", StringConstants.RESOURCE_REF);
		table.setColumnHeader("dhl", StringConstants.DHL);
		table.setColumnHeader("CreateBy", StringConstants.OPERATION_USER);
		table.setColumnHeader("Action", StringConstants.ACTION);

		table.addGeneratedColumn("eventType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				return new Label(elementData.getEventId().getName());

			}
		});

		table.addGeneratedColumn("eventName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				return new Label(elementData.getEventName());

			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("eventTime", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				if (elementData.getEventTime() != null) {
					return new Label(sdf.format(elementData.getEventTime()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("locationName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;

				if (elementData.getLoadingPort() != null)
					return new Label(elementData.getLoadingPort().getName());
				else if (elementData.getUnloadingPort() != null)
					return new Label(elementData.getUnloadingPort().getName());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Vessel", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				if (elementData.getVessel() != null)
					return new Label(elementData.getVessel().getName());
				else if (elementData.getContractresource() != null) {
					List<ContractShipmentEvent> vesselNom = contractShipmentEventService
							.findByContractresourceAndEventId(elementData.getContractresource(),
									ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
					if (vesselNom.size() > 0 && vesselNom.get(0).getVessel() != null) {
						return new Label(vesselNom.get(0).getVessel().getName());
					} else
						return new Label();
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("VesselMovement", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				if (elementData.getSubeventType() != null)
					return new Label(elementData.getSubeventType().getName());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Resource", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				if (elementData.getContractresource() != null){
					if (elementData.getContractresource().getCounterpartyResource() != null)
						return new Label(elementData.getContractresource().getCounterpartyResource().getResourceRef());
					else
						return new Label(elementData.getContractresource().getResourceRef());
				}
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("CreateBy", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				if (elementData.getCreateBy() != null)
					return new Label(elementData.getCreateBy().getUserid());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				VerticalLayout actionLayout = new VerticalLayout();
				actionLayout.setWidth("320px");

				HorizontalLayout operationLayout = new HorizontalLayout();
				actionLayout.addComponent(operationLayout);

				Button editButton = new Button(StringConstants.EDIT);
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					editWindow(elementData);
				});
				// 如果是合同新增事件则不允许编辑
				if (elementData.getEventId().getId().equals(ItemConstants.CONTRACT_CREATE))
					editButton.setEnabled(false);
				else if (elementData.getEventId().getId()
						.intValue() == ItemEnum.getInstance().CONTRACT_EVENT_INTERNAL_TRANSFER.getId())
					editButton.setEnabled(false);

				Button BrowseBtn = new Button(StringConstants.Browse);
				BrowseBtn.addStyleName("link");
				BrowseBtn.addClickListener(e -> {
					browseWindow(elementData);
				});
				operationLayout.addComponents(editButton, BrowseBtn);

				if (elementData.getEventId().equals(ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem())
						|| elementData.getEventId().equals(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem())
						|| elementData.getEventId()
								.equals(ItemEnum.getInstance().CONTRACT_EVENT_DISPORT_DECLARATION.getItem())) {
					operationLayout.addComponent(buildSendEmailBtn(elementData));
				}
				// 对于资源的为CRF的报船事件需要有特殊的邮件模版
				if (elementData.getEventId().equals(ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem())) {
					operationLayout.addComponent(buildSendInsuranceEmailBtn(elementData));
				}

				return actionLayout;
			}
		});

		panel.addBodyContent(table);

		setCompositionRoot(mainLayout);
	}

	protected com.vaadin.ui.Component buildSendInsuranceEmailBtn(ContractShipmentEvent event) {
		Button btn = new Button(StringConstants.INSURANCE_EMAIL);
		btn.addStyleName("link");
		btn.addClickListener((e) -> {
			EmailDataSource email = buildInsuranceEmailDataSource(event);
			SendEmailWindow window = context.getBean(SendEmailWindow.class, email);

			String ccList = ItemEnum.getInstance().EMAIL_RECEIVER_INSURANCE_CC.getItem().getDescription();
			String teamName = event.getContract().getProfitCenter().getName();
			if(teamName!=null && teamName.contains("WuAiping")){
				ccList = ccList + "; zuodan@bptrading.com.cn; goldenblack@vip.163.com; shicaifeng@bptrading.com.cn; heluming@bptrading.com.cn";
			}else if(teamName!=null && teamName.contains("JiangJiang")){
				ccList = ccList + "; jiangjiang@brightpointtrd.com; richardcao@brightpointtrd.com";
			}else if(teamName!=null && teamName.contains("PeiKai")){
				ccList = ccList + "; peikai@brightpointtrd.com";
			}else if(teamName!=null && teamName.contains("XiaoJingLun")){
				ccList = ccList + "; xiaojl@bptrading.com.cn; xieminling@brightpointtrd.com";
			}
			
			window.setAddress(ItemEnum.getInstance().EMAIL_RECEIVER_INSURANCE_RECEIVER.getItem().getDescription());
			window.setCCAddress(ccList);
			UI.getCurrent().addWindow(window);
		});
		return btn;
	}

	private EmailDataSource buildInsuranceEmailDataSource(ContractShipmentEvent event) {
		return emailDataSourceHelper.buildInsuranceEmailDataSource(event);
	}

	private Button buildSendEmailBtn(ContractShipmentEvent event) {
		Button btn = new Button(StringConstants.EMAIL);
		btn.addStyleName("link");
		btn.addClickListener((e) -> {
			Window window = context.getBean(SendEmailWindow.class, buildEmailDataSource(event));
			UI.getCurrent().addWindow(window);
		});
		return btn;
	}

	private EmailDataSource buildEmailDataSource(ContractShipmentEvent event) {
		Item type = event.getEventId();

		if (type.equals(ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem())) {
			return emailDataSourceHelper.buildNominationEventEmailDataSource(event);
		} else if (type.equals(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem())) {
			return emailDataSourceHelper.buildMovementEventEmailDataSource(event);
		} else if (type.equals(ItemEnum.getInstance().CONTRACT_EVENT_DISPORT_DECLARATION.getItem())) {
			return emailDataSourceHelper.buidlDisportDeclarationEventEmailDataSource(event);
		}
		return null;
	}

	private void browseWindow(ContractShipmentEvent elementData) {
		switch ((int) elementData.getEventId().getId()) {
		case ItemConstants.ITEM_VESSEL_MOVEMENT:
			BrowseVesselMovementView browseVesselMovementWindow = new BrowseVesselMovementView(context);
			browseVesselMovementWindow.initData(elementData);
			UI.getCurrent().addWindow(browseVesselMovementWindow);
			break;
		case ItemConstants.ITEM_VESSEL_NOMINATION:
			BrowseVesselNominationView browseVesselNominationWindow = new BrowseVesselNominationView(context);
			browseVesselNominationWindow.initData(elementData);
			UI.getCurrent().addWindow(browseVesselNominationWindow);
			break;
		case ItemConstants.ITEM_LOADING_QUANTITY:
			BrowseLoadingQuantityWindow window = context.getBean(BrowseLoadingQuantityWindow.class);
			window.init(elementData);
			UI.getCurrent().addWindow(window);
			break;
		case ItemConstants.ITEM_Laytime:
			BrowseLaytimeView layTimewindow = new BrowseLaytimeView(context);
			layTimewindow.setWidth("1500px");
			layTimewindow.setCaption("Browse");
			layTimewindow.initData(elementData);
			UI.getCurrent().addWindow(layTimewindow);
			break;
		case ItemConstants.ITEM_DISPORT_DECLARATION:
			BrowseDisportDeclarationEventView browseDisportDeclarationEventView = new BrowseDisportDeclarationEventView(
					context);
			browseDisportDeclarationEventView.setWidth("1000px");
			browseDisportDeclarationEventView.setCaption("Browse");
			browseDisportDeclarationEventView.init(elementData);
			UI.getCurrent().addWindow(browseDisportDeclarationEventView);
			break;
		default:
			BrowseContractEventWindow browseWindow = context.getBean(BrowseContractEventWindow.class);
			browseWindow.initBrowseData(elementData);
			UI.getCurrent().addWindow(browseWindow);
			break;
		}
	}

	public void editWindow(ContractShipmentEvent elementData) {
		switch ((int) elementData.getEventId().getId()) {
		case ItemConstants.ITEM_VESSEL_NOMINATION:
			EditVesselNominationWindow editVesselNominationWindow = new EditVesselNominationWindow(context);
			editVesselNominationWindow.setWidth("900px");
			editVesselNominationWindow.setCaption(StringConstants.Edit_VesselNomination_Event);
			editVesselNominationWindow.initEditData(elementData);
			UI.getCurrent().addWindow(editVesselNominationWindow);
			break;
		case ItemConstants.ITEM_VESSEL_MOVEMENT:
			EditVesselMoveMentWindow editVesselMoveMentWindow = context.getBean(EditVesselMoveMentWindow.class);
			editVesselMoveMentWindow.setWidth("900px");
			editVesselMoveMentWindow.setCaption(StringConstants.Edit_VesselMoveMent_Event);
			editVesselMoveMentWindow.initEditData(elementData);
			UI.getCurrent().addWindow(editVesselMoveMentWindow);
			break;
		case ItemConstants.ITEM_Laytime:
			EditLayTimeWindow editLayTimeWindow = context.getBean(EditLayTimeWindow.class);
			editLayTimeWindow.setWidth("1800px");
			editLayTimeWindow.setCaption(StringConstants.Edit_Disport_Declaration_Event);
			editLayTimeWindow.initEditData(elementData);
			UI.getCurrent().addWindow(editLayTimeWindow);
			break;
		case ItemConstants.ITEM_DISPORT_DECLARATION:
			EditDisportDeclarationEvent editWindow = new EditDisportDeclarationEvent(context);
			editWindow.setWidth("1000px");
			editWindow.setCaption(StringConstants.Edit_Disport_Declaration_Event);
			editWindow.init(elementData);
			UI.getCurrent().addWindow(editWindow);
			break;
		case ItemConstants.ITEM_LOADING_QUANTITY:
			EditLoadingQuantityWindow editLoadingQuantityWindow = context.getBean(EditLoadingQuantityWindow.class);
			editLoadingQuantityWindow.init(elementData);
			UI.getCurrent().addWindow(editLoadingQuantityWindow);
			break;
		default:
			AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
			addContractEventWindow.setCaption(StringConstants.Edit_Event);
			addContractEventWindow.initEditData(elementData);
			UI.getCurrent().addWindow(addContractEventWindow);
			break;
		}

	}

	public void initDate(Contract contract) {
		this.contract = contract;
		panel.setHeader("Contract Reference: " + contract.getContractId());
		logger.debug("init" + container.size());

		if (contract.getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem())) {
			table.setVisibleColumns("eventType", "eventName", "eventTime", "locationName", "Vessel", "VesselMovement",
					"Resource", "dhl", "CreateBy", "Action");
		} else {
			table.setVisibleColumns("eventType", "eventName", "eventTime", "locationName", "Vessel", "VesselMovement",
					"Resource", "CreateBy", "Action");
		}

		table.setWidth("100%");
		// 更新Event列表
		updateTable();

	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	@Override
	public void refresh() {
		logger.debug("refresh" + container.size());
		updateTable();
	}

	// ZCX 修改出口合同Event显示列表。 关于 Vessel Nomination 和 Vessel Movement 两种状态的 Event
	// 直接显示 资源 对应的进口合同资源的 Event
	public void updateTable() {
		container.removeAllItems();
		// 报船
		Item item = itemService.findById(ItemConstants.ITEM_VESSEL_NOMINATION);
		// 船动
		Item itemMove = itemService.findById(ItemConstants.ITEM_VESSEL_MOVEMENT);
		// 结算指标
		Item aResultsEvent = ItemEnum.getInstance().CONTRACT_EVENT_ACTUAL_RESULTS.getItem();

		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) { // 出口
			list.clear();
			List<ContractShipmentEvent> contractShipmentEventList = contractShipmentEventService
					.findByContract(contract);

			for (ContractShipmentEvent event : contractShipmentEventList) {
				// 如果不是Vessel Nomination 和 Vessel Movement这两种状态 以及Actual
				// Results状态
				if (event.getEventId().getId() != ItemConstants.ITEM_VESSEL_NOMINATION
						&& event.getEventId().getId() != ItemConstants.ITEM_VESSEL_MOVEMENT) {

					list.add(event);
				}
			}
			// 当前出口合同的所有资源
			List<Contractresource> contractResourcelist = contractresourceService.findByContract(contract);
			for (Contractresource contractResource : contractResourcelist) {
				// 查询已经存在相同对手 且意向相反的合同
				if (contractResource.getCounterpartyResource() == null) {
					continue;
				}
				// 添加进口的报船事件
				List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
						.findByContractresourceAndEventId(contractResource.getCounterpartyResource(), item);
				list.addAll(contractShipmentEvents);
				// 添加进口的船动事件
				List<ContractShipmentEvent> MoveEvents = contractShipmentEventService
						.findByContractresourceAndEventId(contractResource.getCounterpartyResource(), itemMove);
				list.addAll(MoveEvents);

			}
			container.addAll(list);

		} else { // 进口
			container.addAll(contractShipmentEventService.findByContract(contract));

		}
	}
}
