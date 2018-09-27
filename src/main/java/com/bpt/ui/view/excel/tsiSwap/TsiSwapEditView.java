package com.bpt.ui.view.excel.tsiSwap;

import java.math.BigDecimal;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.PriceIndex;
import com.bpt.entity.TSISwap;
import com.bpt.service.TSISwapService;
import com.bpt.service.TsiSwapSearchService;
import com.bpt.ui.component.BigDecimalField;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class TsiSwapEditView extends Window {

	private TSISwap tsiSwap;
	
	private TSISwapService tsiSwapService;
	private TsiSwapSearchService tsiSwapSearchService;
	
	private DateField dateValue;
	private DateField datadateValue;
	private BigDecimalField valueValue;
	
	private Button save;
	private ConfirmButton submit;
	private Button cancel;
	
	public TsiSwapEditView(@Autowired ApplicationContext context) {
		super();
		
		tsiSwapService = context.getBean(TSISwapService.class);
		tsiSwapSearchService = context.getBean(TsiSwapSearchService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		center();
		setCaption("Edit TSI Swap Value");
		
		Label dateLabel = new Label("Swap Date");
		dateValue = new DateField();
		dateValue.setDateFormat("yyyy-MM-dd");
		
		Label datadateLabel = new Label("Record Date");
		datadateValue = new DateField();
		datadateValue.setDateFormat("yyyy-MM-dd");
		
		Label valueLabel = new Label("Value");
		valueValue = new BigDecimalField();
		valueValue.setRequired(true);
		valueValue.setRequiredError("Value can not be null.");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setHeight("200px");
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 3);
		mainLayout.addComponent(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(dateLabel, 0, 0);
		gridLayout.addComponent(dateValue, 1, 0);
		gridLayout.addComponent(datadateLabel, 0, 1);
		gridLayout.addComponent(datadateValue, 1, 1);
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
		save.addClickListener(e -> {
			save.setEnabled(false);
			
			if (dateValue.getValue() == null) {
				NotificationUtil.error("Date can not be null.");
				save.setEnabled(true);
				return;
			}
			
			if (valueValue.getValue() == null) {
				NotificationUtil.error("Value can not be null.");
				save.setEnabled(true);
				return;
			}
			
			if (valueValue.getBigDecimalValue().compareTo(new BigDecimal(0)) == 0) {
				NotificationUtil.error("Value is not equal to 0.");
				save.setEnabled(true);
				return;
			}
			
			tsiSwap.setDate(dateValue.getValue());
			
			tsiSwap.setDatadate(datadateValue.getValue());
			
			tsiSwap.setValue(valueValue.getBigDecimalValue());
			
			tsiSwapService.save(tsiSwap);
			
			commitAfter();
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (dateValue.getValue() == null) {
				NotificationUtil.error("Date can not be null.");
				submit.setEnabled(true);
				return;
			}
			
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
			
			tsiSwap.setDatadate(datadateValue.getValue());
			tsiSwap.setValue(valueValue.getBigDecimalValue());
			
			tsiSwapService.save(tsiSwap);
			
			commitAfter();
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	public void initData(TSISwap tsiSwap) {
		if (tsiSwap == null)
			tsiSwap = new TSISwap();
		
		this.tsiSwap = tsiSwap;
		
		if (tsiSwap.getDate() != null)
			dateValue.setValue(tsiSwap.getDate());
		
		if (tsiSwap.getDatadate() != null)
			datadateValue.setValue(tsiSwap.getDatadate());
		else
			datadateValue.setValue(new Date());
		
		dateValue.setEnabled(tsiSwap.getId() == null);
		
		if (tsiSwap.getValue() != null)
			valueValue.setValue(NumberUtils.toString(tsiSwap.getValue(),false));
		
		save.setVisible(tsiSwap.getId() == null);
		submit.setVisible(tsiSwap.getId() != null);
	}
	
	private void commitAfter() {
		close();
		TsiSwapManageView view = (TsiSwapManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.updateTsiSwap(tsiSwapSearchService.findTsiSwapBySql(null));
	}
}
