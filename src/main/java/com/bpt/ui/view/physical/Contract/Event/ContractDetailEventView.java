package com.bpt.ui.view.physical.Contract.Event;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.ContractTabRefresh;
import com.bpt.ui.view.physical.Contract.Event.LoadingQuantity.LoadingQuantityWindow;
import com.bpt.ui.view.physical.Contract.Event.disportDeclaration.BrowseDisportDeclarationEventView;
import com.constant.ItemConstants;
import com.bpt.ui.view.physical.Contract.Event.VesselMovement.BrowseVesselMovementView;
import com.bpt.ui.view.physical.Contract.Event.VesselNomination.BrowseVesselNominationView;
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

	private ApplicationContext context;
	private Contract contract;
	private Table table;
	private ContractShipmentEventService contractShipmentEventService;
	private BeanItemContainer<ContractShipmentEvent> container;
	private ERPPanel panel;

	public ContractDetailEventView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		setCaption("Contract Event");

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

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
		Button addContract = new Button("New Event");
		addContract.addStyleName("erp-btn erp-primary");
		// addContract.addStyleName(ValoTheme.BUTTON_PRIMARY);
		addContract.addClickListener(e -> {
			AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
			addContractEventWindow.setCaption("New Event");
			addContractEventWindow.initNewEvent(contract);
			UI.getCurrent().addWindow(addContractEventWindow);
		});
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

				editButton.addClickListener(e -> {
					AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
					addContractEventWindow.setCaption("Edit Event");
					addContractEventWindow.initEditData(elementData);
					UI.getCurrent().addWindow(addContractEventWindow);
				});
				editButton.setStyleName("link");

				Button BrowseBtn = new Button("Browse");
				BrowseBtn.addStyleName("link");
				BrowseBtn.addClickListener(e -> {
					// 取出事件类型
					Item eventType = elementData.getEventId();

					// 根据事件类型的不同跳转到不同的界面进行后续相关的处理
					switch ((int) eventType.getId()) {
					case ItemConstants.ITEM_DISPORT_DECLARATION:
						// 跳转到报盘处理界面
						BrowseDisportDeclarationEventView browse = new BrowseDisportDeclarationEventView(context);
						browse.setCaption("Browse");
						browse.init(elementData);
						UI.getCurrent().addWindow(browse);
						break;
					// 跳转
					default:
						BrowseContractEventWindow browseContractEventWindow = new BrowseContractEventWindow(context);
						browseContractEventWindow.setCaption("Browse");
						browseContractEventWindow.initBrowseData(elementData);
						UI.getCurrent().addWindow(browseContractEventWindow);
						break;
					}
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

	public void browseWindow(ContractShipmentEvent elementData) {
		switch ((int) elementData.getEventId().getId()) {
		case ItemConstants.ITEM_Vessel_Movement:
			BrowseVesselMovementView browseVesselMovementWindow = new BrowseVesselMovementView(context);
			browseVesselMovementWindow.setWidth("800px");
			browseVesselMovementWindow.setCaption("Browse");
			browseVesselMovementWindow.initData(elementData);
			UI.getCurrent().addWindow(browseVesselMovementWindow);
			break;
		case ItemConstants.ITEM_VESSEL_NOMINATION:
			BrowseVesselNominationView browseVesselNominationWindow = new BrowseVesselNominationView(context);
			browseVesselNominationWindow.setWidth("800px");
			browseVesselNominationWindow.setCaption("Browse");
			browseVesselNominationWindow.initData(elementData);
			UI.getCurrent().addWindow(browseVesselNominationWindow);
			break;
		case ItemConstants.ITEM_LOADING_QUANTITY:
			LoadingQuantityWindow window = context.getBean(LoadingQuantityWindow.class);
			window.setCaption("Browse");
			window.init(elementData);
			UI.getCurrent().addWindow(window);
			break;
		default:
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
