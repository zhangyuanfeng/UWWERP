package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class DisportDeclarationCard extends CustomComponent {

	private ComboBox DisportDeclarationValue;
	private BeanItemContainer<Port> DisportDeclarationContainer;
	private ComboBox DisportAgentValue;
	private BeanItemContainer<Company> DisportAgentContainer;
	private ErpComboBox AgentNominatorValue;
	private BeanItemContainer<Company> AgentNominatorContainer;
	private TextField QtyDeclaredValue;
	private BeanItemContainer<BLDDMapping> blDDMappingContainer;
	private ERPPanel panel;
	
	private ConfirmButton RemoveButton;

	private DisportDeclaration disportDeclaration;
	private Set<BLDDMapping> blDDMappingList = new HashSet<BLDDMapping>();
	private Map<Integer, BigDecimal> countQtyBill = new HashMap<Integer, BigDecimal>();
	private DisportDeclarationEventRefresh DDRefresh;
	
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;
	
	public DisportDeclarationCard() {
		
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
	public void init(DisportDeclaration disportDeclaration, Map<Integer, BigDecimal> countQtyBil, DisportDeclarationEventRefresh DDRefresh) {
		this.disportDeclaration = disportDeclaration;
		this.countQtyBill = countQtyBil;
		this.DDRefresh = DDRefresh;
		
		// 代理AgentNominator
		List<Company> agencys = companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_PORT_AGENCY.getId());
		
		DisportAgentContainer.removeAllItems();
		DisportAgentContainer.addAll(agencys);		

		// 提名
		List<Company> nominators = new ArrayList<Company>();
		
		if (disportDeclaration.getResource() != null && disportDeclaration.getResource().getContract() != null) {
			Contract contract = contractService.findById(disportDeclaration.getResource().getContract().getId());
			
			if (contract != null) {
				// 根据当前资源所属的合同得到
				nominators.add(contract.getBroker());
				nominators.add(contract.getCounterpartyId());
				nominators.add(contract.getInvoiceCounterpartyId());
				nominators.add(contract.getOfferCounterparty());
				nominators.add(contract.getRegardCounterpartyId());
				nominators.add(contract.getShipCounterpartyId());
			}
			
			// 根据当前资源的Conterparty_resource所有的合同中得到
			Contractresource counterpartyResource = disportDeclaration.getResource().getCounterpartyResource();
			if (counterpartyResource.getContract() != null) {
				Contract counterpartyContract = contractService.findById(counterpartyResource.getContract().getId());
				if (counterpartyContract != null) {
					nominators.add(counterpartyContract.getBroker());
					nominators.add(counterpartyContract.getCounterpartyId());
					nominators.add(counterpartyContract.getInvoiceCounterpartyId());
					nominators.add(counterpartyContract.getOfferCounterparty());
					nominators.add(counterpartyContract.getRegardCounterpartyId());
					nominators.add(counterpartyContract.getShipCounterpartyId());
				}
			}
		}
		
		// PSU
		nominators.add(applicationConfiguration.getDefaultIntLE());
		nominators.add(companyService.findByCodeAndCompanyType("FOX-CHEM", ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));
		
		AgentNominatorContainer.removeAllItems();
		AgentNominatorContainer.addAll(nominators);
		
		blDDMappingContainer.removeAllItems();
		
//		if (disportDeclaration != null && disportDeclaration.getId() != null) {
//			RemoveButton.setEnabled(false);
//		}
	}
	
	/**
	 * 待编辑数据
	 */
	public void initEditDisportDeclaration() {
		if (disportDeclaration != null && disportDeclaration.getId() != null) {
			if (disportDeclaration.getPort() != null)
				DisportDeclarationValue.setValue(disportDeclaration.getPort());
			
			if (disportDeclaration.getDisportAgent() != null)
				DisportAgentValue.setValue(disportDeclaration.getDisportAgent());
			
			if (disportDeclaration.getAgentNominator() != null)
				AgentNominatorValue.setValue(disportDeclaration.getAgentNominator());
			
			if (disportDeclaration.getQuantity() != null)
				QtyDeclaredValue.setValue(NumberUtils.bigDecimalToString(disportDeclaration.getQuantity()));
			
			blDDMappingContainer.addAll(blDDMappingService.findByDisportDeclaration(disportDeclaration));
		}
	}

	private void initUI() {

		// 自定义容器
		panel = new ERPPanel();
		setCompositionRoot(panel);
		
		// 按钮
		RemoveButton = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
		panel.addHeaderComponents(RemoveButton);
		RemoveButton.addStyleName("erp-btn erp-primary");
		RemoveButton.addClickListener(e -> {
			delete();
		});


		GridLayout mainInfo = new GridLayout(6, 3);
		panel.addBodyContent(mainInfo);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);

		// ****************************** Line 1 *****************************
		Label DisportDeclaration = new Label(StringConstants.Disport_Declaration);
		DisportDeclaration.addStyleName("erp-control-label");
		DisportDeclarationValue = new ComboBox();
		DisportDeclarationValue.addStyleName("erp-form-control");
		DisportDeclarationValue.setRequired(true);
		DisportDeclarationValue.setNullSelectionAllowed(false);
		DisportDeclarationValue.setRequiredError("Disport Declaration can not be null.");
		DisportDeclarationContainer = new BeanItemContainer<Port>(Port.class); 
		DisportDeclarationValue.setContainerDataSource(DisportDeclarationContainer);
		DisportDeclarationValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		DisportDeclarationValue.setNewItemsAllowed(true);
		DisportDeclarationValue.setItemCaptionPropertyId("name");
		
		DisportDeclarationValue.addValueChangeListener(e -> {
			if (DisportDeclarationValue.getValue() != null) {
				DDRefresh.refreshDisportDeclaration();
			}
		});
		
		Label DisportAgent = new Label(StringConstants.Disport_Agent);
		DisportAgent.addStyleName("erp-control-label");
		DisportAgentValue = new ErpComboBox();
		DisportAgentValue.addStyleName("erp-form-control");
		DisportAgentValue.setRequired(true);
		DisportAgentValue.setRequiredError("Disport Agnet can not be null.");
		DisportAgentValue.setNullSelectionAllowed(false);
		DisportAgentContainer = new BeanItemContainer<Company>(Company.class); 
		DisportAgentValue.setContainerDataSource(DisportAgentContainer);
		DisportAgentValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		DisportAgentValue.setNewItemsAllowed(true);
		DisportAgentValue.setItemCaptionPropertyId("companyNameCn");
		
		Label AgentNominator = new Label(StringConstants.Agent_Nominator);
		AgentNominator.addStyleName("erp-control-label");
		AgentNominatorValue = new ErpComboBox();
		AgentNominatorValue.setRequired(true);
		AgentNominatorValue.setRequiredError("Agnet Nominator can not be null.");
		AgentNominatorValue.setNullSelectionAllowed(false);
		AgentNominatorValue.addStyleName("erp-form-control");
		AgentNominatorContainer = new BeanItemContainer<Company>(Company.class); 
		AgentNominatorValue.setContainerDataSource(AgentNominatorContainer);
		AgentNominatorValue.setNewItemsAllowed(true);
		

		// ****************************** Line 2 *****************************
		Label QtyDeclared = new Label(StringConstants.Qty_Declared);
		QtyDeclared.addStyleName("erp-control-label");
		QtyDeclaredValue = new TextField();
		QtyDeclaredValue.setEnabled(false);
		QtyDeclaredValue.addStyleName("erp-form-control");
		QtyDeclaredValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Qty Declared is a BigDecimal and has 1-4 decimal places."));
		QtyDeclaredValue.addValueChangeListener(e -> {
			try {
				String value = QtyDeclaredValue.getValue();
				String newstr = QtyDeclaredValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					QtyDeclaredValue.setValue(newstr);
					return;
				}

				// 处理前后的值相等的情况下，再验证。
				QtyDeclaredValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				QtyDeclaredValue.setValidationVisible(true);
			}
		});
		
		
		Button SelectBill = new Button(StringConstants.Select_Bill);
		SelectBill.addStyleName("erp-btn erp-primary");
		
		mainInfo.addComponent(DisportDeclaration, 0, 0);
		mainInfo.addComponent(DisportDeclarationValue, 1, 0);
		mainInfo.addComponent(DisportAgent, 2, 0);
		mainInfo.addComponent(DisportAgentValue, 3, 0);
		mainInfo.addComponent(AgentNominator, 4, 0);
		mainInfo.addComponent(AgentNominatorValue, 5, 0);
		
		mainInfo.addComponent(QtyDeclared, 0, 1);
		mainInfo.addComponent(QtyDeclaredValue, 1, 1);
		mainInfo.addComponent(SelectBill, 5, 1);
		
		Table table = new Table();
		blDDMappingContainer = new BeanItemContainer<BLDDMapping>(BLDDMapping.class);
		SelectBill.addClickListener(e -> {
			AfterBLDDMappingSelect prvAfter = new AfterBLDDMappingSelect() {
				@Override
				public void afterSelected(List<BLDDMapping> blDDMappings, Map<Integer, BigDecimal> countQtyMap) {
					blDDMappingContainer.removeAllItems();
					blDDMappingContainer.addAll(blDDMappings);
					table.setPageLength(blDDMappingContainer.size());
					
					blDDMappingList.clear();
					if (ObjectUtils.isEmpty(blDDMappings)) 
						return;
					
					BigDecimal Qty = new BigDecimal(0);
					DecimalFormat df = new DecimalFormat("##,###.000"); 
					
					for (BLDDMapping tmp : blDDMappings) {
						blDDMappingList.add(tmp);
						
						Qty = Qty.add(tmp.getAmount());
					}
					
//					countQtyBill.clear();
					countQtyBill.putAll(countQtyMap);
					
					if (Qty.compareTo(new BigDecimal(0)) > 0) {
						QtyDeclaredValue.setValue(df.format(Qty));
					} else {
						QtyDeclaredValue.setValue("0.000");
					}
					
					DDRefresh.refreshCountQtyBill(countQtyMap);
				}
			};
			
			Map<Integer, BigDecimal> alertQtyBill = new HashMap<Integer, BigDecimal>();
			Map<Integer, BigDecimal> amountQtyBill = new HashMap<Integer, BigDecimal>();
			
			List<BLDDMapping> blDDMappingList = blDDMappingContainer.getItemIds();
			if (!ObjectUtils.isEmpty(blDDMappingList)) {
				for (BLDDMapping bl : blDDMappingList) {
					if (bl.getAmount() != null && bl.getAmount().compareTo(new BigDecimal("0")) > 0 ) {
						amountQtyBill.put(bl.getBl().getId(),bl.getAmount());
						
					}
				}
			}
			
			// 计算select弹框中已分配Qty
			for (Integer id : countQtyBill.keySet()) {
				BigDecimal qty = countQtyBill.get(id);
				if (amountQtyBill.containsKey(id)) {
					qty = qty.subtract(amountQtyBill.get(id));
				}
				
				if (qty.compareTo(new BigDecimal(0)) > 0)
					alertQtyBill.put(id, qty);
				else 
					alertQtyBill.put(id, new BigDecimal(0));
			}
			
			
			SelectBLDDMappingWindow window = context.getBean(SelectBLDDMappingWindow.class, 
					disportDeclaration.getResource(), blDDMappingList, alertQtyBill, prvAfter);
			UI.getCurrent().addWindow(window);
		});
		
		panel.addBodyContent(table);
		
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(3);
		table.setWidth("100%");
		table.setColumnHeader("blId", StringConstants.Bill_ID);
		table.setColumnHeader("blRef", StringConstants.Bill_Ref);
		table.setColumnHeader("weight", StringConstants.Bill_Qty);
		table.setColumnHeader("amount", StringConstants.Qty);

		table.setContainerDataSource(blDDMappingContainer);
		
		DecimalFormat df = new DecimalFormat("###,###,##0.000"); 

		table.addGeneratedColumn("blId", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping elementData = (BLDDMapping) itemId;
				
				return new Label(elementData.getBl().getId().toString());
			}
		});
		
		table.addGeneratedColumn("blRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping elementData = (BLDDMapping) itemId;
				
				return new Label(elementData.getBl().getBlRef());
			}
		});
		
		table.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping elementData = (BLDDMapping) itemId;
				
				if (elementData.getBl() == null || elementData.getBl().getWeight() == null)
					return new Label("0.00");
				else
					return new Label(df.format(elementData.getBl().getWeight()));
			}
		});
		
		table.addGeneratedColumn("amount", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLDDMapping elementData = (BLDDMapping) itemId;
				
				if (elementData.getAmount() == null)
					return new Label("0.000");
				else
					return new Label(df.format(elementData.getAmount()));
			}
		});

		table.setVisibleColumns("blId", "blRef", "weight", "amount");
	}

	// 删除方法
	public void delete(){
		// 移除card中已分配Qty
		List<BLDDMapping> blDDMappingList = blDDMappingContainer.getItemIds();
		if (!ObjectUtils.isEmpty(blDDMappingList)) {
			for (BLDDMapping bl : blDDMappingList) {
				if (bl.getAmount() != null && bl.getAmount().compareTo(new BigDecimal("0")) > 0 
						&& bl.getBl() != null && countQtyBill.containsKey(bl.getBl().getId())) {
					BigDecimal qty = countQtyBill.get(bl.getBl().getId());
					qty = qty.subtract(bl.getAmount());
					
					if (qty.compareTo(new BigDecimal(0)) > 0)
						countQtyBill.put(bl.getBl().getId(), qty);
					else 
						countQtyBill.put(bl.getBl().getId(), new BigDecimal(0));
				}
			}
			blDDMappingService.delete(blDDMappingList);
		}
		
		if(disportDeclaration.getId()!=null) {
			resourceComponentService.deleteByDisportDeclaration(disportDeclaration);
			disportDeclarationService.delete(disportDeclaration);
		}
		
		DDRefresh.refreshCards(this);		
	}
	public boolean checkSubmit() {
		if (disportDeclaration == null || disportDeclaration.getId() == null) {
			if (ObjectUtils.isEmpty(blDDMappingList)) {
				NotificationUtil.error("The Disport Declaration select at least one Bill.");
				return false;
			}
		}
		
		return true;
	}
	
	public boolean validate(){
		boolean flag = true;
		if(DisportDeclarationValue.getValue() == null){
			NotificationUtil.error("Disport Declaration can not be null.");
			return false;
		}
		
		if (ObjectUtils.isEmpty(blDDMappingList)) {
			NotificationUtil.error("The Disport Declaration select at least one Bill.");
			return false;
		}
		
		if(DisportAgentValue.getValue() == null){
			NotificationUtil.error("Disport Agent can not be null.");
			return false;
		}
		
		if(AgentNominatorValue.getValue() == null){
			NotificationUtil.error("Agent Nominator can not be null.");
			return false;
		}
		
		
		return flag;
	}
	
	public void submit() {
		if(DisportDeclarationValue.getValue() == null){
			NotificationUtil.error("Disport Declaration can not be null.");
			return;
		}
		DisportDeclaration disportDeclaration = getDisportDeclaration();
		
		if (disportDeclaration != null && disportDeclaration.getId() != null) {
			List<BLDDMapping> list = blDDMappingService.findByDisportDeclaration(disportDeclaration);
			
			if (!ObjectUtils.isEmpty(blDDMappingList) && !ObjectUtils.isEmpty(list)) {
				blDDMappingService.delete(list);
			}
		} else {
			if (ObjectUtils.isEmpty(blDDMappingList)) {
				NotificationUtil.error("The Disport Declaration select at least one Bill.");
				return ;
			}
		}
		
		if(DisportAgentValue.getValue() == null){
			NotificationUtil.error("Disport Agent can not be null.");
			return;
		}
		
		if(AgentNominatorValue.getValue() == null){
			NotificationUtil.error("Agent Nominator can not be null.");
			return;
		}
		
		if (disportDeclaration.getId() != null) {
			DisportDeclaration oldDisportDeclaration = disportDeclarationService.findById(disportDeclaration.getId());
			if (!disportDeclaration.getPort().getName().equals(oldDisportDeclaration.getPort().getName())) {
				List<ResourceComponent> componentList = resourceComponentService.findByDisportDeclaration(oldDisportDeclaration);
				for (ResourceComponent component : componentList) {
					String oldName = component.getComponentValueStage();
					if (oldName.indexOf("|") > 0) {
						String newName = oldName.replace(oldDisportDeclaration.getPort().getName(), disportDeclaration.getPort().getName());
						component.setComponentValueStage(newName);
						resourceComponentService.save(component);
					}
				}
			}
		}
		
		disportDeclarationService.save(disportDeclaration, blDDMappingList);
		
//		//submit后更改BL表中isSelect状态
//		for(BLDDMapping bldd:blDDMappingList){
//			Ladingbill bl = bldd.getBl();
//			bl.setStatus(277);
//			billLadingService.save(bl);
//		}
	}
	
	private DisportDeclaration getDisportDeclaration() {

		// port
		if (DisportDeclarationValue.getValue() != null)
			disportDeclaration.setPort((Port) DisportDeclarationValue.getValue());

		if (DisportAgentValue.getValue() != null)
			disportDeclaration.setDisportAgent((Company) DisportAgentValue.getValue());

		if (AgentNominatorValue.getValue() != null)
			disportDeclaration.setAgentNominator((Company) AgentNominatorValue.getValue());
		
		if (!StringUtils.isTrimEmpty(QtyDeclaredValue.getValue()))
			disportDeclaration.setQuantity(new BigDecimal(QtyDeclaredValue.getValue().replaceAll(",", "")));
		
		disportDeclaration.setCreateBy(getCurrentUser());
		disportDeclaration.setCreateTime(new Date());

		return disportDeclaration;
	}
	
	private User getCurrentUser() {
        return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
    }

	public ComboBox getDisportDeclarationValue() {
		return DisportDeclarationValue;
	}

	public void setDisportDeclarationValue(ComboBox disportDeclarationValue) {
		DisportDeclarationValue = disportDeclarationValue;
	}

	public BeanItemContainer<Port> getDisportDeclarationContainer() {
		return DisportDeclarationContainer;
	}

	public void setDisportDeclarationContainer(BeanItemContainer<Port> disportDeclarationContainer) {
		DisportDeclarationContainer = disportDeclarationContainer;
	}
}
