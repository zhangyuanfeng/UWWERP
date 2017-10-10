package com.bpt.ui.view.physical.Contract.LandBilling;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.service.BLResourceMappingService;
import com.bpt.util.ERPPanel;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailLandBillingView extends CustomComponent implements LandBillingRefresh {

	private ApplicationContext context;
	
	private Contract contract;
	
	private BLResourceMappingService blResourceMappingService;
		
	// 2017-02-24 BE-67
	private ERPPanel panel;
	private BeanItemContainer<Ladingbill> container;
	private Table table;

	public ContractDetailLandBillingView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();

		blResourceMappingService = context.getBean(BLResourceMappingService.class);

		setCaption(StringConstants.BL);
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		setCompositionRoot(mainLayout);
		mainLayout.addStyleName("erp-box-block erp-p-15");
		mainLayout.setSizeFull();

		// 2017-02-24 BE-67
		// 自定义容器
		panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeader(StringConstants.CONTRACT_REFERENCE);
		
		// 表格
		table = new Table();
		panel.addBodyContent(table);
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<Ladingbill>(Ladingbill.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("blRef", StringConstants.BL_Ref);
		table.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		table.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		table.setColumnHeader("loadingPort", StringConstants.LOADING_PORT);
		table.setColumnHeader("dischargePort", StringConstants.DISCHARGING_PORT);
		table.setColumnHeader("Action", StringConstants.ACTION);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("##,###,###.00");
		
		table.addGeneratedColumn("weight", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				if (elementData.getWeight() != null) {
					return new Label(df.format(elementData.getWeight()));
				} else {
					return new Label();
				}

			}
		});
		
		table.addGeneratedColumn("issueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				if (elementData.getIssueDate() != null) {
					return new Label(sdf.format(elementData.getIssueDate()));
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("loadingPort", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				if (elementData.getLoadingPort() != null)
					return new Label(elementData.getLoadingPort().getName());
				else
					return new Label();
			}
		});

		table.addGeneratedColumn("dischargePort", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;
				if (elementData.getDischargePort() != null)
					return new Label(elementData.getDischargePort().getName());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Ladingbill elementData = (Ladingbill) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				Button BrowseBtn = new Button(StringConstants.Browse);
				operationLayout.addComponent(BrowseBtn);
				BrowseBtn.setStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseContractLandBillingWindow browseWindow = new BrowseContractLandBillingWindow();
					browseWindow.initBrowseData(elementData);
					browseWindow.setWidth("500px");
					UI.getCurrent().addWindow(browseWindow);
				});

				return operationLayout;
			}
		});

		table.setVisibleColumns("blRef", "weight", "issueDate", "loadingPort", "dischargePort", "Action");
	}


	public void initDate(Contract contract){
		this.contract = contract;
		
		ItemGroup group = new ItemGroup();
		group.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);
		
		panel.setHeader("Contract Reference: "+contract.getContractId());
		container.removeAllItems();
		container.addAll(blResourceMappingService.findBLByContract(contract));
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	@Override
	public void refresh(Contract contract) {
		initDate(contract);
	}
}
