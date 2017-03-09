package com.bpt.ui.view.physical.Contract.Event.VesselMovement;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.util.NotificationUtil;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@SpringView(name = VesselMovementView.VESSEL_MOVEMENT_VIEW)
public class VesselMovementView extends CustomComponent implements BaseView{
	
	public final static String VESSEL_MOVEMENT_VIEW = "vesselMoveMentView";
	private VerticalLayout cardLayout;
	private Button submtit;
	private List<VesselMovementCard> cards = new ArrayList<>();
	private Contract contract;
	
	@Autowired
	private ApplicationContext context;

	
	@PostConstruct
	private void init(){
		initUI();
		initEvent();
	}
	
	private void initUI(){
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15 erp-scrollable-y");
		setCompositionRoot(mainLayout);

		// 提交
		submtit = new Button("Sumbit");
		submtit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submtit);

		// 填方卡片的布局
		cardLayout = new VerticalLayout();
		mainLayout.addComponent(cardLayout);
		mainLayout.setExpandRatio(cardLayout, 1f);
	}

	private void initEvent(){
		submtit.addClickListener(e -> {
			//保存前判断是否可以保存，有值为空否
			for (VesselMovementCard card : cards) {
				if(card.getFail()){
					NotificationUtil.error("Sumbit fail!");;
					return;
				}
			}					
			// 保存
			for (VesselMovementCard card : cards) {
				card.submit();				
			}
			submitAfter();

		});

	}
	
	public void init(List<ContractShipmentEvent> contractShipmentEvents){
		cardLayout.removeAllComponents();
          contract=null;
		int index = 1;
		for (ContractShipmentEvent contractShipmentEvent : contractShipmentEvents) {
			VesselMovementCard card = context.getBean(VesselMovementCard.class);
			card.init(contractShipmentEvent, index);
			cardLayout.addComponent(card);
			cards.add(card);
			contract=contractShipmentEvent.getContract();
			index++;
		}

	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		
	}

	@Override
	public String getPathName() {
		return "Vessel Movement";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return VESSEL_MOVEMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ContractView.CONTRACT_VIEW;
	}

	//保存后跳转
	public void submitAfter(){
		UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
		ContractDetail view =(ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
        view.initData(contract);
        view.setSelectedTab(view.getContractDetailEventView());		
	}
	
}
