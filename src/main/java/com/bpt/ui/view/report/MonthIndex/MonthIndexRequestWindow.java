package com.bpt.ui.view.report.MonthIndex;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.service.ReportService;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class MonthIndexRequestWindow extends Window {


	private ComboBox indexDescValue;
	
	private BeanItemContainer<String> indexDescContainer;
	private Button sumbit;
	private DateField startValue;
	private DateField endValue;
	private MonthIndexView panel;

	@Autowired
	private ReportService reportService;
	
	private MonthIndexReportRespond indexReportRespond;

	public MonthIndexRequestWindow(MonthIndexView panel) {
		this.panel = panel;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initData() {
		// 获取已有的查询条件
		indexReportRespond = panel.getIndexReportRespond();
		
		//indexDescValue.setValue(indexReportRespond.getIndexDesc());
		startValue.setValue(indexReportRespond.getStartDate());
		endValue.setValue(indexReportRespond.getEndDate());
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {	
			//indexReportRespond.setIndexDesc((String)indexDescValue.getValue());
			indexReportRespond.setStartDate(startValue.getValue());
			indexReportRespond.setEndDate(endValue.getValue());
			panel.setIndexReportRespond(indexReportRespond);
			panel.createUI();
			close();
		});
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("800px");
		setCaption(StringConstants.Set_Condition);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		GridLayout gridLayout = buildInput();
		mainLayout.addComponent(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		HorizontalLayout actionLayout = new HorizontalLayout();

		sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);
		actionLayout.addComponent(sumbit);
		actionLayout.setComponentAlignment(sumbit, Alignment.MIDDLE_CENTER);
	}

	private GridLayout buildInput() {
		GridLayout grid = new GridLayout(4, 2);
		grid.setWidth("100%");
		grid.addStyleName("erp-form");
		grid.setSpacing(true);
		
		// 指数描述
//		Label contractRefLabel = new Label("Index Desc:");
//		contractRefLabel.addStyleName("erp-form-label");
//		grid.addComponent(contractRefLabel, 0, 0);
//		indexDescValue = new ComboBox();
//		List<String> indexDescList=this.reportService.findIndexDesc();
//		indexDescContainer=new BeanItemContainer<String>(String.class);
//		indexDescContainer.addAll(indexDescList);
//		indexDescValue.setContainerDataSource(indexDescContainer);
//		grid.addComponent(indexDescValue, 1, 0);
		
		HorizontalLayout blLayout = new HorizontalLayout();
		blLayout.setSpacing(true);
		Label blLabel = new Label(StringConstants.DATE+ ":from");
		blLabel.addStyleName("erp-form-label");
		grid.addComponent(blLabel, 0, 1);
		startValue = new DateField();
		startValue.addStyleName("erp-form-control");
		startValue.setResolution(Resolution.MONTH);
		blLayout.addComponent(startValue);
		Label toblLabel = new Label(" to ");
		toblLabel.addStyleName("erp-form-label");
		blLayout.addComponent(toblLabel);
		endValue = new DateField();
		endValue.addStyleName("erp-form-control");
		endValue.setResolution(Resolution.MONTH);
		blLayout.addComponent(endValue);
		grid.addComponent(blLayout, 1, 1, 3, 1);

		return grid;
	}
}
