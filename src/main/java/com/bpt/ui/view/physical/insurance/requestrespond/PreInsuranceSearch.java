package com.bpt.ui.view.physical.insurance.requestrespond;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.PreInsurance;
import com.bpt.service.PreInsuranceSearchService;
import com.bpt.service.PreInsuranceService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.Invoice.search.InvoiceRequestWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PreInsuranceSearch extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private PreInsuranceService preInsuranceService;
	@Autowired
	private PreInsuranceSearchService preInsuranceSearchService;

	private Button searchBtn;
	
	private BeanItemContainer<PreInsuranceResponse> container;
	private PreInsuranceRequest preInsuranceRequest = new PreInsuranceRequest();
	
	private PagedFilterTable<IndexedContainer> table;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		searchBtn.addClickListener(e -> {
			Window window = context.getBean(PreInsuranceRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setWidth("100%");
		
		searchBtn=new Button(StringConstants.SRAHCR_BY_CONDITION);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		btnLayout.addComponents(searchBtn);

		// 表格
		PagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = new PagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		table.setFilterDecorator(new PaymentDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				PreInsuranceResponse response = (PreInsuranceResponse) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				if (StringUtils.isTrimEmpty(response.getPreInsuranced())) {
					// 按钮
					Button confirmButton = new Button(StringConstants.Confirm);
					confirmButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(confirmButton);

					confirmButton.addClickListener(e -> {
						MessageBox box = new MessageBox();
						box.setBtnConfirmIcon();
						box.setInfo("Are you sure you want to Confirm ?");
						box.setYesBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								// 保存的提示确认框
								box.close();
								
								ConfirmOperation(response);
							}
						});
						box.setNoBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();
							}
						});
						UI.getCurrent().addWindow(box);
					});
				}
				
				return operationLayout;
			}
		});

		container = new BeanItemContainer<>(PreInsuranceResponse.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vesselName", StringConstants.NAMEA_OF_VESSEL);
		table.setColumnHeader("insuranceCover", StringConstants.Insurance_Cover);
		table.setColumnHeader("insuredAmount", StringConstants.Insurance_Amount);
		table.setColumnHeader("preInsuranced", StringConstants.Pre_Insuranced);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序，与字段
		table.setVisibleColumns("resourceRef", "vesselName", "insuranceCover", "insuredAmount", "preInsuranced",
				"createDate", "action");

		return table;
	}

	private void ConfirmOperation(PreInsuranceResponse response){
		PreInsurance preInsurance = preInsuranceService
				.findById(response.getPreInsuranceId());
		
		preInsurance.setPreInsuranced("Yes");
		
		preInsuranceService.save(preInsurance);
		
		updateData();
	}

	public void updateData() {
		List<PreInsuranceResponse> responses = preInsuranceSearchService.queryPreInsurance(preInsuranceRequest);
		
		container.removeAllItems();
		container.addAll(responses);
	}

	public PreInsuranceRequest getPreInsuranceRequest() {
		return preInsuranceRequest;
	}
}