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
public class MarketElementEditView extends Window {

	private MarketElement marketElement;
	
	private MarketElementService marketElementService;
	private PriceIndexService priceComponentService;
	
	private DateField dateValue;
	private ComboBox priceIndexValue;
	private BeanItemContainer<PriceIndex> priceIndexContainer;
	private TextArea elementValue;
	private BigDecimalField valueValue;
	
	private Button save;
	private ConfirmButton submit;
	private Button cancel;
	
	public MarketElementEditView(@Autowired ApplicationContext context) {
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
		
		Label elementLabel = new Label("Element");
		
		VerticalLayout layout = new VerticalLayout();
		
		Item it = new Item();
        it.setId(ItemConstants.ITEM_Market_Index);
		List<PriceIndex> priceIndexList = priceComponentService.findByComponentType(it);
		priceIndexContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		priceIndexContainer.addAll(priceIndexList);
		priceIndexValue = new ComboBox();
		priceIndexValue.setRequired(true);
		priceIndexValue.addStyleName("erp-form-control");
		priceIndexValue.setImmediate(true);
		priceIndexValue.setContainerDataSource(priceIndexContainer);
		priceIndexValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceIndexValue.setItemCaptionPropertyId("componentCode");
		
		elementValue = new TextArea();
		elementValue.setHeight("55px");
		elementValue.setWidth("100%");
		
		layout.addComponents(priceIndexValue, elementValue);
		
		Label valueLabel = new Label("Value");
		valueValue = new BigDecimalField(5);
		valueValue.setRequired(true);
		valueValue.setRequiredError("Value can not be null.");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setHeight("290px");
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 3);
		mainLayout.addComponent(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(dateLabel, 0, 0);
		gridLayout.addComponent(dateValue, 1, 0);
		gridLayout.addComponent(elementLabel, 0, 1);
		gridLayout.addComponent(layout, 1, 1);
		gridLayout.addComponent(valueLabel, 0, 2);
		gridLayout.addComponent(valueValue, 1, 2);
		
		HorizontalLayout operationLayout = new HorizontalLayout();
		mainLayout.addComponent(operationLayout);
		operationLayout.addStyleName("erp-pb-20");
		mainLayout.setComponentAlignment(operationLayout, Alignment.MIDDLE_CENTER);
		
		save = new Button(StringConstants.SUBMIT);
		operationLayout.addComponent(save);
		save.addStyleName("erp-btn erp-secondary erp-mr-5");
		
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
		priceIndexValue.addValueChangeListener(e->{
			if (priceIndexValue.getValue() != null) {
				PriceIndex priceIndex = (PriceIndex) priceIndexValue.getValue();
				
				elementValue.setValue(priceIndex.getComponentName());
			}
		});
		
		save.addClickListener(e -> {
			save.setEnabled(false);
			
			if (dateValue.getValue() == null) {
				NotificationUtil.error("Date can not be null.");
				save.setEnabled(true);
				return;
			}
			
			if (elementValue.getValue() == null) {
				NotificationUtil.error("Element can not be null.");
				save.setEnabled(true);
				return;
			}
			
			if (valueValue.getValue() == null) {
				NotificationUtil.error("Value can not be null.");
				save.setEnabled(true);
				return;
			}
			
//			if (valueValue.getBigDecimalValue().compareTo(new BigDecimal(0)) == 0) {
//				NotificationUtil.error("Value is not equal to 0.");
//				save.setEnabled(true);
//				return;
//			}
			
			marketElement.setDate(dateValue.getValue());
			marketElement.setElement((PriceIndex) priceIndexValue.getValue());
			
			marketElement.setValue(valueValue.getBigDecimalValue());
			
			marketElementService.save(marketElement);
			
			commitAfter();
		
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (dateValue.getValue() == null) {
				NotificationUtil.error("Date can not be null.");
				submit.setEnabled(true);
				return;
			}
			
			if (elementValue.getValue() == null) {
				NotificationUtil.error("Element can not be null.");
				submit.setEnabled(true);
				return;
			}
			
			if (valueValue.getValue() == null) {
				NotificationUtil.error("Value can not be null.");
				submit.setEnabled(true);
				return;
			}
			
//			if (valueValue.getBigDecimalValue().compareTo(new BigDecimal(0)) == 0) {
//				NotificationUtil.error("Value is not equal to 0.");
//				submit.setEnabled(true);
//				return;
//			}
			
			marketElement.setValue(valueValue.getBigDecimalValue());
			
			marketElementService.save(marketElement);
			
			commitAfter();
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	public void initData(MarketElement marketElement) {
		if (marketElement == null)
			marketElement = new MarketElement();
		
		this.marketElement = marketElement;
		
		if (marketElement.getDate() != null)
			dateValue.setValue(marketElement.getDate());
		
		dateValue.setEnabled(marketElement.getId() == null);
		
		if (marketElement.getElement() != null)
			priceIndexValue.setValue(marketElement.getElement());
		
		priceIndexValue.setEnabled(marketElement.getId() == null);
		
		if (marketElement.getElement() != null)
			elementValue.setValue(marketElement.getElement().getComponentName());
		
		elementValue.setEnabled(false);
		
		if (marketElement.getValue() != null)
			valueValue.setValue(NumberUtils.toString(marketElement.getValue(),marketElement.getElement().getPrecision(),false));
	
		save.setVisible(marketElement.getId() == null);
		submit.setVisible(marketElement.getId() != null);
	}
	
	private void commitAfter() {
		close();
		MarketElementManageView view = (MarketElementManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.updatePriceIndex(marketElementService.findAll());
	}
}
