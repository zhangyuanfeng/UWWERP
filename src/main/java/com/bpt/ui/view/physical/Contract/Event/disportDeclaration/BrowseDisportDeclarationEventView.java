package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.DisportDeclarationService;
import com.constant.ItemConstants;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseDisportDeclarationEventView extends Window {

	private EventInfoCard eventInfoCard;
	private ResourceInfoCard resoruceInfoCard;
	private AttachmentCard attachmentCard;
	private VerticalLayout cardLayout;
	
	private DisportDeclarationService disportDeclarationService;
	private ContractShipmentEventService contractShipmentEventService;
	private BLResourceMappingService blResourceMappingService;

	private ApplicationContext context;

	public BrowseDisportDeclarationEventView(@Autowired ApplicationContext context) {
		this.context = context;
		
		disportDeclarationService = context.getBean(DisportDeclarationService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		
		center();
		initUI();
	}

	public void init(ContractShipmentEvent contractShipmentEvent) {
		// 设置事件信息
		eventInfoCard.init(contractShipmentEvent);
		// 设置附件信息
		attachmentCard.init(contractShipmentEvent.getContractEventFileList());
		
		// 设置资源信息
		Contractresource resource = contractShipmentEvent.getContractresource();

		// 设置船信息
		Item eventType = new Item();
		eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				eventType);
		Ship ship = null;
		for (ContractShipmentEvent event : events) {
			if (event.getVessel() != null) {
				ship = event.getVessel();
				break;
			}
		}

		// 提单总量
		Double loadTotalQty = blResourceMappingService.getLoadTotalQty(resource);

		// 设置资源信息
		resoruceInfoCard.init(resource, loadTotalQty, ship);

		List<DisportDeclaration> list = disportDeclarationService.findByResource(resource);
		if (!ObjectUtils.isEmpty(list)) {
			BrowseDisportDeclarationCard card = context.getBean(BrowseDisportDeclarationCard.class);
			cardLayout.addComponent(card);
		}
	}

	private void initUI() {
		// 自定义容器
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);
		
		// 输入信息
		HorizontalLayout mainLayout = buildMainLayout();
		panel.setContent(mainLayout);
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		VerticalLayout layoutLayout = new VerticalLayout();
		panel.setContent(layoutLayout);
		layoutLayout.setWidth("100%");
		
		// 填方卡片的布局
		cardLayout = new VerticalLayout();
		layoutLayout.addComponent(cardLayout);
		layoutLayout.setExpandRatio(cardLayout, 1f);
		
		cardLayout.removeAllComponents();
	}

	// 输入信息，包括基本字段以及附件
	private HorizontalLayout buildMainLayout() {

		// 水平布局
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");

		// 左侧录入信息
		VerticalLayout leftLayout = new VerticalLayout();
		mainLayout.addComponent(leftLayout);
		leftLayout.setWidth("300px");
		
		eventInfoCard = new EventInfoCard();
		leftLayout.addComponent(eventInfoCard);
		
		VerticalLayout secondLayout = new VerticalLayout();
		mainLayout.addComponent(secondLayout);
		secondLayout.setWidth("300px");
		
		resoruceInfoCard = new ResourceInfoCard();
		secondLayout.addComponent(resoruceInfoCard);

		// 右侧附件信息
		VerticalLayout attachmentLayout = new VerticalLayout();
		mainLayout.addComponent(attachmentLayout);
		secondLayout.setWidth("300px");
		attachmentLayout.setSpacing(true);
		
		attachmentCard = new AttachmentCard(context);
		attachmentLayout.addComponent(attachmentCard);

		return mainLayout;
	}
}
