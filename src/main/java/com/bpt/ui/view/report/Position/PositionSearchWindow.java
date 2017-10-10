package com.bpt.ui.view.report.Position;

import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.vaadin.hene.popupbutton.PopupButton;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ItemService;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PositionSearchWindow extends Window {
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyTeamService companyTeamService;
	@Autowired
	private CommodityService commodityService;

	private OptionGroup counterpartyBuyerValue;
	private OptionGroup counterpartySellerValue;
	private OptionGroup commodityValue;
	private OptionGroup commodityGroupValue;
	private OptionGroup profitCenterValue;
	private DateField qpMonthStart;
	private DateField qpMonthEnd;

	private BeanItemContainer<Company> counterpartyBuyerContainer;
	private BeanItemContainer<Company> counterpartySellerContainer;
	private BeanItemContainer<Commodity> commodityContainer;
	private BeanItemContainer<Item> commodityGroupContainer;
	private BeanItemContainer<CompanyTeam> profitCenterContainer;
	private Button sumbit;
	private PositionSearch panel;
	private PositionRequest positionRequest;
	private OptionGroupPopup commodityPopup;
	private OptionGroupPopup profitCenterPopup;
	private OptionGroupPopup commodityGroupPopup;
	private OptionGroupPopup counterpartyBuyerPopup;
	private OptionGroupPopup counterpartySellerPopup;

	public PositionSearchWindow(PositionSearch panel) {
		this.panel = panel;
	}

	@PostConstruct
	private void init() {
		positionRequest = this.panel.getPositionRequest();
		initUI();
		initEvent();
		initData();
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("1000px");
		setCaption(StringConstants.Set_Condition);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		GridLayout gridLayout = buildInput();
		mainLayout.addComponent(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(sumbit);
		mainLayout.setComponentAlignment(sumbit, Alignment.MIDDLE_CENTER);
	}

	private GridLayout buildInput() {
		GridLayout gridLayout = new GridLayout(4, 4);
		gridLayout.addStyleName("erp-form");
		
		Label commodityLabel=new Label("Commodity");
		gridLayout.addComponent(commodityLabel,0,0);
		commodityValue=new OptionGroup();
		commodityValue.setMultiSelect(true);
		commodityContainer=new BeanItemContainer<Commodity>(Commodity.class);
		commodityValue.setContainerDataSource(commodityContainer);
		commodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityValue.setItemCaptionPropertyId("shortName");
		commodityPopup = ogToPopup(commodityValue);
//		commodityPopup.setStyleName("numberfilterpopup");
//		commodityPopup.setImmediate(true);
		gridLayout.addComponent(commodityPopup,1,0);
		
		Label commodityGroupLabel=new Label("Commodity Group");
		gridLayout.addComponent(commodityGroupLabel,2,0);
		commodityGroupValue=new OptionGroup();
		commodityGroupContainer=new BeanItemContainer<Item>(Item.class);
		commodityGroupValue.setContainerDataSource(commodityGroupContainer);
		commodityGroupValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityGroupValue.setItemCaptionPropertyId("name");
		commodityGroupPopup = ogToPopup(commodityGroupValue);
		gridLayout.addComponent(commodityGroupPopup,3,0);
		
		Label counterpartyBuyerLabel=new Label("Counterparty-Buyer");
		gridLayout.addComponent(counterpartyBuyerLabel,0,1);
		counterpartyBuyerValue=new OptionGroup();
		counterpartyBuyerContainer=new BeanItemContainer<Company>(Company.class);
		counterpartyBuyerValue.setContainerDataSource(counterpartyBuyerContainer);
		counterpartyBuyerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyBuyerValue.setItemCaptionPropertyId("companyCode");
		counterpartyBuyerPopup = ogToPopup(counterpartyBuyerValue);
		gridLayout.addComponent(counterpartyBuyerPopup,1,1);
		
		Label counterpartySellerLabel=new Label("Counterparty-Seller");
		gridLayout.addComponent(counterpartySellerLabel,2,1);
		counterpartySellerValue=new OptionGroup();
		counterpartySellerContainer=new BeanItemContainer<Company>(Company.class);
		counterpartySellerValue.setContainerDataSource(counterpartySellerContainer);
		counterpartySellerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartySellerValue.setItemCaptionPropertyId("companyCode");
		counterpartySellerPopup = ogToPopup(counterpartySellerValue);
		gridLayout.addComponent(counterpartySellerPopup,3,1);
		
		Label qpMonthStartLabel=new Label("QP Month From:");
		gridLayout.addComponent(qpMonthStartLabel,0,2);
		qpMonthStart=new DateField();
		gridLayout.addComponent(qpMonthStart,1,2);
		
		Label qpMonthEndLabel=new Label("to");
		gridLayout.addComponent(qpMonthEndLabel,2,2);
		qpMonthEnd=new DateField();
		gridLayout.addComponent(qpMonthEnd,3,2);
		
		Label profitCenterLabel=new Label("Profit Center");
		gridLayout.addComponent(profitCenterLabel,0,3);
		profitCenterValue=new OptionGroup();
		profitCenterContainer=new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		profitCenterValue.setContainerDataSource(profitCenterContainer);
		profitCenterValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		profitCenterValue.setItemCaptionPropertyId("name");
		profitCenterPopup = ogToPopup(profitCenterValue);
		gridLayout.addComponent(profitCenterPopup,1,3);
		
		return gridLayout;
	}

	private OptionGroupPopup ogToPopup(OptionGroup value) {
		OptionGroupPopup commodityPopup=new OptionGroupPopup(value,positionRequest);
		commodityPopup.setWidth(50, Unit.PERCENTAGE);
		commodityPopup.setImmediate(true);
//		HorizontalLayout commodityLayout = new HorizontalLayout();
//		commodityLayout.addComponent(value);
//		commodityPopup.setContent(commodityLayout);
		return commodityPopup;
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {
			if (commodityValue.getValue() != null) {
				positionRequest.setCommodity((Set<Commodity>) commodityValue.getValue());
			} else {
				positionRequest.setCommodity(null);
			}
			if (counterpartyBuyerValue.getValue() != null) {
				positionRequest.setCounterpartyBuyer((Set<Company>) counterpartyBuyerValue.getValue());
			} else {
				positionRequest.setCounterpartyBuyer(null);
			}
			if (counterpartySellerValue.getValue() != null) {
				positionRequest.setCounterpartySeller((Set<Company>) counterpartySellerValue.getValue());
			} else {
				positionRequest.setCounterpartySeller(null);
			}
			if (commodityGroupValue.getValue() != null) {
				positionRequest.setCommodityGroup((Set<Item>) commodityGroupValue.getValue());
			} else {
				positionRequest.setCommodityGroup(null);
			}
			if (profitCenterValue.getValue() != null) {
				positionRequest.setProfitCenter((Set<CompanyTeam>) profitCenterValue.getValue());
			} else {
				positionRequest.setProfitCenter(null);
			}
			if (qpMonthStart.getValue() != null) {
				positionRequest.setQpMonthStart(qpMonthStart.getValue());
			} else {
				positionRequest.setQpMonthStart(null);
			}
			if (qpMonthEnd.getValue() != null) {
				positionRequest.setQpMonthEnd(qpMonthEnd.getValue());
			} else {
				positionRequest.setQpMonthEnd(null);
			}
			panel.craeteUI(positionRequest);

			close();
		});

	}

	private void initData() {
		commodityGroupContainer.addAll(itemService.findByGroup(3));
		profitCenterContainer.addAll(companyTeamService.findAll());
		commodityContainer.addAll(commodityService.findAll());
		counterpartyBuyerContainer.addAll(companyService.findNotBySelf());
		counterpartySellerContainer.addAll(companyService.findNotBySelf());

		if (positionRequest.getCommodity() != null) {
			commodityValue.setValue(positionRequest.getCommodity());
		}
		if (positionRequest.getCounterpartyBuyer() != null) {
			counterpartyBuyerValue.setValue(positionRequest.getCounterpartyBuyer());
		}
		if (positionRequest.getCounterpartySeller() != null) {
			counterpartySellerValue.setValue(positionRequest.getCounterpartySeller());
		}
		if (positionRequest.getCommodityGroup() != null) {
			commodityGroupValue.setValue(positionRequest.getCommodityGroup());
		}
		if (positionRequest.getProfitCenter() != null) {
			profitCenterValue.setValue(positionRequest.getProfitCenter());
		}
		if (positionRequest.getQpMonthStart() != null) {
			qpMonthStart.setValue(positionRequest.getQpMonthStart());
		}
		if (positionRequest.getQpMonthEnd() != null) {
			qpMonthEnd.setValue(positionRequest.getQpMonthEnd());
		}
	}
}
