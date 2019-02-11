package com.bpt.ui.view.physical.Contract.Parameter;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractresourceService;
import com.constant.StringConstants;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TabSheet.SelectedTabChangeEvent;
import com.vaadin.ui.TabSheet.SelectedTabChangeListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings({ "serial" })
@Component
@Scope("prototype")
public class ContractDetailParameterView extends CustomComponent {

	private Contract contract;

	private ApplicationContext context;
	private ContractresourceService contractresourceService;

	// 主布局
	private VerticalLayout mainLayout;

	public ContractDetailParameterView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();

		contractresourceService = context.getBean(ContractresourceService.class);

		setCaption(StringConstants.Parameter);
		setSizeFull();

		// 主布局
		mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
	}

	public void initDate(Contract contract, Boolean edit) {
		this.contract = contract;

		this.setEnabled(edit);

		// 清空所有组件
		mainLayout.removeAllComponents();

		// 创建标签组
		TabSheet tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);
		// 根据合同状况控制是否可以操作
		Boolean isVisible = true;

		List<Contractresource> resources = contractresourceService.findByContract(contract);
		for (Contractresource resource : resources) {
			ResourceParameter resourceParameter = context.getBean(ResourceParameter.class);
			resourceParameter.setEnabled(isVisible);
			resourceParameter.setResource(resource);
			tabSheet.addTab(resourceParameter);
		}
		
		ResourceParameter resourceParameter = (ResourceParameter) tabSheet.getSelectedTab();
		
		if (resourceParameter != null) {
			resourceParameter.refreshUI();
		}

		tabSheet.addSelectedTabChangeListener(new SelectedTabChangeListener() {
			@Override
			public void selectedTabChange(SelectedTabChangeEvent event) {
				ResourceParameter resourceParameter = (ResourceParameter) tabSheet.getSelectedTab();
				resourceParameter.refreshUI();
			}
		});
	}
	
	

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}
}
