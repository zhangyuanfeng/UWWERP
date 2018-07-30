package com.bpt.ui.view.excel.tradeRecord;

import java.math.BigDecimal;
import java.util.ArrayList;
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
public class AddTradeRecordCNWindow extends Window {

	@Autowired
	private TradeRecordService tradeRecordService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private PortService portService;
	
	private TradeRecord tradeRecord;

	private ComboBox commodityBox;
	
	private TextField price;
	
	private TextField qty;
	
	private TextField fe;
	
	private DateField tradeDate;
	
	private TextField comment;
	
	private ComboBox portBox;
	
	private TradeRecordCNView tradeRecordCNView;
	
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
		GridLayout editGrid = new GridLayout(2, 7);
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

		Label priceLabel = new Label(StringConstants.PRICE);
		priceLabel.addStyleName("erp-form-label");
		editGrid.addComponent(priceLabel, 0, 1);
		
		price = new TextField();
		price.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
		price.addStyleName("erp-form-control");
		price.setRequired(true);
		price.setRequiredError("Price can not be null.");
		editGrid.addComponent(price, 1, 1);
		
		Label qtyLabel = new Label(StringConstants.Qty);
		qtyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(qtyLabel, 0, 2);
		
		qty = new TextField();
		qty.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
		qty.addStyleName("erp-form-control");
		qty.setRequired(true);
		qty.setRequiredError("Qty can not be null.");
		editGrid.addComponent(qty, 1, 2);

		Label tradeDateLabel = new Label(StringConstants.trade_date);
		tradeDateLabel.addStyleName("erp-form-label");
		editGrid.addComponent(tradeDateLabel, 0, 3);
		tradeDate = new DateField();
		tradeDate.addStyleName("erp-form-control");
		editGrid.addComponent(tradeDate, 1, 3);
		
		Label portLabel = new Label(StringConstants.PORT);
		portLabel.addStyleName("erp-form-label");
		editGrid.addComponent(portLabel, 0, 4);
		
		portBox = new ComboBox();
		portBox.setRequired(true);
		portBox.addStyleName("erp-form-control");
		portBox.setRequiredError("Port can not be null.");
		editGrid.addComponent(portBox, 1, 4);
		List<Port> portList = portService.findChinesePort();
		BeanItemContainer<Port> portContainer = new BeanItemContainer<Port>(Port.class);
		portContainer.addAll(portList);
		portBox.setContainerDataSource(portContainer);
		portBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		portBox.setItemCaptionPropertyId("name");
		
		Label feLabel = new Label(StringConstants.FE);
		feLabel.addStyleName("erp-form-label");
		editGrid.addComponent(feLabel, 0, 5);
		
		fe = new TextField();
		fe.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
		fe.addStyleName("erp-form-control");
		fe.setRequired(true);
		fe.setRequiredError("Fe can not be null.");
		editGrid.addComponent(fe, 1, 5);
		
		Label commentLabel = new Label(StringConstants.Comment);
		commentLabel.addStyleName("erp-form-label");
		editGrid.addComponent(commentLabel, 0, 6);
		
		comment = new TextField();
		comment.addStyleName("erp-form-control");
		editGrid.addComponent(comment, 1, 6);
		
		return editGrid;
	}


	private Button buildBtn() {
		Button submitBtn = new Button(StringConstants.SAVE);
		submitBtn.addStyleName("erp-btn erp-primary");
		submitBtn.addClickListener((e) -> {
			try {
				commodityBox.validate();
				price.validate();
				qty.validate();
				fe.validate();
				portBox.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				return;
			}
			
			
			tradeRecord.setCommodityId(((Commodity) commodityBox.getValue()).getId());
			tradeRecord.setTradeDate(tradeDate.getValue());
			tradeRecord.setPrice(new BigDecimal(price.getValue()));
			tradeRecord.setQty(qty.getValue());
			tradeRecord.setTradeType(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem());
			tradeRecord.setPort((Port) portBox.getValue());
			tradeRecord.setFe(fe.getValue());
			tradeRecord.setComment(comment.getValue());
			tradeRecord.setCommodityName(((Commodity) commodityBox.getValue()).getCnName());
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

	public void initData(TradeRecord tradeRecord,TradeRecordCNView tradeRecordCNView) {
		this.tradeRecord = tradeRecord;
		this.tradeRecordCNView = tradeRecordCNView;
		if(tradeRecord.getCommodityId()!=null)
			commodityBox.setValue(commodityService.findById(tradeRecord.getCommodityId()));
		if(tradeRecord.getTradeDate()!=null)
			tradeDate.setValue(tradeRecord.getTradeDate());
		if(tradeRecord.getPrice()!=null)
			price.setValue(tradeRecord.getPrice().toString());
		if(tradeRecord.getPort()!=null)
			portBox.setValue(tradeRecord.getPort());
		if(tradeRecord.getQty()!=null)
			qty.setValue(tradeRecord.getQty().toString());
		if(tradeRecord.getFe()!=null)
			fe.setValue(tradeRecord.getFe().toString());
		if(tradeRecord.getComment()!=null)
			comment.setValue(tradeRecord.getComment());
	}

}
