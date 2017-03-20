package com.bpt.ui.view.physical.Contract.Event;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.ContractTabRefresh;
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
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailEventView extends CustomComponent implements ContractTabRefresh {

	private Contract contract;
	private Table table;
	private ERPPanel panel;
	private Button addContract;
	private BeanItemContainer<ContractShipmentEvent> container;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		addContract.addClickListener(e -> {
			// 如果当前合同没有资源的话，则不允许添加任何事件
			if (contractresourceService.findByContract(contract).size() == 0) {
				NotificationUtil.error("Current contract have not add any one resource!");
				return;
			}
			AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
			addContractEventWindow.setCaption("New Event");
			addContractEventWindow.initNewEvent(contract);
			UI.getCurrent().addWindow(addContractEventWindow);
		});
	}

	public void initUI() {
		contract = new Contract();
		setCaption("Contract Event");

		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");

		// 自定义容器
		panel = new ERPPanel();
		panel.setHeight("");
		panel.setHeader("Contract Reference:");
		mainLayout.addComponent(panel);

		// 按钮
		addContract = new Button("New Event");
		addContract.addStyleName("erp-btn erp-primary");
		// addContract.addStyleName(ValoTheme.BUTTON_PRIMARY);

		panel.addHeaderComponents(addContract);

		// 表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<ContractShipmentEvent>(ContractShipmentEvent.class);
		table.setContainerDataSource(container);
		table.setPageLength(12);

		table.setColumnHeader("eventType", "Event Type");
		table.setColumnHeader("eventName", "Event Name");
		table.setColumnHeader("eventTime", "Event Time");
		table.setColumnHeader("locationName", "Location");
		table.setColumnHeader("Vessel", "Vessel");
		table.setColumnHeader("Resource", "Resource");
		table.setColumnHeader("Detail", "Detail");
		table.setColumnHeader("Action", "Action");

		table.addGeneratedColumn("eventType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				return new Label(elementData.getEventId().getName());

			}
		});

		table.addGeneratedColumn("Detail", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				return new Label(elementData.getDetail());

			}
		});

		table.addGeneratedColumn("eventName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				return new Label(elementData.getEventName());

			}
		});

		table.addGeneratedColumn("locationName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				if (elementData.getLocation() != null)
					return new Label(elementData.getLocation().getCity().getName() + ","
							+ elementData.getLocation().getCountry().getName());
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
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Resource", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				if (elementData.getContractresource() != null)
					return new Label(elementData.getContractresource().getResourceRef());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				Button editButton = new Button("Edit");
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					editWindow(elementData);
				});
				// 如果是合同新增事件则不允许编辑
				if (elementData.getEventId().getId().equals(ItemConstants.CONTRACT_CREATE))
					editButton.setEnabled(false);

				Button BrowseBtn = new Button("Browse");
				BrowseBtn.addStyleName("link");
				BrowseBtn.addClickListener(e -> {
					browseWindow(elementData);
				});
				operationLayout.addComponents(editButton, BrowseBtn);
				return operationLayout;
			}
		});

		table.setVisibleColumns("eventType", "eventName", "eventTime", "locationName", "Vessel", "Resource", "Detail",
				"Action");
		table.setWidth("100%");
		panel.addBodyContent(table);

		setCompositionRoot(mainLayout);
	}

	private void editWindow(ContractShipmentEvent elementData) {
		switch ((int) elementData.getEventId().getId()) {
		case ItemConstants.ITEM_LOADING_QUANTITY:
			EditLoadingQuantityWindow editLoadingQuantityWindow = context.getBean(EditLoadingQuantityWindow.class);
			editLoadingQuantityWindow.init(elementData);
			UI.getCurrent().addWindow(editLoadingQuantityWindow);
			break;
		default:
			AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
			addContractEventWindow.setCaption("Edit Event");
			addContractEventWindow.initEditData(elementData);
			UI.getCurrent().addWindow(addContractEventWindow);
			break;
		}

	}

	private void browseWindow(ContractShipmentEvent elementData) {
		switch ((int) elementData.getEventId().getId()) {
		case ItemConstants.ITEM_Vessel_Movement:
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
	
	public void editWindow(ContractShipmentEvent elementData){
		switch ((int) elementData.getEventId().getId()) {
		case ItemConstants.ITEM_VESSEL_NOMINATION:
			EditVesselNominationWindow editVesselNominationWindow = new EditVesselNominationWindow(context);
			editVesselNominationWindow.setWidth("900px");
			editVesselNominationWindow.setCaption("Edit VesselNomination Event");
			editVesselNominationWindow.initEditData(elementData);
			UI.getCurrent().addWindow(editVesselNominationWindow);
			break;
		case ItemConstants.ITEM_VESSEL_MOVEMENT:
			EditVesselMoveMentWindow editVesselMoveMentWindow = context.getBean(EditVesselMoveMentWindow.class);
			editVesselMoveMentWindow.setWidth("900px");
			editVesselMoveMentWindow.setCaption("Edit VesselMoveMent Event");
			editVesselMoveMentWindow.initEditData(elementData);
			UI.getCurrent().addWindow(editVesselMoveMentWindow);
			break;

		case ItemConstants.ITEM_DISPORT_DECLARATION:
			EditDisportDeclarationEvent editWindow = new EditDisportDeclarationEvent(context);
			editWindow.setWidth("1000px");
			editWindow.setCaption("Edit Disport Declaration Event");
			editWindow.init(elementData);
			UI.getCurrent().addWindow(editWindow);
			break;
		default:
			AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
			addContractEventWindow.setCaption("Edit Event");
			addContractEventWindow.initEditData(elementData);
			UI.getCurrent().addWindow(addContractEventWindow);
			break;
		}
		
	}

	public void initDate(Contract contract) {
		this.contract = contract;
		panel.setHeader("Contract Reference: " + contract.getContractId());
		container.removeAllItems();
		container.addAll(contractShipmentEventService.findByContract(contract));
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	@Override
	public void refresh() {
		container.removeAllItems();
		container.addAll(contractShipmentEventService.findByContract(contract));
	}

}
