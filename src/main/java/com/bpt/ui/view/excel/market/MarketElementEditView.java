package com.bpt.ui.view.excel.market;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.MarketElement;
import com.bpt.service.MarketElementService;
import com.bpt.ui.component.BigDecimalField;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class MarketElementEditView extends Window {

	private MarketElement marketElement;
	
	private MarketElementService marketElementService;
	
	private DateField dateValue;
	private TextArea elementValue;
	private BigDecimalField valueValue;
	
	private ConfirmButton submit;
	private Button cancel;
	
	public MarketElementEditView(@Autowired ApplicationContext context) {
		super();
		
		marketElementService = context.getBean(MarketElementService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		center();
		setCaption("Edit Market Element Value");
		
		Label dateLabel = new Label("Date");
		dateValue = new DateField();
		dateValue.setDateFormat("yyyy-MM-dd");
		
		Label elementLabel = new Label("Element");
		elementValue = new TextArea();
		elementValue.setHeight("55px");
		elementValue.setWidth("100%");
		
		Label valueLabel = new Label("Value");
		valueValue = new BigDecimalField();
		valueValue.setRequired(true);
		valueValue.setRequiredError("Value can not be null.");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setHeight("280px");
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 3);
		mainLayout.addComponent(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(dateLabel, 0, 0);
		gridLayout.addComponent(dateValue, 1, 0);
		gridLayout.addComponent(elementLabel, 0, 1);
		gridLayout.addComponent(elementValue, 1, 1);
		gridLayout.addComponent(valueLabel, 0, 2);
		gridLayout.addComponent(valueValue, 1, 2);
		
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
			
			if (valueValue.getValue() == null) {
				NotificationUtil.error("Value can not be null.");
				submit.setEnabled(true);
				return;
			}
			
			if (valueValue.getBigDecimalValue().compareTo(new BigDecimal(0)) == 0) {
				NotificationUtil.error("Value is not equal to 0.");
				submit.setEnabled(true);
				return;
			}
			
			marketElement.setValue(valueValue.getBigDecimalValue());
			
			marketElementService.save(marketElement);
			
			commitAfter();
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	public void initData(MarketElement marketElement) {
		this.marketElement = marketElement;
		
		dateValue.setValue(marketElement.getDate());
		dateValue.setEnabled(false);
		
		elementValue.setValue(marketElement.getElement().getComponentName());
		elementValue.setEnabled(false);
		
		valueValue.setValue(NumberUtils.toString(marketElement.getValue(),marketElement.getElement().getPrecision(),false));
	}
	
	private void commitAfter() {
		close();
		MarketElementManageView view = (MarketElementManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.updatePriceIndex(marketElementService.findAll());
	}
}
