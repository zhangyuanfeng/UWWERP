package com.bpt.ui;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.interfaces.api.BLResourceMappingController;
import com.bpt.interfaces.api.ContractController;
import com.bpt.interfaces.api.ContractCostController;
import com.bpt.interfaces.api.ContractCostDetailController;
import com.bpt.interfaces.api.ContractCostPriceDetailController;
import com.bpt.interfaces.api.ContractInvoiceController;
import com.bpt.interfaces.api.ContractInvoiceDetailController;
import com.bpt.interfaces.api.ContractInvoiceOffsetController;
import com.bpt.interfaces.api.ContractShipmentEventController;
import com.bpt.interfaces.api.ContractresourceController;
import com.bpt.interfaces.api.ContractresourcePriceController;
import com.bpt.interfaces.api.LadingbillController;
import com.bpt.interfaces.api.MarketElementController;
import com.bpt.interfaces.api.ResourceComponentController;
import com.bpt.interfaces.api.ResourceComponentPenaltyController;
import com.bpt.interfaces.api.ResourcePriceQpController;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractCostDetailService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.MarketElementService;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.vaadin.annotations.Widgetset;
import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings({ "serial", "deprecation" })
@SpringUI(path = "test")
@Widgetset("com.vaadin.v7.Vaadin7WidgetSet")
public class TestUI extends UI {
	@Autowired
	private BLResourceMappingService bLResourceMappingService;

	@Autowired
	private BLResourceMappingController bLResourceMappingController;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractController contractController;
	@Autowired
	private ContractCostController contractCostController;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private ContractCostDetailController contractCostDetailController;
	@Autowired
	private ContractCostDetailService contractCostDetailService;
	@Autowired
	private ContractCostPriceDetailController contractCostPriceDetailController;
	@Autowired
	private ContractCostPriceDetailService contractCostPriceDetailService;
	@Autowired
	private ContractInvoiceController contractInvoiceController;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractInvoiceDetailController contractInvoiceDetailController;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractInvoiceOffsetController contractInvoiceOffsetController;
	@Autowired
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	@Autowired
	private ContractresourceController contractresourceController;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractresourcePriceController contractresourcePriceController;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ContractShipmentEventController contractShipmentEventController;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private LadingbillController ladingbillController;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private MarketElementController marketElementController;
	@Autowired
	private MarketElementService marketElementService;
	@Autowired
	private ResourceComponentController resourceComponentController;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ResourceComponentPenaltyController resourceComponentPenaltyController;
	@Autowired
	private ResourceComponentPenaltyService resourceComponentPenaltyService;
	@Autowired
	private ResourcePriceQpController resourcePriceQpController;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;

	@Override
	protected void init(VaadinRequest request) {
		setSizeFull();

		Panel panel = new Panel();
		panel.setSizeFull();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		panel.setContent(mainLayout);

		// BLResourceMapping
		mainLayout.addComponent(new SendComponent("BLResourceMapping") {
			@Override
			public void handle(Integer id) {
				bLResourceMappingController.sendBLResourceMapping(bLResourceMappingService.findById(id));
			}
		});
		// Contract
		mainLayout.addComponent(new SendComponent("Contract") {
			@Override
			public void handle(Integer id) {
				contractController.sendContract(contractService.findById(id));
			}
		});
		// ContractCost
		mainLayout.addComponent(new SendComponent("ContractCost") {
			@Override
			public void handle(Integer id) {
				contractCostController.sendContractCost(contractCostService.findById(id));
			}
		});
		// ContractCostDetail
		mainLayout.addComponent(new SendComponent("ContractCostDetail") {
			@Override
			public void handle(Integer id) {
				contractCostDetailController.sendContractCostDetail(contractCostDetailService.findById(id));
			}
		});
		// contractCostPriceDetail
		mainLayout.addComponent(new SendComponent("ContractCostPriceDetail") {
			@Override
			public void handle(Integer id) {
				contractCostPriceDetailController
						.sendContractCostPriceDetail(contractCostPriceDetailService.findById(id));
			}
		});
		// ContractInvoice
//		mainLayout.addComponent(new SendComponent("ContractInvoice") {
//			@Override
//			public void handle(Integer id) {
//				contractInvoiceController.sendContractInvoice(contractInvoiceService.findById(id));
//			}
//		});
		// ContractInvoiceDetail
		mainLayout.addComponent(new SendComponent("ContractInvoiceDetail") {
			@Override
			public void handle(Integer id) {
				contractInvoiceDetailController.sendContractInvoiceDetail(contractInvoiceDetailService.findById(id));
			}
		});
		// ContractInvoiceOffset
		mainLayout.addComponent(new SendComponent("ContractInvoiceOffset") {
			@Override
			public void handle(Integer id) {
				contractInvoiceOffsetController.sendContractInvoiceOffset(contractInvoiceOffsetService.findById(id));
			}
		});
		// Contractresource
		mainLayout.addComponent(new SendComponent("Contractresource") {
			@Override
			public void handle(Integer id) {
				contractresourceController.sendContractresource(contractresourceService.findById(id));
			}
		});
		// ContractResourcePrice
		mainLayout.addComponent(new SendComponent("ContractResourcePrice") {
			@Override
			public void handle(Integer id) {
				contractresourcePriceController.sendContractResourcePrice(contractresourcePriceService.findById(id));
			}
		});
		// ContractShipmentEvent
		mainLayout.addComponent(new SendComponent("ContractShipmentEvent") {
			@Override
			public void handle(Integer id) {
				contractShipmentEventController.sendContractShipmentEvent(contractShipmentEventService.findById(id));
			}
		});
		// Ladingbill
		mainLayout.addComponent(new SendComponent("Ladingbill") {
			@Override
			public void handle(Integer id) {
				ladingbillController.sendLadingbill(billLadingService.findById(id));
			}
		});
		// MarketElement
		mainLayout.addComponent(new SendComponent("MarketElement") {
			@Override
			public void handle(Integer id) {
				marketElementController.sendMarketElement(marketElementService.findById(id));
			}
		});
		// ResourceComponent
		mainLayout.addComponent(new SendComponent("ResourceComponent") {
			@Override
			public void handle(Integer id) {
				resourceComponentController.sendResourceComponent(resourceComponentService.findById(id));
			}
		});
		// ResourceComponentPenalty
		mainLayout.addComponent(new SendComponent("ResourceComponentPenalty") {
			@Override
			public void handle(Integer id) {
				resourceComponentPenaltyController
						.sendResourceComponentPenalty(resourceComponentPenaltyService.findById(id));
			}
		});
		// ResourcePriceQp
		mainLayout.addComponent(new SendComponent("ResourcePriceQp") {
			@Override
			public void handle(Integer id) {
				resourcePriceQpController.sendResourcePriceQp(resourcePriceQPService.findById(id));
			}
		});
	}

	abstract class SendComponent extends HorizontalLayout implements Handler {

		public SendComponent(String name) {
			setSpacing(true);

			Label caption = new Label(name);
			caption.setWidth("300px");
			addComponent(caption);

			TextField textField = new TextField();
			addComponent(textField);

			Button sendBtn = new Button("Send >> ");
			addComponent(sendBtn);
			sendBtn.addClickListener((e) -> {
				if (textField.getValue().isEmpty())
					return;
				Integer id = Integer.parseInt(textField.getValue());
				handle(id);
			});
		}

	}

	public interface Handler {
		void handle(Integer id);
	}

}
