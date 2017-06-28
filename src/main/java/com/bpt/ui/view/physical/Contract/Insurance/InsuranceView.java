package com.bpt.ui.view.physical.Contract.Insurance;

import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Insurance;
import com.bpt.service.InsuranceService;
import com.bpt.util.ERPPanel;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class InsuranceView extends CustomComponent {

	private ApplicationContext context;
	
	private ERPPanel panel;
	private BeanItemContainer<Insurance> container;
	private Table table;
	
	private Contract contract;
	
	private InsuranceService insuranceService;
	
	public InsuranceView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();

		insuranceService = context.getBean(InsuranceService.class);

		setCaption(StringConstants.Insurance);
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		setCompositionRoot(mainLayout);
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");

		//自定义容器
		panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeight("");
		panel.setHeader(StringConstants.CONTRACT_REFERENCE);

		// 按钮
		Button addContract = new Button(StringConstants.New_Insurance);
		panel.addHeaderBtns(addContract);
		addContract.addStyleName("erp-btn erp-primary");
		addContract.addClickListener(e -> {
			AddInsuranceWindow addInsuranceWindow = new AddInsuranceWindow(context);
			addInsuranceWindow.initNewInsurance(contract);
			addInsuranceWindow.setWidth("500px");
			UI.getCurrent().addWindow(addInsuranceWindow);
		});
		
		// 表格
		table = new Table();
		panel.addBodyContent(table);
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<Insurance>(Insurance.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("insuranceRef", StringConstants.Insurance_Ref);
		table.setColumnHeader("resource", StringConstants.RESOURCE_REF);
		table.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		table.setColumnHeader("company", StringConstants.DEPARTMENT_COMPANY);
		table.setColumnHeader("resourceCost", StringConstants.Resource_Cost);
		table.setColumnHeader("ratio", StringConstants.Ratio);
		table.setColumnHeader("fee", StringConstants.Fee);
		table.setColumnHeader("paymentDate", StringConstants.Payment_Date);
		table.setColumnHeader("status", StringConstants.Detail);
		table.setColumnHeader("Action", StringConstants.ACTION);

		table.addGeneratedColumn("resource", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Insurance elementData = (Insurance) itemId;
				if (elementData.getResource() != null) {
					return new Label(elementData.getResource().getResourceRef());
				} else {
					return new Label();
				}
			}
		});
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("issueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Insurance elementData = (Insurance) itemId;
				if (elementData.getIssueDate() != null) {
					return new Label(sdf.format(elementData.getIssueDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("company", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Insurance elementData = (Insurance) itemId;
				if (elementData.getCompany() != null) {
					return new Label(elementData.getCompany().getCompanyName());
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("resourceCost", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Insurance elementData = (Insurance) itemId;
				if (elementData.getInsuranceCost() != null) {
					ContractCostVo vo = new ContractCostVo(elementData.getInsuranceCost());
					return new Label(vo.getDesc());
				} else {
					return new Label();
				}
			}
		});
		
		table.addGeneratedColumn("paymentDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Insurance elementData = (Insurance) itemId;
				if (elementData.getPaymentDate() != null) {
					return new Label(sdf.format(elementData.getPaymentDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Insurance elementData = (Insurance) itemId;
				return new Label(elementData.getStatus().getName());

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Insurance elementData = (Insurance) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(StringConstants.EDIT);

				editButton.addClickListener(e -> {
					AddInsuranceWindow addInsuranceWindow = new AddInsuranceWindow(context);
					addInsuranceWindow.initEditData(elementData, contract);
					addInsuranceWindow.setWidth("500");
					UI.getCurrent().addWindow(addInsuranceWindow);
				});
				editButton.setStyleName("link");

				Button BrowseBtn = new Button(StringConstants.Browse);
				BrowseBtn.setStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseInsuranceWindow browseInsuranceWindow = new BrowseInsuranceWindow();
					browseInsuranceWindow.initBrowseData(elementData);
					browseInsuranceWindow.setWidth("500px");
					UI.getCurrent().addWindow(browseInsuranceWindow);
				});
				operationLayout.addComponents(editButton, BrowseBtn);
				return operationLayout;
			}
		});

		table.setVisibleColumns(
				"insuranceRef", "resource", "issueDate", "company", "resourceCost", "ratio", "fee", "paymentDate", "status", 
				"Action");
	}


	public void initDate(Contract contract){
		this.contract = contract;
		
		panel.setHeader("Contract Reference: "+contract.getContractId());
		container.removeAllItems();
		container.addAll(insuranceService.findByResourceContract(contract));
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}
}
