package com.bpt.ui.view.excel.tradeRecord;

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
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.TradeRecord;
import com.bpt.entity.User;
import com.bpt.service.BLPoolService;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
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
public class AddTradeRecordUSWindow extends Window {

	@Autowired
	private TradeRecordService tradeRecordService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private PortService portService;
	
	private TradeRecord tradeRecord;

	private ComboBox commodityBox;
	
	private ComboBox commodity2Box;
	
	private ComboBox tradeMethodBox;
	
	private ComboBox settlementBox;
	
	private TextField price;
	
	private TextField qty;
	
	private DateField tradeDate;
	
	private ComboBox portBox;
	
	private TextField fe;
	
	private TextField comment;
	
	private DateField laycanStartDateValue;
	
	private DateField laycanEndDateValue;
	
	private TradeRecordUSView tradeRecordCNView;
	
	@PostConstruct
	private void initUI() {

		setWidth("500px");
		center();
		setModal(true);
		setCaption("Chinese Trade Record");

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
		GridLayout editGrid = new GridLayout(2, 11);
		editGrid.addStyleName("erp-form");
		editGrid.setSpacing(true);
		editGrid.setWidth("100%");

		Label commodityLabel = new Label(StringConstants.COMMODITY);
		commodityLabel.addStyleName("erp-form-label");
		editGrid.addComponent(commodityLabel, 0, 0);
		
		commodityBox = new ComboBox();
		commodityBox.setRequired(true);
		commodityBox.setRequiredError("Comodity can not be null.");
		commodityBox.addStyleName("erp-form-control");
		editGrid.addComponent(commodityBox, 1, 0);
		List<Commodity> commodityList = commodityService.findAll();
		BeanItemContainer<Commodity> commodityContainer = new BeanItemContainer<Commodity>(Commodity.class);
		commodityContainer.addAll(commodityList);
		commodityBox.setContainerDataSource(commodityContainer);
		commodityBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityBox.setItemCaptionPropertyId("cnName");
				
		Label commodity2Label = new Label(StringConstants.SecondCOMMODITY);
		commodity2Label.addStyleName("erp-form-label");
		editGrid.addComponent(commodity2Label, 0, 1);
		
		commodity2Box = new ComboBox();
		commodity2Box.addStyleName("erp-form-control");
		editGrid.addComponent(commodity2Box, 1, 1);
		BeanItemContainer<Commodity> commodity2Container = new BeanItemContainer<Commodity>(Commodity.class);
		commodity2Container.addAll(commodityList);
		commodity2Box.setContainerDataSource(commodity2Container);
		commodity2Box.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodity2Box.setItemCaptionPropertyId("cnName");

		Label tradeMethodLabel = new Label(StringConstants.trade_type);
		tradeMethodLabel.addStyleName("erp-form-label");
		editGrid.addComponent(tradeMethodLabel, 0, 2);
		
		tradeMethodBox = new ComboBox();
		tradeMethodBox.setRequired(true);
		tradeMethodBox.setRequiredError("Trade Type can not be null.");
		tradeMethodBox.addStyleName("erp-form-control");
		editGrid.addComponent(tradeMethodBox, 1, 2);
		List<Item> tradeMethodList = itemService.findByGroup(ItemConstants.ITEM_GROUP_TRADEMETHOD);
		BeanItemContainer<Item> tradeMethodContainer = new BeanItemContainer<Item>(Item.class);
		tradeMethodContainer.addAll(tradeMethodList);
		tradeMethodBox.setContainerDataSource(tradeMethodContainer);
		tradeMethodBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		tradeMethodBox.setItemCaptionPropertyId("name");
		

		Label priceLabel = new Label(StringConstants.PRICE);
		priceLabel.addStyleName("erp-form-label");
		editGrid.addComponent(priceLabel, 0, 3);
		
		price = new TextField();
		price.addStyleName("erp-form-control");
		price.setRequired(true);
		price.setRequiredError("Price can not be null.");
		editGrid.addComponent(price, 1, 3);
		
		Label qtyLabel = new Label(StringConstants.Qty);
		qtyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(qtyLabel, 0, 4);
		
		qty = new TextField();
		qty.addStyleName("erp-form-control");
		qty.setRequired(true);
		qty.setRequiredError("Qty can not be null.");
		editGrid.addComponent(qty, 1, 4);

		Label tradeDateLabel = new Label(StringConstants.trade_date);
		tradeDateLabel.addStyleName("erp-form-label");
		editGrid.addComponent(tradeDateLabel, 0, 5);
		tradeDate = new DateField();
		tradeDate.addStyleName("erp-form-control");
		editGrid.addComponent(tradeDate, 1, 5);
		
		Label feLabel = new Label(StringConstants.FE);
		feLabel.addStyleName("erp-form-label");
		editGrid.addComponent(feLabel, 0, 6);
		
		fe = new TextField();
		fe.addStyleName("erp-form-control");
		fe.setRequired(true);
		fe.setRequiredError("Fe can not be null.");
		editGrid.addComponent(fe, 1, 6);
		
		// Load port Laycan Start
		Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
		laycanStartDateLabel.addStyleName("erp-form-label");
		editGrid.addComponent(laycanStartDateLabel, 0, 7);
		laycanStartDateValue = new DateField();
		laycanStartDateValue.setDateFormat("yyyy-MM-dd");
		editGrid.addComponent(laycanStartDateValue, 1, 7);
		
		laycanStartDateValue.addValueChangeListener(e->{
			if (laycanStartDateValue.getValue() != null) {
				Calendar c = Calendar.getInstance();
				c.setTime(laycanStartDateValue.getValue());
				c.set(Calendar.DAY_OF_YEAR, c.get(Calendar.DAY_OF_YEAR) + 9);
				laycanEndDateValue.setValue(c.getTime());
			}
		});
		
		Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
		laycanEndDateLabel.addStyleName("erp-form-label");
		editGrid.addComponent(laycanEndDateLabel, 0, 8);
		laycanEndDateValue = new DateField();
		laycanEndDateValue.setDateFormat("yyyy-MM-dd");
		editGrid.addComponent(laycanEndDateValue, 1, 8);
		
		Label settlementLabel = new Label(StringConstants.Settlement);
		settlementLabel.addStyleName("erp-form-label");
		editGrid.addComponent(settlementLabel, 0, 9);
		
		settlementBox = new ComboBox();
		settlementBox.setRequired(true);
		settlementBox.setRequiredError("Settlement can not be null.");
		settlementBox.addStyleName("erp-form-control");
		editGrid.addComponent(settlementBox, 1, 9);
		List<Item> settlementList = itemService.findByGroup(ItemConstants.GROUP_CHEMICAL_SETTLEMENT);
		BeanItemContainer<Item> settlementContainer = new BeanItemContainer<Item>(Item.class);
		settlementContainer.addAll(settlementList);
		settlementBox.setContainerDataSource(settlementContainer);
		settlementBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		settlementBox.setItemCaptionPropertyId("name");
		
		Label commentLabel = new Label(StringConstants.Comment);
		commentLabel.addStyleName("erp-form-label");
		editGrid.addComponent(commentLabel, 0, 10);
		
		comment = new TextField();
		comment.addStyleName("erp-form-control");
		editGrid.addComponent(comment, 1, 10);
		
		return editGrid;
	}


