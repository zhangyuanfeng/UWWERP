package com.bpt.ui.view.physical.insurance;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Insurance;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.InsuranceService;
import com.bpt.service.ItemService;
import com.bpt.ui.view.physical.Contract.Insurance.ContractCostVo;
import com.bpt.ui.view.physical.insurance.requestrespond.InsuranceSearch;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditInsuranceMainWindow extends Window {
	private TextField insuranceRefValue;
	private ComboBox resourceValue;
	private BeanItemContainer<Contractresource> resourceContainer;
	private DateField issueDateValue;
	private ComboBox companyValue;
	private ComboBox resourceCostValue;
	private BeanItemContainer<ContractCostVo> resourceCostContainer;
	private TextField ratioValue;
	private TextField feeValue;
	private DateField paymentDateValue;
	private ComboBox statusValue;
	private Button submit;

	private ComboBox searchBOx;
	@Autowired
	private InsuranceService insuranceService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	private BeanItemContainer<Contract> contractContainer;

	private Contract contract;
	private Contract contractt;

	private Insurance insurance;

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setWidth("400px");
		setCaption(StringConstants.ADD_INSURANCE);
		center();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 查询合同布局
		HorizontalLayout searchLayout = buildSearch();
		mainLayout.addComponent(searchLayout);

		// 表单布局
		GridLayout gridLayout = buildGrid();
		gridLayout.setSpacing(true);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");

		mainLayout.addComponents(gridLayout, submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);

	}

	public GridLayout buildGrid() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 9);
		gridLayout.setWidth("100%");
		Label insuranceRef = new Label(StringConstants.INSURANCE_REF);
		insuranceRefValue = new TextField();
		insuranceRefValue.setRequired(true);
		insuranceRefValue.setRequiredError("Insurance Ref. can not be null.");
		insuranceRefValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 1-50 characters.", 0, 250, false));

		Label resource = new Label(StringConstants.RESOURCE_REF);
		resourceValue = new ComboBox();
		resourceContainer = new BeanItemContainer<Contractresource>(Contractresource.class);
		resourceValue.setContainerDataSource(resourceContainer);
		resourceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceValue.setItemCaptionPropertyId("resourceRef");
		resourceValue.setNullSelectionAllowed(false);

		Label issueDate = new Label(StringConstants.ISSUE_DATE);
		issueDateValue = new DateField();

		Label company = new Label(StringConstants.DEPARTMENT_COMPANY);
		companyValue = new ComboBox();
		BeanItemContainer<Company> companyContainer = new BeanItemContainer<Company>(Company.class);
		companyContainer.addAll(companyService.findByCompanyTypeId(ItemConstants.ITEM_INSURANCE, null).getContent());
		companyValue.setContainerDataSource(companyContainer);
		companyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyValue.setItemCaptionPropertyId("companyCode");
		companyValue.setNullSelectionAllowed(false);

		Label resourceCost = new Label(StringConstants.Resource_Cost);
		resourceCostValue = new ComboBox();
		resourceCostContainer = new BeanItemContainer<ContractCostVo>(ContractCostVo.class);
		resourceCostValue.setContainerDataSource(resourceCostContainer);
		resourceCostValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceCostValue.setItemCaptionPropertyId("desc");
		resourceCostValue.setNullSelectionAllowed(false);

		Label ratio = new Label(StringConstants.Ratio);

		HorizontalLayout ratioLayout = new HorizontalLayout();
		ratioValue = new TextField();
		ratioValue.setValue("0.019");
		ratioLayout.addComponent(ratioValue);
		ratioValue.setRequired(true);
		ratioValue.setRequiredError("Ratio can not be null.");
		ratioValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Amount is a Double and has 1-3 decimal places."));
		Label symbol = new Label("%");
		ratioLayout.addComponent(symbol);
		ratioLayout.setComponentAlignment(symbol, Alignment.MIDDLE_LEFT);

		Label fee = new Label(StringConstants.Fee);
		feeValue = new TextField();
		feeValue.setEnabled(false);

		Label paymentDate = new Label(StringConstants.Payment_Date);
		paymentDateValue = new DateField();

		Label status = new Label(StringConstants.Insurance_Status);
		statusValue = new ComboBox();
		ItemGroup itemGroup = new ItemGroup();
		itemGroup.setId(ItemConstants.GROUP_INSURANCE_STATUS);
		List<Item> itemList = itemService.findByItemGroup(itemGroup);
		BeanItemContainer<Item> statusContainer = new BeanItemContainer<Item>(Item.class);
		statusContainer.addAll(itemList);
		statusValue.setContainerDataSource(statusContainer);
		statusValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		statusValue.setItemCaptionPropertyId("name");
		statusValue.setNullSelectionAllowed(false);

		gridLayout.addComponent(insuranceRef, 0, 0);
		gridLayout.addComponent(insuranceRefValue, 1, 0);
		gridLayout.addComponent(resource, 0, 1);
		gridLayout.addComponent(resourceValue, 1, 1);
		gridLayout.addComponent(issueDate, 0, 2);
		gridLayout.addComponent(issueDateValue, 1, 2);
		gridLayout.addComponent(company, 0, 3);
		gridLayout.addComponent(companyValue, 1, 3);
		gridLayout.addComponent(resourceCost, 0, 4);
		gridLayout.addComponent(resourceCostValue, 1, 4);
		gridLayout.addComponent(ratio, 0, 5);
		gridLayout.addComponent(ratioLayout, 1, 5);
		gridLayout.addComponent(fee, 0, 6);
		gridLayout.addComponent(feeValue, 1, 6);
		gridLayout.addComponent(paymentDate, 0, 7);
		gridLayout.addComponent(paymentDateValue, 1, 7);
		gridLayout.addComponent(status, 0, 8);
		gridLayout.addComponent(statusValue, 1, 8);
		return gridLayout;

	}

	public HorizontalLayout buildSearch() {
		HorizontalLayout btnLayout = new HorizontalLayout();
		Label contractLabel = new Label(StringConstants.CONTRACT_REFERENCE);
		searchBOx = new ComboBox();
		// 查询出口合同
		Item roleId = new Item();
		roleId.setId(2);
		List<Contract> contractList = contractService.findByRoleId(roleId);
		contractContainer = new BeanItemContainer<Contract>(Contract.class);
		contractContainer.addAll(contractList);
		searchBOx.setContainerDataSource(contractContainer);
		searchBOx.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		searchBOx.setItemCaptionPropertyId("contractId");
		Button searchBtn = new Button("Search");
		searchBtn.setVisible(false);
		searchBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponents(contractLabel, searchBOx, searchBtn);
		return btnLayout;

	}

	public void initEvent() {
		insuranceRefValue.addValueChangeListener(e -> {
			try {
				insuranceRefValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				insuranceRefValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		resourceCostValue.addValueChangeListener(e -> {
			feeValue.setValue(calculateFee());
		});

		ratioValue.addValueChangeListener(e -> {
			try {
				String str = ratioValue.getValue();
				String newStr = ratioValue.getValue().trim().replaceAll(",", "");
				
				if(!str.equals(newStr)){
					ratioValue.setValue(newStr);
					return;
				}
				ratioValue.validate();

				if (new BigDecimal(ratioValue.getValue()).compareTo(new BigDecimal(0)) <= 0) {
					submit.setEnabled(false);
					return;
				}

				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				ratioValue.setValidationVisible(true);
				submit.setEnabled(false);
			}

			feeValue.setValue(calculateFee());
		});

		// 当合同改变时，资源也改变
		searchBOx.addValueChangeListener(e -> {
			contractt = (Contract) searchBOx.getValue();
			resourceContainer.removeAllItems();
			resourceContainer.addAll(contractresourceService.findByContract(contract));
		});

		// 当资源改变时，cost改变
		resourceValue.addValueChangeListener(e -> {
			List<ContractCostVo> contractCostVoList = new ArrayList<ContractCostVo>();

			ItemGroup costTypeGroup = new ItemGroup();
			costTypeGroup.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);
			List<ContractCost> contractCostList = contractCostService.findByContractAndCostTypeItemGroup(contractt,
					costTypeGroup);
			if (!ObjectUtils.isEmpty(contractCostList)) {
				for (ContractCost tmp : contractCostList) {
					contractCostVoList.add(new ContractCostVo(tmp));
				}
			}

			resourceCostContainer.removeAllItems();
			resourceCostContainer.addAll(contractCostVoList);

		});

		submit.addClickListener(e -> {

			if (!submitBefore()) {
				return;
			}
			// P1703152
			insurance.setUpdateBy(getCurrentUser());
			insurance.setUpdateTime(new Date());

			insurance.setInsuranceRef(insuranceRefValue.getValue());
			insurance.setResource((Contractresource) resourceValue.getValue());
			insurance.setIssueDate(issueDateValue.getValue());
			insurance.setCompany((Company) companyValue.getValue());
			if (resourceCostValue.getValue() != null) {
				ContractCostVo cost = (ContractCostVo) resourceCostValue.getValue();
				insurance.setResourceCost(cost.getEntity());
			}
			insurance.setRatio(ratioValue.getValue() == null ? new Double("0") : new Double(ratioValue.getValue()));
			insurance.setFee(feeValue.getValue() == null ? new Double("0") : new Double(feeValue.getValue()));
			insurance.setPaymentDate(paymentDateValue.getValue());
			insurance.setStatus((Item) statusValue.getValue());

			insuranceService.save(insurance);
			submitAfter();
		});
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private String calculateFee() {
		String fee_s = "0";

		if (resourceCostValue.getValue() != null) {
			ContractCostVo cost = (ContractCostVo) resourceCostValue.getValue();
			BigDecimal amount_bd = new BigDecimal(0);
			if (new BigDecimal(cost.getEntity().getAmount()).compareTo(new BigDecimal(0)) > 0) {
				amount_bd = new BigDecimal(cost.getEntity().getAmount());
			} else {
				return "0";
			}

			BigDecimal ratio_bd = new BigDecimal(0);
			if (!StringUtils.isTrimEmpty(ratioValue.getValue())) {
				ratio_bd = new BigDecimal(ratioValue.getValue());
			} else {
				return "0";
			}

			// Cost Amount * ratio% * 1.1
			fee_s = amount_bd.multiply(ratio_bd).multiply(new BigDecimal(1.1))
					.divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP).toString();
		}

		return fee_s;
	}

	public void initEditData(Insurance insurance, Contract contract) {
		this.insurance = insurance;
		this.contract = contract;

		searchBOx.setValue(contract);

		resourceContainer.removeAllItems();
		resourceContainer.addAll(contractresourceService.findByContract(contract));

		List<ContractCostVo> contractCostVoList = new ArrayList<ContractCostVo>();

		ItemGroup costTypeGroup = new ItemGroup();
		costTypeGroup.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);
		List<ContractCost> contractCostList = contractCostService.findByContractAndCostTypeItemGroup(contract,
				costTypeGroup);
		if (!ObjectUtils.isEmpty(contractCostList)) {
			for (ContractCost tmp : contractCostList) {
				contractCostVoList.add(new ContractCostVo(tmp));
			}
		}

		resourceCostContainer.removeAllItems();
		resourceCostContainer.addAll(contractCostVoList);

		insuranceRefValue.setValue(insurance.getInsuranceRef());
		resourceValue.setValue(insurance.getResource());
		issueDateValue.setValue(insurance.getIssueDate());
		companyValue.setValue(insurance.getCompany());
		resourceCostValue.setValue(new ContractCostVo(insurance.getResourceCost()));
		ratioValue.setValue(NumberUtils.doubleToString(insurance.getRatio()));
		feeValue.setValue(NumberUtils.doubleToString(insurance.getFee()));
		paymentDateValue.setValue(insurance.getPaymentDate());
		statusValue.setValue(insurance.getStatus());
	}

	public void submitAfter() {
		close();
		InsuranceSearch view = (InsuranceSearch) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	public Boolean submitBefore() {
		if (insuranceRefValue.getValue() == null || insuranceRefValue.getValue().equals("")) {
			NotificationUtil.error("Insurance Ref. can not be null ");
			return false;
		}
		return true;

	}

}
