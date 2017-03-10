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
			for (DisportDeclaration disportDeclaration : list) {
				BrowseDisportDeclarationCard card = context.getBean(BrowseDisportDeclarationCard.class);
				card.init(disportDeclaration);
				cardLayout.addComponent(card);
			}
		}
	}

	private void initUI() {
		// 自定义容器
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);
		
		// 输入信息
		VerticalLayout mainLayout = new VerticalLayout();
		panel.setContent(mainLayout);
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		HorizontalLayout contentLayout = new HorizontalLayout();
		contentLayout.setWidth("100%");
		mainLayout.addComponent(contentLayout);
		
		// 左侧录入信息
		VerticalLayout InfoLayout = new VerticalLayout();
		contentLayout.addComponent(InfoLayout);
		contentLayout.setExpandRatio(InfoLayout, 3 * 1.0F);
		InfoLayout.setCaption("Event Info");
		
		eventInfoCard = new EventInfoCard();
		InfoLayout.addComponent(eventInfoCard);
		
		VerticalLayout resourceLayout = new VerticalLayout();
		contentLayout.addComponent(resourceLayout);
		contentLayout.setExpandRatio(resourceLayout, 3 * 1.0F);
		resourceLayout.setCaption("ResourceLayout Info");
		
		resoruceInfoCard = new ResourceInfoCard();
		resourceLayout.addComponent(resoruceInfoCard);

		// 右侧附件信息
		VerticalLayout attachmentLayout = new VerticalLayout();
		contentLayout.addComponent(attachmentLayout);
		contentLayout.setExpandRatio(attachmentLayout, 4 * 1.0F);
		attachmentLayout.setCaption("Attachment Info");
		
		attachmentCard = new AttachmentCard(context);
		attachmentLayout.addComponent(attachmentCard);
		
		VerticalLayout listLayout = new VerticalLayout();
		mainLayout.addComponent(listLayout);
		listLayout.setWidth("100%");
		
		// 填方卡片的布局
		cardLayout = new VerticalLayout();
		listLayout.addComponent(cardLayout);
		listLayout.setExpandRatio(cardLayout, 1f);
		
		cardLayout.removeAllComponents();
	}
}
