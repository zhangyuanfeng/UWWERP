package com.bpt.ui.view.physical.intention.detail;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.BLPool;
import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.TradeRecord;
import com.bpt.entity.User;
import com.bpt.service.BLPoolService;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.TradeRecordService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class GenerateTradeRecordUSWindow extends Window {

	@Autowired
	private TradeRecordService tradeRecordService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private CommodityTypicalValueService commodityTyicalService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private PortService portService;
	@Autowired
	private ContractresourceService contractresourceService;
	
	private TradeRecord tradeRecord;

	private ComboBox tradeMethodBox;
	
	private ComboBox settlementBox;
	
	
	private Contract contract;
	
	private Contractresource resourceOne;
	
	private Contractresource resourceTwo;
	
	@PostConstruct
	private void initUI() {

		setWidth("500px");
		center();
		setModal(true);
		setCaption("USD Trade Record");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		mainLayout.addComponent(buidGrid());

		HorizontalLayout actionLayout = new HorizontalLayout();
		
		Button Save = buildBtn();
		mainLayout.addComponent(actionLayout);
		actionLayout.addComponent(Save);
		actionLayout.setComponentAlignment(Save, Alignment.BOTTOM_CENTER);

	}

	private GridLayout buidGrid() {
		GridLayout editGrid = new GridLayout(2, 2);
		editGrid.addStyleName("erp-form");
		editGrid.setSpacing(true);
		editGrid.setWidth("100%");

		Label tradeMethodLabel = new Label(StringConstants.trade_type);
		tradeMethodLabel.addStyleName("erp-form-label");
		editGrid.addComponent(tradeMethodLabel, 0, 0);
		
		tradeMethodBox = new ComboBox();
		tradeMethodBox.setRequired(true);
		tradeMethodBox.setRequiredError("Trade Type can not be null.");
		tradeMethodBox.addStyleName("erp-form-control");
		editGrid.addComponent(tradeMethodBox, 1, 0);
		List<Item> tradeMethodList = itemService.findByGroup(ItemConstants.ITEM_GROUP_TRADEMETHOD);
		BeanItemContainer<Item> tradeMethodContainer = new BeanItemContainer<Item>(Item.class);
		tradeMethodContainer.addAll(tradeMethodList);
		tradeMethodBox.setContainerDataSource(tradeMethodContainer);
		tradeMethodBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		tradeMethodBox.setItemCaptionPropertyId("name");
		
		Label settlementLabel = new Label(StringConstants.Settlement);
		settlementLabel.addStyleName("erp-form-label");
		editGrid.addComponent(settlementLabel, 0, 1);
		
		settlementBox = new ComboBox();
		settlementBox.setRequired(true);
		settlementBox.setRequiredError("Settlement can not be null.");
		settlementBox.addStyleName("erp-form-control");
		editGrid.addComponent(settlementBox, 1, 1);
		List<Item> settlementList = itemService.findByGroup(ItemConstants.GROUP_CHEMICAL_SETTLEMENT);
		BeanItemContainer<Item> settlementContainer = new BeanItemContainer<Item>(Item.class);
		settlementContainer.addAll(settlementList);
		settlementBox.setContainerDataSource(settlementContainer);
		settlementBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		settlementBox.setItemCaptionPropertyId("name");
		
		return editGrid;
	}


	private Button buildBtn() {
		Button submitBtn = new Button(StringConstants.SAVE);
		submitBtn.addStyleName("erp-btn erp-primary");
		submitBtn.addClickListener((e) -> {
			
			try {
				tradeMethodBox.validate();
				settlementBox.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				return;
			}
			
			String commodityName = "";
			String fe = "";
			String priceShort = "";
			String qty = "";
			
			PriceIndex priceIndexFe = new PriceIndex();
			priceIndexFe.setId(ItemConstants.PRICE_INDEX_FE);
			
			if(resourceOne!=null){
				Commodity comodity = commodityService.findById(resourceOne.getCommodityId());
				tradeRecord.setCommodityId(resourceOne.getCommodityId());
				commodityName = comodity.getCnName();
				CommodityTypicalValue typicalFe = commodityTyicalService.findByCommodityAndPriceComponent(comodity, priceIndexFe);
				if(typicalFe!=null){
					fe = typicalFe.getStandardValue();
				}
				tradeRecord.setLaycanStart(resourceOne.getLaycanStartDate());
				tradeRecord.setLaycanEnd(resourceOne.getLaycanEndDate());
				priceShort = resourceOne.getPriceDetail(); 
				qty = resourceOne.getQuantity().toString();
			}
			
			if(resourceTwo!=null){
				Commodity comodity = commodityService.findById(resourceTwo.getCommodityId());
				tradeRecord.setSecondCommodity(resourceTwo.getCommodityId());
				commodityName = commodityName + "/" + comodity.getCnName();
				CommodityTypicalValue typicalFe = commodityTyicalService.findByCommodityAndPriceComponent(comodity, priceIndexFe);
				if(typicalFe!=null){
					fe = fe + "/" +  typicalFe.getStandardValue();
				}
				priceShort = priceShort + "/" + resourceTwo.getPriceDetail(); 
				qty = qty + "/" + resourceTwo.getQuantity().toString();
			}
			
			tradeRecord.setTradeDate(contract.getOfferDate());
			
			if(resourceOne!=null){
				priceShort = resourceOne.getPriceDetail(); 
				qty = resourceOne.getQuantity().toString();
			}
			if(resourceTwo!=null){
				priceShort = priceShort + "/" + resourceTwo.getPriceDetail(); 
				qty = qty + "/" + resourceTwo.getQuantity().toString();
			}
			
			tradeRecord.setPriceShort(priceShort);
			tradeRecord.setQty(qty);
			tradeRecord.setFe(fe);
			tradeRecord.setTradeType(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem());
			tradeRecord.setSettlement((Item) settlementBox.getValue());
			tradeRecord.setTradeMethod((Item) tradeMethodBox.getValue());
			tradeRecord.setComment("ImportBy:"+contract.getContractId());
			tradeRecord.setCommodityName(commodityName);
			tradeRecordService.save(tradeRecord);
			NotificationUtil.success("Insert success!");
			close();
		});
		return submitBtn;
	}
	
	public void initData(Contract contract) {
		this.contract = contract ;
		
		List<Contractresource> resourceList =  contractresourceService.findByContract(contract);
		
		if(resourceList.size() == 1){
			resourceOne = resourceList.get(0);
		}else if(resourceList.size() > 1){
			resourceOne = resourceList.get(0);
			resourceTwo = resourceList.get(1);
		}
		
		List<TradeRecord> tradeRecords = tradeRecordService.findByComment("ImportBy:"+contract.getContractId());
		
		if(tradeRecords.size()>0){
			tradeRecord = tradeRecords.get(0);
			if(tradeRecord.getSettlement()!=null)
				settlementBox.setValue(tradeRecord.getSettlement());
			if(tradeRecord.getTradeMethod()!=null)
				tradeMethodBox.setValue(tradeRecord.getTradeMethod());
		}else{
			tradeRecord = new TradeRecord();
		}
	}

}
