package com.bpt.ui.view.excel.market;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceIndex;
import com.bpt.service.MarketElementService;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.component.BigDecimalField;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
public class MSMarketElementEditView extends Window {


	private MarketElementService marketElementService;
	private PriceIndexService priceComponentService;
	
	private DateField dateValue;
	
	private BigDecimalField MS62Value;
	private BigDecimalField MS62LAValue;
	private BigDecimalField MS65Value;
	
	private ConfirmButton submit;
	private Button cancel;
	
	public MSMarketElementEditView(@Autowired ApplicationContext context) {
		super();
		
		marketElementService = context.getBean(MarketElementService.class);
		priceComponentService = context.getBean(PriceIndexService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		center();
		setCaption("Edit Market Element Value");
		
		Label dateLabel = new Label("Date");
		dateValue = new DateField();
		dateValue.setDateFormat("yyyy-MM-dd");
		
		Label MS62elementLabel = new Label("MS_62 Value");
		
		MS62Value = new BigDecimalField(5);
		MS62Value.setRequired(true);
		MS62Value.setRequiredError("MS_62 Value can not be null.");
		
		Label MS62LAelementLabel = new Label("MS_62_LA Value");
		
		MS62LAValue = new BigDecimalField(5);
		MS62LAValue.setRequired(true);
		MS62LAValue.setRequiredError("MS_62_LA Value can not be null.");
		
		Label MS65elementLabel = new Label("MS_65 Value");
		
		MS65Value = new BigDecimalField(5);
		
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setHeight("500px");
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 6);
		mainLayout.addComponent(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(dateLabel, 0, 0);
		gridLayout.addComponent(dateValue, 1, 0);
		gridLayout.addComponent(MS62elementLabel, 0, 1);
		gridLayout.addComponent(MS62Value, 1, 1);
		gridLayout.addComponent(MS62LAelementLabel, 0, 2);
		gridLayout.addComponent(MS62LAValue, 1, 2);
		gridLayout.addComponent(MS65elementLabel, 0, 3);
		gridLayout.addComponent(MS65Value, 1, 3);
		
		
		HorizontalLayout operationLayout = new HorizontalLayout();
		mainLayout.addComponent(operationLayout);
		operationLayout.addStyleName("erp-pb-20");
		mainLayout.setComponentAlignment(operationLayout, Alignment.MIDDLE_CENTER);
		
		submit = new ConfirmButton(StringConstants.SUBMIT, StringConstants.CONFIRM_INFO);
		operationLayout.addComponent(submit);
		submit.addStyleName("erp-btn erp-secondary erp-mr-5");
		
		cancel = new Button(StringConstants.CANCEL);
		operationLayout.addComponent(cancel);
		cancel.addStyleName("erp-btn erp-primary");
		
		setContent(mainLayout);
		setModal(true);
	}

	private void initEvent() {
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (dateValue.getValue() == null) {
				NotificationUtil.error("Date can not be null.");
				submit.setEnabled(true);
				return;
			}
			
			MS62Value.validate();
			MS62LAValue.validate();
			MS65Value.validate();

			MarketElement ms62 = new MarketElement();
			MarketElement ms62LA = new MarketElement();
			MarketElement ms65 = new MarketElement();
			
			ms62.setDate(dateValue.getValue());
			ms62.setElement(priceComponentService.findByComponentCode("MS_62"));
			ms62.setValue(MS62Value.getBigDecimalValue());
			marketElementService.save(ms62);
			
			ms62LA.setDate(dateValue.getValue());
			ms62LA.setElement(priceComponentService.findByComponentCode("MS_62_LA"));
			ms62LA.setValue(MS62LAValue.getBigDecimalValue());
			marketElementService.save(ms62LA);
			
			if(MS65Value.getBigDecimalValue()!=null) {
				ms65.setDate(dateValue.getValue());
				ms65.setElement(priceComponentService.findByComponentCode("MS_65"));
				ms65.setValue(MS65Value.getBigDecimalValue());
				marketElementService.save(ms65);
			}
			
			
			commitAfter();
			
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	
	private void commitAfter() {
		close();
		MarketElementManageView view = (MarketElementManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.updatePriceIndex(marketElementService.findAll());
	}
}
