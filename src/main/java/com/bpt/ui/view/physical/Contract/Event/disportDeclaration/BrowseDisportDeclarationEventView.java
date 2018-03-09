package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.math.BigDecimal;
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
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseDisportDeclarationEventView extends Window {

	private EventInfoCard eventInfoCard;
	private DDResourceInfoCard resoruceInfoCard;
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
		BigDecimal loadTotalQty = blResourceMappingService.getLoadTotalQty(resource);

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
		mainLayout.setWidth("1000px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		HorizontalLayout contentLayout = new HorizontalLayout();
		contentLayout.setWidth("100%");
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		
		// 左侧录入信息
		VerticalLayout leftLayout = new VerticalLayout();
		contentLayout.addComponent(leftLayout);
//		contentLayout.setExpandRatio(leftLayout, 3.0f);
		
		eventInfoCard = new EventInfoCard();
		leftLayout.addComponent(eventInfoCard);
		eventInfoCard.setCaption(StringConstants.Event_Info);
		
		resoruceInfoCard = new DDResourceInfoCard(context);
		leftLayout.addComponent(resoruceInfoCard);
		resoruceInfoCard.setCaption(StringConstants.ResourceLayout_Info);

		// 右侧附件信息
		VerticalLayout attachmentLayout = new VerticalLayout();
		contentLayout.addComponent(attachmentLayout);
//		contentLayout.setExpandRatio(attachmentLayout, 2.0f);
		
		attachmentCard = new AttachmentCard(context);
		attachmentLayout.addComponent(attachmentCard);
		attachmentLayout.setComponentAlignment(attachmentCard, Alignment.TOP_RIGHT);
		attachmentCard.setCaption(StringConstants.Attachment_Info);
		attachmentCard.setWidth("90%");
		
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
