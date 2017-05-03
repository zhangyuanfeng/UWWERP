package com.bpt.ui.view.physical.Contract.process;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractresourceService;
import com.bpt.util.ERPPanel;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ProcessView extends CustomComponent {
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;
	private Contract contract;

	private ERPPanel panel;

	public void initData(Contract contract) {
		this.contract = contract;
		//
		panel.removeBodyContent();
		VerticalLayout processLayout = buildProcess(contract);
		panel.addBodyContent(processLayout);
	}

	public void refresh() {

	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setCaption("Process");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		panel.setSizeFull();
		mainLayout.addComponent(panel);
		panel.setHeader("Contract Process");

	}

	private VerticalLayout buildProcess(Contract contract) {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();

		int columns = 10;
		int size = 0;
		GridLayout gridLayout = new GridLayout(columns, 6);
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(true);
		mainLayout.addComponent(gridLayout);

		// 合同
		size = columns / 1;
		NodeCard contractNodeCard = buildContractNodeCard(contract);
		gridLayout.addComponent(contractNodeCard, 0, 0, size - 1, 0);

		// 资源
		List<Contractresource> resources = contractresourceService.findByContract(contract);
		size = columns / resources.size();

		for (int i = 0; i < resources.size(); i++) {
			Contractresource resource = resources.get(i);
			NodeCard resourceNodeCard = buildResourceNodeCard(resource);
			gridLayout.addComponent(resourceNodeCard, i * size, 1, (i + 1) * size - 1, 1);
		}

		return mainLayout;
	}

	private NodeCard buildResourceNodeCard(Contractresource resource) {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		String resourceRef = resource.getResourceRef();
		String quantity = resource.getQuantity().toString();
		String laycanName = format.format(resource.getLaycanStartDate()) + format.format(resource.getLaycanEndDate());
		return new NodeCard(resourceRef, quantity, laycanName);
	}

	private NodeCard buildContractNodeCard(Contract contract) {
		String contractRef = contract.getContractId();
		String roleName = contract.getRoleId().getName();
		String statusName = contract.getStatusId().getStatusName();
		return new NodeCard(contractRef, roleName, statusName);
	}

}