	private Button buildBtn() {
		Button submitBtn = new Button(StringConstants.SAVE);
		submitBtn.addStyleName("erp-btn erp-primary");
		submitBtn.addClickListener((e) -> {
			
			try {
				commodityBox.validate();
				tradeMethodBox.validate();
				price.validate();
				qty.validate();
				fe.validate();
				settlementBox.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				return;
			}
			
			Commodity commodity = (Commodity) commodityBox.getValue();
			Commodity commodity2 = (Commodity) commodity2Box.getValue();
			String commodityName = "";
			
			if(commodity!=null){
				tradeRecord.setCommodityId(((Commodity) commodityBox.getValue()).getId());
				commodityName = commodity.getCnName();
			}
			
			if(commodity2!=null){
				tradeRecord.setSecondCommodity(((Commodity) commodity2Box.getValue()).getId());
				commodityName = commodityName + "/" +commodity2.getCnName();
			}
			tradeRecord.setTradeDate(tradeDate.getValue());
			tradeRecord.setPriceShort(price.getValue());
			tradeRecord.setQty(qty.getValue());
			tradeRecord.setTradeType(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem());
			tradeRecord.setSettlement((Item) settlementBox.getValue());
			tradeRecord.setTradeMethod((Item) tradeMethodBox.getValue());
			tradeRecord.setFe(fe.getValue());
			tradeRecord.setLaycanStart(laycanStartDateValue.getValue());
			tradeRecord.setLaycanEnd(laycanEndDateValue.getValue());
			tradeRecord.setComment(comment.getValue());
			tradeRecord.setCommodityName(commodityName);
			tradeRecordService.save(tradeRecord);
			NotificationUtil.success("Insert success!");
			tradeRecordCNView.refreshData();
			close();
		});
		return submitBtn;
	}
	
	
	// 获取当前用户
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void initData(TradeRecord tradeRecord,TradeRecordUSView tradeRecordCNView) {
		this.tradeRecord = tradeRecord;
		this.tradeRecordCNView = tradeRecordCNView;
		if(tradeRecord.getCommodityId()!=null)
			commodityBox.setValue(commodityService.findById(tradeRecord.getCommodityId()));
		if(tradeRecord.getSecondCommodity()!=null)
			commodity2Box.setValue(commodityService.findById(tradeRecord.getSecondCommodity()));
		if(tradeRecord.getTradeDate()!=null)
			tradeDate.setValue(tradeRecord.getTradeDate());
		if(tradeRecord.getLaycanStart()!=null)
			laycanStartDateValue.setValue(tradeRecord.getLaycanStart());
		if(tradeRecord.getLaycanEnd()!=null)
			laycanEndDateValue.setValue(tradeRecord.getLaycanEnd());
		if(tradeRecord.getPriceShort()!=null)
			price.setValue(tradeRecord.getPriceShort());
		if(tradeRecord.getSettlement()!=null)
			settlementBox.setValue(tradeRecord.getSettlement());
		if(tradeRecord.getTradeMethod()!=null)
			tradeMethodBox.setValue(tradeRecord.getTradeMethod());
		if(tradeRecord.getQty()!=null)
			qty.setValue(tradeRecord.getQty().toString());
		if(tradeRecord.getFe()!=null)
			fe.setValue(tradeRecord.getFe().toString());
		if(tradeRecord.getComment()!=null)
			comment.setValue(tradeRecord.getComment());
	}

}
