package com.bpt.ui.view.physical.Contract.Insurance;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Insurance;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.InsuranceService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddInsuranceWindow extends Window {

	private TextField insuranceRefValue;
	private ComboBox resourceValue;
	private BeanItemContainer<Contractresource> resourceContainer;
	private DateField issueDateValue;
	private ErpComboBox companyValue;
	private ComboBox resourceCostValue;
	private BeanItemContainer<ContractCostVo> resourceCostContainer;
	private TextField insuranceCostValue;
	// private BeanItemContainer<ContractCostVo> insuranceCostContainer;
	private TextField ratioValue;
	private TextField feeValue;
	private DateField paymentDateValue;
	private ComboBox statusValue;
	private Button submit;

	private InsuranceService insuranceService;
	private ItemService itemService;
	private CompanyService companyService;
	private ContractresourceService contractresourceService;
	private ContractCostService contractCostService;
	private ContractInvoiceService contractInvoiceService;
	private ContractInvoiceDetailService contractInvoiceDetailService;

	private Contract contract;

	private Insurance insurance;

	public AddInsuranceWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		insuranceService = context.getBean(InsuranceService.class);
		itemService = context.getBean(ItemService.class);
		companyService = context.getBean(CompanyService.class);
		contractresourceService = context.getBean(ContractresourceService.class);
		contractCostService = context.getBean(ContractCostService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 10);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("80%");

		Label insuranceRef = new Label(StringConstants.INSURANCE_REF);
		insuranceRefValue = new TextField();
		insuranceRefValue.setRequired(true);
		insuranceRefValue.setRequiredError("Insurance Ref. can not be null.");
		insuranceRefValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 1-50 characters.", 0, 250, false));

		Label resource = new Label(StringConstants.RESOURCE_REF);
		resourceValue = new ComboBox();
		resourceValue.setRequired(true);
		resourceContainer = new BeanItemContainer<Contractresource>(Contractresource.class);
		resourceValue.setContainerDataSource(resourceContainer);
		resourceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceValue.setItemCaptionPropertyId("resourceRef");
		resourceValue.setNullSelectionAllowed(false);

		Label issueDate = new Label(StringConstants.ISSUE_DATE);
		issueDateValue = new DateField();

		Label company = new Label(StringConstants.DEPARTMENT_COMPANY);
		companyValue = new ErpComboBox();
		companyValue.setRequired(true);
		BeanItemContainer<Company> companyContainer = new BeanItemContainer<Company>(Company.class);
		companyContainer.addAll(companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_INSURANCE.getId()));
		companyValue.setContainerDataSource(companyContainer);
		companyValue.setNullSelectionAllowed(false);

		Label resourceCost = new Label(StringConstants.Resource_Cost);
		resourceCostValue = new ComboBox();
		resourceCostContainer = new BeanItemContainer<ContractCostVo>(ContractCostVo.class);
		resourceCostValue.setContainerDataSource(resourceCostContainer);
		resourceCostValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceCostValue.setItemCaptionPropertyId("desc");
		resourceCostValue.setNullSelectionAllowed(false);

		Label insuranceCost = new Label("Insurance Cost");
		insuranceCostValue = new TextField();

		Label ratio = new Label(StringConstants.Ratio);

		HorizontalLayout ratioLayout = new HorizontalLayout();
		ratioValue = new TextField();
		ratioValue.setValue("0.019");
		ratioLayout.addComponent(ratioValue);
		ratioValue.setRequired(true);
		ratioValue.setRequiredError("Ratio can not be null.");
		ratioValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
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
		gridLayout.addComponent(insuranceCost, 0, 6);
		gridLayout.addComponent(insuranceCostValue, 1, 6);
		gridLayout.addComponent(fee, 0, 7);
		gridLayout.addComponent(feeValue, 1, 7);
		gridLayout.addComponent(paymentDate, 0, 8);
		gridLayout.addComponent(paymentDateValue, 1, 8);
		gridLayout.addComponent(status, 0, 9);
		gridLayout.addComponent(statusValue, 1, 9);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		// submit.setWidth("100px");

		mainLayout.addComponents(gridLayout, submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);

		initEvent();
	}

	private void initEvent() {
		resourceCostValue.addValueChangeListener(e -> {
			insuranceCostValue.setValue(calculateFee());
		});

		insuranceCostValue.addValueChangeListener(e->{
			feeValue.setValue(calculateFee());
		});
		
		ratioValue.addValueChangeListener(e -> {
			try {
				String value = ratioValue.getValue();
				String newstr = ratioValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					ratioValue.setValue(newstr);
					return;
				}

				ratioValue.validate();

				if (new BigDecimal(ratioValue.getValue()).compareTo(new BigDecimal(0)) <= 0) {
					submit.setEnabled(false);
					return;
				}

				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				ratioValue.setValidationVisible(true);
				submit.setEnabled(false);
			}

			feeValue.setValue(calculateFee());
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			if (!checkBeforeSumbit()) {
				submit.setEnabled(true);
				return;
			}

			if (insurance == null) {
				insurance = new Insurance();
			}

			if (insurance.getId() == null) {
				insurance.setCreateBy(getCurrentUser());
				insurance.setCreateTime(new Date());
			}

			insurance.setUpdateBy(getCurrentUser());
			insurance.setUpdateTime(new Date());

			insurance.setInsuranceRef(insuranceRefValue.getValue());
			insurance.setResource((Contractresource) resourceValue.getValue());
			insurance.setIssueDate(issueDateValue.getValue());
			insurance.setCompany((Company) companyValue.getValue());
			if (resourceCostValue.getValue() != null) {
				ContractCostVo cost = (ContractCostVo) resourceCostValue.getValue();
				insurance.setInsuranceCost(cost.getEntity());
			}
			// insurance.setInsuranceCost((ContractCost)
			// insuranceCostValue.getValue());
			insurance.setRatio(
					ratioValue.getValue() == null ? new BigDecimal("0") : new BigDecimal(ratioValue.getValue()));
			insurance.setFee(feeValue.getValue() == null ? new BigDecimal("0") : new BigDecimal(feeValue.getValue()));
			insurance.setPaymentDate(paymentDateValue.getValue());
			insurance.setStatus((Item) statusValue.getValue());

			createCostAndInvoiceByInsurance(insurance);
			insuranceService.save(insurance);

			commitAfter();
		});
	}

	private boolean checkBeforeSumbit() {
		if (insuranceRefValue.getValue().equals("")) {
			NotificationUtil.error("InsuranceRef cannot be null");
			return false;
		}

		if (resourceValue.getValue() == null) {
			NotificationUtil.error("ResourceRef cannot be null");
			return false;
		}

		if (companyValue.getValue() == null) {
			NotificationUtil.error("Company cannot be null!");
			return false;
		}

		if (ratioValue.getValue() == null) {
			NotificationUtil.error("Ratio cannot be null!");
			return false;
		}

		return true;
	}
	
	private String calculateCost() {
		String fee_s = "0";

		if (resourceCostValue.getValue() != null) {
			ContractCostVo cost = (ContractCostVo) resourceCostValue.getValue();
			BigDecimal amount_bd = new BigDecimal(0);
			if (cost.getEntity().getAmount().compareTo(new BigDecimal(0)) > 0) {
				amount_bd = cost.getEntity().getAmount();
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
			fee_s = amount_bd.toString();
		}

		return fee_s;
	}

	private String calculateFee() {
		String fee_s = "0";

		if (insuranceCostValue.getValue() != null) {
			String insuranceCost = insuranceCostValue.getValue();
			if(!NumberUtils.isFloatNumber(insuranceCost)){
				return "0";
			}
			BigDecimal amount_bd = new BigDecimal(insuranceCost);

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

	public void initNewInsurance(Contract contract) {
		this.contract = contract;

		resourceContainer.removeAllItems();
		resourceContainer.addAll(contractresourceService.findByContractWithoutInsurance(contract));

		initCostCombox();

		Item item = itemService.findById(ItemConstants.ITEM_INSURANCE_DRAFT);// new
																				// Item();
		// item.setId(ItemConstants.ITEM_INSURANCE_DRAFT);
		statusValue.setValue(item);
		statusValue.setEnabled(false);
		feeValue.setValue(calculateFee());
	}

	private void initCostCombox() {
		List<ContractCostVo> contractCostVoList = new ArrayList<ContractCostVo>();

		ItemGroup costTypeGroup = new ItemGroup();
		costTypeGroup.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);

		// 查询的是Comodity Cost
		List<ContractCost> contractCostList = contractCostService.findByContractAndCostTypeItemGroup(contract,
				costTypeGroup);
		if (!ObjectUtils.isEmpty(contractCostList)) {
			for (ContractCost tmp : contractCostList) {
				
				//如果为空不处理
				if (tmp.getDetail() == null || tmp.getDetail().isEmpty()) {
					continue;
				}

				contractCostVoList.add(new ContractCostVo(tmp));
			}
		}

		resourceCostContainer.removeAllItems();
		resourceCostContainer.addAll(contractCostVoList);
	}

	public void initEditData(Insurance insurance, Contract contract) {
		this.insurance = insurance;
		this.contract = contract;

		resourceContainer.removeAllItems();
		resourceContainer.addAll(contractresourceService.findByContract(contract));

		initCostCombox();

		insuranceRefValue.setValue(insurance.getInsuranceRef());
		resourceValue.setValue(insurance.getResource());
		issueDateValue.setValue(insurance.getIssueDate());
		companyValue.setValue(insurance.getCompany());
		resourceCostValue.setValue(new ContractCostVo(insurance.getInsuranceCost()));
		ratioValue.setValue(NumberUtils.bigDecimalToString(insurance.getRatio()));
		feeValue.setValue(NumberUtils.bigDecimalToString(insurance.getFee()));
		paymentDateValue.setValue(insurance.getPaymentDate());
		statusValue.setValue(insurance.getStatus());
	}

	// 提交后关闭
	public void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getInsuranceView().initDate(contract);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	// 在保存前一步调用
	private void createCostAndInvoiceByInsurance(Insurance insurance) {
		if (insurance.getId() != null) {
			// 不等于空说明为编辑
			return;
		}
		// 新增确认状态的Cost
		ContractCost contractCost = new ContractCost();
		contractCost.setContract(contract);
		contractCost.setContractresource(insurance.getResource());

		contractCost.setAmount(insurance.getFee());
		contractCost.setPayedAmount(new BigDecimal("0"));
		contractCost.setRequestedAmount(new BigDecimal("0"));
		contractCost.setCurrency(ItemEnum.getInstance().CURRENCY_USD.getItem());

		contractCost.setCreateBy(getCurrentUser());
		contractCost.setCreateTime(new Date());
		contractCost.setUpdateBy(getCurrentUser());
		contractCost.setUpdateTime(new Date());
		contractCost.setDate(new Date());

		// 确认状态
		contractCost.setStatus(ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem());
		contractCost.setCostType(ItemEnum.getInstance().OTHER_COST_TYPE_INSURANCE.getItem());
		contractCost.setCompany(insurance.getCompany());

		contractCost.setDetail(StringConstants.SYSTEM_GENERATED);
		contractCost.setPaymentTerm(ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getItem());
		contractCost.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem());
		contractCost.setCostStage(ItemEnum.getInstance().CONTRACT_COST_STAGE_OTHER.getItem());

		contractCost = contractCostService.save(contractCost);

		// 新增草稿状态下的Invoice

		List<ContractInvoiceDetail> contractInvoiceDetails = new ArrayList<>();
		ContractInvoiceDetail contractInvoiceDetail = new ContractInvoiceDetail();
		contractInvoiceDetail.setContractCost(contractCost);
		contractInvoiceDetail.setAmount(insurance.getFee());
		contractInvoiceDetail.setCurrency(ItemEnum.getInstance().CURRENCY_USD.getItem());
		contractInvoiceDetail.setPercentage(null);
		contractInvoiceDetails.add(contractInvoiceDetail);

		// 发票主项
		ContractInvoice contractInvoice = new ContractInvoice();

		contractInvoice.setCreateBy(getCurrentUser());
		contractInvoice.setCreateTime(new Date());
		contractInvoice.setUpdateBy(getCurrentUser());
		contractInvoice.setUpdateTime(new Date());
		contractInvoice.setCreateDate(new Date());

		contractInvoice.setCounterpartyId(insurance.getCompany());
		contractInvoice.setInvoiceType(ItemEnum.getInstance().INV_TYPE_COMMERCIAL_INVOICE.getItem());

		contractInvoice.setPercentage(new BigDecimal("100"));
		contractInvoice.setAmount(insurance.getFee());
		contractInvoice.setCurrency(ItemEnum.getInstance().CURRENCY_USD.getItem());

		// 草稿状态
		contractInvoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_DRAFT.getItem());
		contractInvoice.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem());
		contractInvoice.setDetail(StringConstants.SYSTEM_GENERATED);
		// 发票编号
		contractInvoice.setInvoiceRef(getInvoiceRef(contractInvoice, contractInvoiceDetails));

		contractInvoiceService.save(contractInvoice);

		// 发票明细
		contractInvoiceDetail.setContractInvoice(contractInvoice);
		contractInvoiceDetailService.save(contractInvoiceDetails);
	}

	private String getInvoiceRef(ContractInvoice contractInvoice, List<ContractInvoiceDetail> contractInvoiceDetails) {
		String invoiceRef = "";
		Contractresource resource = null;
		Contract contractTmp = null;
		if (!ObjectUtils.isEmpty(contractInvoiceDetails)) {
			for (ContractInvoiceDetail ciDetail : contractInvoiceDetails) {
				if (resource == null && ciDetail.getContractCost() != null) {
					resource = ciDetail.getContractCost().getContractresource();
				}

				if (contractTmp == null && ciDetail.getContractCost() != null) {
					contractTmp = ciDetail.getContractCost().getContract();
				}
			}
		}

		if (contractTmp == null)
			contractTmp = contract;

		invoiceRef = contractInvoiceService.findInvoiceRef(resource, contractTmp, contractInvoice);

		return invoiceRef;
	}
}
