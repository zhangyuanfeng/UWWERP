package com.bpt.ui.view.excel.tradeinfo;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Item;
import com.bpt.entity.RMBTradeInfo;
import com.bpt.entity.TradeRecord;
import com.bpt.entity.User;
import com.bpt.service.RMBTradeInfoService;
import com.bpt.ui.view.excel.tradeRecord.TradeRecordUSView;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TradeInfoEditWindows extends Window {

	@Autowired
	private RMBTradeInfoService tradeInfoService;
	
	private RMBTradeInfo tradeInfo;
	
	private Label resouceRef;
	
	private DateField tradeDate;
	
	private TextField buyer;
	
	private TextField port;
	
	private TextField price;
	
	private TextField qty;
	
	private TextField comment;
	
	@PostConstruct
	private void initUI() {

		setWidth("500px");
		center();
		setModal(true);
		setCaption("人民币交易记录");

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

		Label resouceRefLabel = new Label(StringConstants.RESOURCE_REF);
		resouceRefLabel.addStyleName("erp-form-label");
		editGrid.addComponent(resouceRefLabel, 0, 0);
		
		resouceRef = new Label();
		resouceRef.addStyleName("erp-control-Label");
		editGrid.addComponent(resouceRef, 1, 0);
		
		Label tradeDateLabel = new Label(StringConstants.trade_date);
		tradeDateLabel.addStyleName("erp-form-label");
		editGrid.addComponent(tradeDateLabel, 0, 1);
		
		tradeDate = new DateField();
		tradeDate.addStyleName("erp-form-control");
		editGrid.addComponent(tradeDate, 1, 1);
		
		Label buyerLabel = new Label(StringConstants.BUYER);
		buyerLabel.addStyleName("erp-form-label");
		editGrid.addComponent(buyerLabel, 0, 2);
		
		buyer = new TextField();
		buyer.addStyleName("erp-form-control");
		buyer.setRequired(true);
		buyer.setRequiredError("Buyer can not be null.");
		editGrid.addComponent(buyer, 1, 2);
		
		Label portLabel = new Label(StringConstants.Port);
		portLabel.addStyleName("erp-form-label");
		editGrid.addComponent(portLabel, 0, 3);
		
		port = new TextField();
		port.addStyleName("erp-form-control");
		port.setRequired(true);
		port.setRequiredError("Port can not be null.");
		editGrid.addComponent(port, 1, 3);
		

		Label priceLabel = new Label(StringConstants.PRICE);
		priceLabel.addStyleName("erp-form-label");
		editGrid.addComponent(priceLabel, 0, 4);
		
		price = new TextField();
		price.addStyleName("erp-form-control");
		price.setRequired(true);
		price.setRequiredError("Price can not be null.");
		price.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"The Price is a BigDecimal and has 1-2 decimal places."));
		editGrid.addComponent(price, 1, 4);
		
		Label qtyLabel = new Label(StringConstants.Qty);
		qtyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(qtyLabel, 0, 5);
		
		qty = new TextField();
		qty.addStyleName("erp-form-control");
		qty.setRequired(true);
		qty.setRequiredError("Qty can not be null.");
		qty.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
		editGrid.addComponent(qty, 1, 5);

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
				buyer.validate();
				port.validate();
				price.validate();
				qty.validate();
				tradeDate.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				return;
			}
			
			tradeInfo.setBuyer(buyer.getValue());
			
			tradeInfo.setTradeDate(tradeDate.getValue());
			
			tradeInfo.setPort(port.getValue());
			
			tradeInfo.setPrice(new BigDecimal(price.getValue()));
			
			tradeInfo.setComment(comment.getValue());
			
			tradeInfo.setQty(new BigDecimal(qty.getValue()));
			
			tradeInfo.setUpdateBy(getCurrentUser());
			
			tradeInfo.setUpdateDate(new Date());
			
			tradeInfoService.save(tradeInfo);
			
			NotificationUtil.success("Edit Success!");
			
			close();
		});
		return submitBtn;
	}
	
	public void initData(RMBTradeInfo tradeInfo) {
		this.tradeInfo = tradeInfo;
		
		resouceRef.setValue(tradeInfo.getResource().getResourceRef());
		
		tradeDate.setValue(tradeInfo.getTradeDate());
		
		buyer.setValue(tradeInfo.getBuyer());
		
		port.setValue(tradeInfo.getPort());
		
		if(tradeInfo.getPrice()!=null)
			price.setValue(tradeInfo.getPrice().toString());
		
		if(tradeInfo.getQty()!=null)
			qty.setValue(tradeInfo.getQty().toString());
		
		comment.setValue(tradeInfo.getComment());
	}
	
	// 获取当前用户
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
