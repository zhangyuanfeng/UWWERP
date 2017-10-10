package com.bpt.ui.view.physical.Contract.Event.VesselNomination;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractView;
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
@SpringView(name = VesselNominationView.VESSEL_NOMINATION_VIEW)
public class VesselNominationView extends AbstractEventView implements BaseView {

	public final static String VESSEL_NOMINATION_VIEW = "vesselNominationView";

	private List<VesselNominationCard> cards = new ArrayList<>();
	private VerticalLayout cardLayout;
	private Button submtit;

	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	public void refreshShip() {
		for (VesselNominationCard card : cards) {
			card.initShip();
		}
	}

	private void initEvent() {
		submtit.addClickListener(e -> {
			// 保存
			int num = 0;
			for (VesselNominationCard card : cards) {
				Boolean ba = card.submit();
				if(ba == false){
					num+=1;
				}
			}
			if(num == 0){
				submitAfter();
				NotificationUtil.success("Sumbit success!");
			}
			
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
			VesselNominationCard card = context.getBean(VesselNominationCard.class, this);
			card.init(contractShipmentEvent, index);
			cardLayout.addComponent(card);
			cards.add(card);
			index++;
		}

		if (contractShipmentEvents.size() > 1) {
			// 获取第一个卡片
			VesselNominationCard card = cards.get(0);
			card.setBtnVisible(true);
		}
	}
	
	public void copyData(ContractShipmentEvent event){
		for(VesselNominationCard card:cards){
			card.updateData(event);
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
		return VESSEL_NOMINATION_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ContractView.CONTRACT_VIEW;
	}

}
