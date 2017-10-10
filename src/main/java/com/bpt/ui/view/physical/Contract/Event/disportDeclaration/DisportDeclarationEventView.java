package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Event.AbstractEventView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@SpringView(name = DisportDeclarationEventView.DISPORT_DECLARATION_VIEW)
public class DisportDeclarationEventView extends AbstractEventView implements BaseView {

	public final static String DISPORT_DECLARATION_VIEW = "disportDeclarationView";

	private Contract contract;
	private List<DisportDeclarationEventCard> cards = new ArrayList<>();

	private VerticalLayout cardLayout;
	private Button submtit;
	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		submtit.addClickListener(e -> {
			if (ObjectUtils.isEmpty(cards)) {
				NotificationUtil.error("Then Event have at least one Resource.");
				return ;
			}
			
			for (DisportDeclarationEventCard card_p : cards) {
				if (!card_p.checkSubmit())
					return ;
				
				List<DisportDeclarationCard> card_cs = card_p.getCards();
				
				for (DisportDeclarationCard card_c : card_cs) {
					if (!card_c.checkSubmit())
						return ;
				}
			}
			
			// 保存
			for (DisportDeclarationEventCard card : cards) {
				card.submit();
			}
			
			submitAfter();
			NotificationUtil.success("Sumbit success!");
		});
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15 erp-scrollable-y");
		// panel.setContent(mainLayout);
		setCompositionRoot(mainLayout);

		// 提交
		submtit = new Button(StringConstants.SUBMIT);
		submtit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submtit);

		// 填方卡片的布局
		cardLayout = new VerticalLayout();
		mainLayout.addComponent(cardLayout);
		mainLayout.setExpandRatio(cardLayout, 1f);

	}

	public void init(List<ContractShipmentEvent> contractShipmentEvents) {
		cardLayout.removeAllComponents();

		int index = 1;
		for (ContractShipmentEvent contractShipmentEvent : contractShipmentEvents) {
			DisportDeclarationEventCard card = context.getBean(DisportDeclarationEventCard.class);
			card.init(contractShipmentEvent, index);
			cardLayout.addComponent(card);
			cards.add(card);
			index++;

			if (contract == null)
				contract = contractShipmentEvent.getContract();
			else
				continue;
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@Override
	public String getPathName() {
		return StringConstants.Vessel_Nomination;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return DISPORT_DECLARATION_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ContractDetail.CONTRACT_DETAIL;
	}

}
