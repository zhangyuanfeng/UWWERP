package com.bpt.ui.view.physical.Contract.LC;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.service.ContractService;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailLCView extends CustomComponent {


	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	
	private Contract contract;
	
	private ContractService contractService;
	
	private Label refName;
	
	private Label role;

	private Label contractDate;
	
	private Label contractType;

	public ContractDetailLCView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		setCaption("LC");
		
		Panel panel = new Panel();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		// 客户信息布局
		GridLayout mainInfoLayout = buildMainInfo();
		mainInfoLayout.setWidth("100%");
		mainInfoLayout.setSpacing(true);
		mainLayout.addComponent(mainInfoLayout);
		
		panel.setSizeFull();
		panel.setContent(mainLayout);
		
		setCompositionRoot(panel);
	}


	

	private GridLayout buildMainInfo() {

		GridLayout mainInfo = new GridLayout(6, 8);
		
		mainInfo.setCaption("Main Detail");
		
		Label ContractReference = new Label("Contract Reference:");
		refName = new Label();
		mainInfo.addComponent(ContractReference, 0,0);
		mainInfo.addComponent(refName, 1,0);
		
		Label Role = new Label("Role:");
		role = new Label();
		mainInfo.addComponent(Role, 2,0);
		mainInfo.addComponent(role, 3,0);
		
		Label ContractDate = new Label("Contract Date:");
		contractDate = new Label();
		mainInfo.addComponent(ContractDate, 0,1);
		mainInfo.addComponent(contractDate, 1,1);
		
		Label ContractType = new Label("Contract Type:");
		contractType = new Label();
		mainInfo.addComponent(ContractType, 2,1);
		mainInfo.addComponent(contractType, 3,1);
		
		return mainInfo;
	}




	public void initDate(Contract contract){
		this.contract = contract;
		
		refName.setValue(contract.getContractId());
		role.setValue(contract.getRoleId().getName());
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}


}
