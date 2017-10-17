package com.bpt.ui.view.physical.Contract.Event.transfer;

import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractConfirmedTransfer;
import com.bpt.entity.User;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextArea;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TransferCard extends CustomComponent {
	
	private Contract contract;
	private ContractConfirmedTransfer contractConfirmedTransfer;

	private ComboBox traderValue;
	private ComboBox profitCenterValue;
	private TextArea transferDescriptionValue;
	
	private ERPPanel panel;

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyTeamService companyTeamService;

	public TransferCard() {
	}
	
	@PostConstruct
	private void init() {
		initUI();
	}

	/**
	 * 初始化DisportDeclarationCard
	 * @param disportDeclaration
	 * @param countQtyBil
	 * @param DDRefresh
	 */
	public void init(Contract contract) {
		this.contract = contract;
		
		contractConfirmedTransfer = new ContractConfirmedTransfer();
		contractConfirmedTransfer.setContract(contract);
		
		if (contract != null) {
			traderValue.setValue(contract.getTraderId());
			profitCenterValue.setValue(contract.getProfitCenter());
		} else {
			traderValue.setValue(null);
			profitCenterValue.setValue(null);
		}
	}
	
	private void initUI() {
		BeanItemContainer<User> traderValueContainer = new BeanItemContainer<User>(User.class);
		CompanyDepartment psu = new CompanyDepartment();
		psu.setId(ItemConstants.Business_Department);
		List<CompanyTeam> priceCenterValueList = companyTeamService.findByDepartment(psu);
		BeanItemContainer<CompanyTeam> priceCenterValueContainer = 
				new BeanItemContainer<CompanyTeam>(CompanyTeam.class);

		// 自定义容器
		panel = new ERPPanel();
		setCompositionRoot(panel);
		
		// 设置标题
		panel.setHeader("Internal Transfer");
		
		GridLayout mainInfo = new GridLayout(6, 3);
		panel.addBodyContent(mainInfo);
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		
		// Trader
		Label traderLabel = new Label(StringConstants.TRADER);
		traderValue = new ComboBox();
		traderValueContainer.addAll(userService.findAll());
		traderValue.setContainerDataSource(traderValueContainer);
		traderValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		traderValue.setItemCaptionPropertyId("userid");
		
		// profitCenter
		Label profitCenterLabel = new Label(StringConstants.ProfitCenter);
		profitCenterValue = new ComboBox();
		priceCenterValueContainer.addAll(priceCenterValueList);
		profitCenterValue.setContainerDataSource(priceCenterValueContainer);
		profitCenterValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		profitCenterValue.setItemCaptionPropertyId("name");
		
		Label descriptionLabel = new Label(StringConstants.DESCRIPTION);
		transferDescriptionValue = new TextArea();
		transferDescriptionValue.setHeight("60px");
		transferDescriptionValue.setWidth("100%");
		
		transferDescriptionValue.addValidator(
				new StringLengthValidator("The Description must be 0-255 characters.", 0, 255, true));

		transferDescriptionValue.addValueChangeListener(e -> {
			try {
				transferDescriptionValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				transferDescriptionValue.setValidationVisible(true);
			}
		});
				
		mainInfo.addComponent(traderLabel, 0, 0);
		mainInfo.addComponent(traderValue, 1, 0);
		mainInfo.addComponent(profitCenterLabel, 0, 1);
		mainInfo.addComponent(profitCenterValue, 1, 1);
		
		mainInfo.addComponent(descriptionLabel, 0, 2);
		mainInfo.addComponent(transferDescriptionValue, 1, 2);
	}
	
	public boolean checkSubmit() {
		if (contract == null) {
			NotificationUtil.error("Contract can not be null.");
			
			return false;
		}
		
		if (traderValue.getValue() == null && profitCenterValue.getValue() == null) {
			NotificationUtil.error("Trader, Porfit Center must fill in one.");
			
			return false;
		}
		
		int count = 0;
		if (traderValue.getValue() != null) {
			User trader = (User) traderValue.getValue();
			
			if (trader.equals(contract.getTraderId())) 
				count ++;
		}
		
		if (profitCenterValue.getValue() != null) {
			CompanyTeam team = (CompanyTeam) profitCenterValue.getValue();
			
			if (team.equals(contract.getProfitCenter())) 
				count ++;
		}
		
		if (count == 2) {
			NotificationUtil.error("Trader, Porfit Center must transfer one.");
			
			return false;
		}
		
		try {
			transferDescriptionValue.validate();
		} catch (InvalidValueException invalidValueException) {
			NotificationUtil.error(invalidValueException.getMessage());
			transferDescriptionValue.setValidationVisible(true);

			return false;
		}
		
		return true;
	}
	
	public ContractConfirmedTransfer getContractConfirmedTransfer() {
		if (traderValue.getValue() != null)
			contractConfirmedTransfer.setTrader((User) traderValue.getValue());

		if (profitCenterValue.getValue() != null)
			contractConfirmedTransfer.setProfitCenter((CompanyTeam)profitCenterValue.getValue());

		contractConfirmedTransfer.setTransferDescription(transferDescriptionValue.getValue());
		
		contractConfirmedTransfer.setCreateBy(getCurrentUser());
		contractConfirmedTransfer.setCreateTime(new Date());

		return contractConfirmedTransfer;
	}
	
	private User getCurrentUser() {
        return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
    }
}
