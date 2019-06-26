package com.bpt.ui.view.report.Index;

import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.PriceIndex;
import com.bpt.entity.User;
import com.bpt.service.PriceIndexService;
import com.bpt.service.PriceIndexUserService;
import com.bpt.service.ReportService;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.ListSelect;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TwinColSelect;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class IndexRequestWindow extends Window {


	private ComboBox indexDescValue;
	
	private BeanItemContainer<String> indexDescContainer;
	private Button sumbit;
	private DateField startValue;
	private DateField endValue;
	private IndexView panel;
	
	private Button add;
	
	private Button remove;
	
	private ListSelect<PriceIndex> select;
	
	private ListSelect<PriceIndex> selected;

	private List<PriceIndex> selectedItems;
	
	@Autowired
	private ReportService reportService;
	
	@Autowired
	private PriceIndexService priceIndexService;
	
	@Autowired
	private PriceIndexUserService priceIndexUserService;
	
	private IndexReportRespond indexReportRespond;

	public IndexRequestWindow(IndexView panel) {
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
		
		indexDescValue.setValue(indexReportRespond.getIndexDesc());
		startValue.setValue(indexReportRespond.getStartDate());
		endValue.setValue(indexReportRespond.getEndDate());
		selectedItems = indexReportRespond.getIndexList();
		selected.setItems(selectedItems);
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {	
			indexReportRespond.setIndexDesc((String)indexDescValue.getValue());
			indexReportRespond.setStartDate(startValue.getValue());
			indexReportRespond.setEndDate(endValue.getValue());
			indexReportRespond.setIndexList(selectedItems);
			panel.setIndexReportRespond(indexReportRespond);
			panel.createUI();
			
			priceIndexUserService.replacePriceIndexByUser(getCurrentUser(), selectedItems);
			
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
		
		GridLayout gridselectLayout = new GridLayout(6, 1);
		gridselectLayout.setSpacing(true);
		gridselectLayout.setWidth("100%");
		
		select = new ListSelect<>("Choose Element");
		select.setWidth("300px");
		select.setRows(5);
		
		gridselectLayout.addComponent(select, 0,0,1,0);
		
		selected = new ListSelect<>("Selected Element");
		selected.setRows(5);
		selected.setWidth("300px");
		
		gridselectLayout.addComponent(selected, 4,0,5,0);
		
		select.setItemCaptionGenerator(PriceIndex::getComponentCode);
		selected.setItemCaptionGenerator(PriceIndex::getComponentCode);
		
		selectedItems = new Vector();
		selected.setItems(selectedItems);
		
		VerticalLayout buttonLayout = new VerticalLayout();
		
		add = new Button(">>");
		add.addClickListener(e->{
			for(PriceIndex item:select.getSelectedItems()) {
				if(!selectedItems.contains(item)) {
					selectedItems.add(item);
				}
			}
			selected.setItems(selectedItems);
		});
		
		remove = new Button("<<");
		remove.addClickListener(e->{
			selectedItems.removeAll(selected.getSelectedItems());
			
			selected.setItems(selectedItems);
		});

		buttonLayout.addComponent(add);
		buttonLayout.setComponentAlignment(add, Alignment.MIDDLE_CENTER);
		buttonLayout.addComponent(remove);
		buttonLayout.setComponentAlignment(remove, Alignment.MIDDLE_CENTER);
		
		buttonLayout.setWidth("160px");
		gridselectLayout.addComponent(buttonLayout, 2,0,3,0);
		
		mainLayout.addComponent(gridselectLayout);
		
		HorizontalLayout actionLayout = new HorizontalLayout();

		sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.BOTTOM_CENTER);
		actionLayout.addComponent(sumbit);
		actionLayout.setComponentAlignment(sumbit, Alignment.MIDDLE_CENTER);
	}

	private GridLayout buildInput() {
		GridLayout grid = new GridLayout(4, 2);
		grid.setWidth("100%");
		grid.addStyleName("erp-form");
		grid.setSpacing(true);
		
		// 指数描述
		Label contractRefLabel = new Label("Index Desc:");
		contractRefLabel.addStyleName("erp-form-label");
		grid.addComponent(contractRefLabel, 0, 0);
		indexDescValue = new ComboBox();
		List<String> indexDescList=this.reportService.findIndexDesc();
		indexDescContainer=new BeanItemContainer<String>(String.class);
//		indexDescList.add("All");
		indexDescContainer.addAll(indexDescList);
		indexDescValue.setContainerDataSource(indexDescContainer);
		grid.addComponent(indexDescValue, 1, 0);
		
		indexDescValue.addValueChangeListener(e->{
			select.setItems(priceIndexService.findByComponentDesc((String) indexDescValue.getValue()));
		});
		
		HorizontalLayout blLayout = new HorizontalLayout();
		blLayout.setSpacing(true);
		Label blLabel = new Label(StringConstants.DATE+ ":from");
		blLabel.addStyleName("erp-form-label");
		grid.addComponent(blLabel, 0, 1);
		startValue = new DateField();
		startValue.addStyleName("erp-form-control");
		blLayout.addComponent(startValue);
		Label toblLabel = new Label(" to ");
		toblLabel.addStyleName("erp-form-label");
		blLayout.addComponent(toblLabel);
		endValue = new DateField();
		endValue.addStyleName("erp-form-control");
		blLayout.addComponent(endValue);
		grid.addComponent(blLayout, 1, 1, 3, 1);

		return grid;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
