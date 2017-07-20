package com.bpt.ui.view.physical.Contract.postcontract;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.MainDetail.AfterSelectPriceTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.SelectPriceTempleWindow;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

/*
 * 补录合同增加资源的窗口
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddPostContractResourceWindow extends Window{
	
	private ComboBox CommodityValue;
	private ComboBox BrandValue;
	private ComboBox unitValue;
	private TextField QuantityValue;
	private TextField TolerPlusValue;
	private TextField TolerMinusValue;
	private TextField PriceShortFormValue;
	private TextArea priceFormulaValue;
	private TextArea floorPriceDetailsValue;
	private ComboBox loadPortValue;
	private ComboBox dischargingPortValue;
	private ComboBox incotermsValue;
	private ComboBox settlementValue;
	private ComboBox priceUintValue;
	private ComboBox feSettlementValue;
	private ComboBox chemicalSettlementValue;
	private DateField laycanStartDateValue;
	private DateField laycanEndDateValue;
	private DateField latestShipmentDateValue;
	private DateField latestArrivalPeriodDateValue;
	private TextArea memoValue;
	private TextField CounterpartyResourceValue;
	private TextField ProvisionalQPRemarksValue;
	private TextField FinalQPRemarksValue;
	private ComboBox currencyValue;
	private CheckBox isFloorPriceValue;
	private TextField turntimeValue;
	private TextField demurrageRateValue;
	//private DateField latestLcDateValue;
	private TextArea latestLcDateDescValue;
	//private DateField latestCiqDateValue;
	private TextArea latestCiqDateDescValue;
	private Label CounterParty;
	
	private Button submit;
	private Button EdidCounterparty;

	private String resourceId;
	private Label ResourceRef;
	
	private EditPriceWindowForPostContract editPriceWindowForAmend;

	//private Label AllcateAmount;
	
	private Table provisionalPriceTable;
	private Table finalPriceTable;

	//private TextField AllcateAmountValue;

	private String ResourceOrBatch;

	private Contractresource resourceItem;
	private Contractresource counterpartyResource;
	
	private BeanItemContainer<ContractResourcePrice> provisionalPriceContainer;

	private BeanItemContainer<ContractResourcePrice> finalPriceContainer;

	
	@Autowired
	private PortService portService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private CommodityTypicalValueService commodityTypicalValueService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	@Autowired
	private ApplicationContext context; 

    @PostConstruct  
	public void init(){
		initUI();
		initEvent();
	}
	
	public void initUI(){
		setWidth("1200px");
        setCaption(StringConstants.ADD_COMMODITY);
		center();
		setModal(true);
		Panel panel =new Panel();
		setContent(panel);
		//主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		
		ResourceRef = new Label();
		mainLayout.addComponent(ResourceRef);
		ResourceOrBatch = "Resource Ref.:";
		ResourceRef.setValue(ResourceOrBatch);

		//信息布局
		GridLayout gridLayout =buildGrid();
		mainLayout.addComponent(gridLayout);
				
		//首款显示table
        Table provisionalPriceTablee =buildProvisionalTable();
        mainLayout.addComponent(provisionalPriceTablee);
        //首款选择按钮布局
        HorizontalLayout addProvisionalLayout=buildPersonalBtn();        
        mainLayout.addComponent(addProvisionalLayout);
        
        //尾款显示table
        Table finalPriceTablee=buildFinalPriceTable();
        mainLayout.addComponent(finalPriceTablee);
        //尾款选择按钮布局
        HorizontalLayout finalPriceBtnLayout=buildFinalPriceBtn();
        mainLayout.addComponent(finalPriceBtnLayout);
        		
		//提交按钮
		submit=new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}
	
	public Table buildProvisionalTable(){
	    provisionalPriceTable=new Table();
		provisionalPriceTable.addStyleName("erp-table erp-table-striped");
		provisionalPriceTable.setCaption("Provisional Price");
		provisionalPriceTable.setWidth("90%");
		provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);
		provisionalPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		provisionalPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
		provisionalPriceTable.setColumnHeader("uom", StringConstants.UOM);
		provisionalPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
		provisionalPriceTable.setColumnHeader("action", StringConstants.ACTION);
		provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() != null)
					return new Label(elementData.getUomType().getName());
				else
					return new Label();
			}
		});

		provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				editButton.addClickListener(e -> {
					editPriceWindowForAmend = new EditPriceWindowForPostContract(context);
					editPriceWindowForAmend.initValue(elementData,AddPostContractResourceWindow.this.resourceItem);
					editPriceWindowForAmend.setWidth("1500px");
				UI.getCurrent().addWindow(editPriceWindowForAmend);
			});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
                // 首款价table的delete按钮
				Button deleteButton = new Button("Delete");
				deleteButton.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteProvisionalPriceMessageBox(elementData));
				});

				deleteButton.setStyleName("link");
				operationLayout.addComponents(deleteButton);
				return operationLayout;
			}
		});
		provisionalPriceTable.setPageLength(provisionalPriceContainer.getItemIds().size());
		provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");
		return provisionalPriceTable;
		
	}
	
	
	public HorizontalLayout buildPersonalBtn(){
		HorizontalLayout btnLayout=new HorizontalLayout();
		btnLayout.setSpacing(true);
		Button addProvisional = new Button("Add New Component");
		addProvisional.addStyleName("erp-btn erp-secondary erp-mb-15");
		btnLayout.addComponent(addProvisional);
		addProvisional.addClickListener(e -> {
			editPriceWindowForAmend = new EditPriceWindowForPostContract(context);
			Item priceType = itemService.findById(ItemConstants.ITEM_PROVISIONAL_PRICE);
			editPriceWindowForAmend.initNewValue(priceType, resourceItem);
			editPriceWindowForAmend.setWidth("1500");
			UI.getCurrent().addWindow(editPriceWindowForAmend);
		});
		
		Button selectProvisional = new Button("Select Price Temple");
		selectProvisional.addStyleName("erp-btn erp-dark erp-mb-15");
		selectProvisional.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(selectProvisional);
		selectProvisional.addClickListener(e -> {
			AfterSelectPriceTemplate prvAfter = new AfterSelectPriceTemplate() {
				@Override
				public void afterSelected(List<ContractResourcePrice> contractResourcePrices) {
					resourceItem.addContractResourcePrice(contractResourcePrices);
					provisionalPriceContainer.addAll(contractResourcePrices);
					provisionalPriceTable.setPageLength(provisionalPriceContainer.size());
				}
			};
			Item priceType = itemService.findById(49);
			SelectPriceTempleWindow window = context.getBean(SelectPriceTempleWindow.class, priceType, resourceItem,
					prvAfter);
			UI.getCurrent().addWindow(window);
		});
		return btnLayout;
		
	}
	
	
	public Table buildFinalPriceTable(){
	    finalPriceTable= new Table();
		finalPriceTable.addStyleName("erp-table erp-table-striped");
		finalPriceTable.setCaption("Final Price");
		finalPriceTable.setWidth("90%");
		finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		finalPriceTable.setContainerDataSource(finalPriceContainer);
		finalPriceTable.setColumnHeader("componentName", "Component Name");
		finalPriceTable.setColumnHeader("componentDetail", "Detail");
		finalPriceTable.setColumnHeader("uom", "UOM");
		finalPriceTable.setColumnHeader("precision", "Precision");
		finalPriceTable.setColumnHeader("action", "Action");

		finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() != null)
					return new Label(elementData.getUomType().getName());
				else
					return new Label();
			}
		});

		finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				editButton.addClickListener(e -> {
					editPriceWindowForAmend = new EditPriceWindowForPostContract(context);
					editPriceWindowForAmend.initValue(elementData, resourceItem);
					editPriceWindowForAmend.setWidth("1500px");
					UI.getCurrent().addWindow(editPriceWindowForAmend);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				 // 尾款价table的delete按钮
				Button deleteButton = new Button("Delete");
				deleteButton.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteFinalPriceMessageBox(elementData));
				});

				deleteButton.setStyleName("link");
				operationLayout.addComponents(deleteButton);
				return operationLayout;
			}
		});
		finalPriceTable.setPageLength(finalPriceContainer.getItemIds().size());
		finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");
	   return finalPriceTable;		
	}
	
	
	
	public HorizontalLayout buildFinalPriceBtn(){
		HorizontalLayout finalBtnLayout = new HorizontalLayout();
		finalBtnLayout.setSpacing(true);

		Button addFinal = new Button("Add New Component");
		addFinal.addStyleName("erp-btn erp-secondary erp-mb-15");
		finalBtnLayout.addComponent(addFinal);
		addFinal.addClickListener(e -> {
			editPriceWindowForAmend = new EditPriceWindowForPostContract(context);
			editPriceWindowForAmend.setWidth("1500px");
			Item priceType = itemService.findById(ItemConstants.ITEM_FINAL_PRICE);
			editPriceWindowForAmend.initNewValue(priceType, resourceItem);
			UI.getCurrent().addWindow(editPriceWindowForAmend);
		});

		Button selectFinal = new Button("Select Price Temple");
		selectFinal.addStyleName("erp-btn erp-dark erp-mb-15");
		finalBtnLayout.addComponent(selectFinal);

		selectFinal.addClickListener(e -> {
			AfterSelectPriceTemplate prvAfter = new AfterSelectPriceTemplate() {
				@Override
				public void afterSelected(List<ContractResourcePrice> contractResourcePrices) {
					resourceItem.addContractResourcePrice(contractResourcePrices);
					finalPriceContainer.addAll(contractResourcePrices);
					finalPriceTable.setPageLength(finalPriceContainer.size());
				}
			};
			Item priceType = itemService.findById(50);
			SelectPriceTempleWindow window = context.getBean(SelectPriceTempleWindow.class, priceType, resourceItem,
					prvAfter);
			UI.getCurrent().addWindow(window);
		});
		return finalBtnLayout;

	}
	
	public MessageBox buildDeleteFinalPriceMessageBox(ContractResourcePrice elementData){
		// 尾款价消息删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			deleteFinalPrice(elementData);
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
	}
	public void deleteFinalPrice(ContractResourcePrice elementData){
		finalPriceContainer.removeItem(elementData);
		resourceItem.clearContractResourcePrice();
		resourceItem.addContractResourcePrice(provisionalPriceContainer.getItemIds());
		resourceItem.addContractResourcePrice(finalPriceContainer.getItemIds());
	}
	public MessageBox buildDeleteProvisionalPriceMessageBox(ContractResourcePrice elementData){
		// 首款价消息删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			deleteProvisionalPrice(elementData);
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
	}
	public void deleteProvisionalPrice(ContractResourcePrice elementData){
		provisionalPriceContainer.removeItem(elementData);
		resourceItem.clearContractResourcePrice();
		resourceItem.addContractResourcePrice(provisionalPriceContainer.getItemIds());
		resourceItem.addContractResourcePrice(finalPriceContainer.getItemIds());
	}

	
	public void initEvent(){
		submit.addClickListener(e->{
			submit.setEnabled(false);

			try {
				demurrageRateValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				demurrageRateValue.setValidationVisible(true);
				submit.setEnabled(true);
				return;
			}

			String msg = checkDate();
			if (!StringUtils.isTrimEmpty(msg)) {
				NotificationUtil.show(msg);
				submit.setEnabled(true);
				return;
			}
			
			if (laycanStartDateValue.getValue() == null && latestShipmentDateValue.getValue() == null
					&& latestArrivalPeriodDateValue.getValue() == null) {
				NotificationUtil.error("Laycan Dates, Latest Shipment Date, Lastest Arrival Date must have at least one set.");
				return;
			}

			if (laycanStartDateValue.getValue() != null && laycanEndDateValue.getValue() == null) {
				NotificationUtil.error("Laycan End Date can not be null.");
				return;
			}
			
			if(incotermsValue.getValue() == null){
				NotificationUtil.show("Incoterms can not be null.");
				return;
			}
			save();
/*
			if (resourceItem.getContract().getRoleId().getId() != 1) {
				if (contractresourceService.findByResourceRef(CounterpartyResourceValue.getValue()) != null) {
					if (AllcateAmountValue.getValue().equals("")) {
						NotificationUtil.show("Allocate Amount can not be null.");
					} else {
						Double allocateValue = new Double(AllcateAmountValue.getValue());
						if (allocateValue < 0) {
							NotificationUtil.show("Allocate Amount Cannot Less Than 0");
							return;
						} else {
							Double amount = new Double(
									QuantityValue.getValue() == null ? "0" : QuantityValue.getValue());
							if (allocateValue > amount) {
								NotificationUtil.show("Allocate Amount Cannot Greater Than Batch Amount");
								return;
							} else if (allocateValue < amount) {
								NotificationUtil.show(
										"Allocate Amount Less Than Batch Amount, Balance Amount will create a new Batch");
								QuantityValue.setValue(AllcateAmountValue.getValue());
								save();
							} else {
								save();
							}
						}
					}

				} else {
					save();
				}
			} else {
				save();
			}*/
		});
		
		CommodityValue.addValueChangeListener(e -> {
			List<Commodity> CommodityValueList = commodityService.findByGroupId((Item) CommodityValue.getValue());
			BeanItemContainer<Commodity> CommodityValueContainer = new BeanItemContainer<Commodity>(Commodity.class);
			CommodityValueContainer.addAll(CommodityValueList);
			BrandValue.setContainerDataSource(CommodityValueContainer);
			BrandValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			BrandValue.setItemCaptionPropertyId("name");

			try {
				CommodityValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				CommodityValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		
		BrandValue.addValueChangeListener(e -> {
			try {
				BrandValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				BrandValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		EdidCounterparty.addClickListener(e -> {
			if (BrandValue.getValue() == null) {
				NotificationUtil.errorrYellowCenter("Please select a commodity and a brand!");
				return;
			}
			SelectCommodityWindow window =context.getBean(SelectCommodityWindow.class);

			window.setWidth("1000px");
			UI.getCurrent().addWindow(window);
			window.inint((com.bpt.entity.Commodity) BrandValue.getValue());
			window.setTextField(CounterpartyResourceValue);
		});

		/*AllcateAmountValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Quantity is a Double and has 1-3 decimal places."));

		AllcateAmountValue.addValueChangeListener(e -> {
			try {
				String str = AllcateAmountValue.getValue();
				String newStr = AllcateAmountValue.getValue().trim().replaceAll(",", "");
				
				if(!str.equals(newStr)){
					AllcateAmountValue.setValue(newStr);
					return;
				}
				AllcateAmountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				AllcateAmountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});*/

		QuantityValue.addValueChangeListener(e -> {
			try {
				String str = QuantityValue.getValue();
				String newStr = QuantityValue.getValue().trim().replaceAll(",", "");
				
				if(!str.equals(newStr)){
					QuantityValue.setValue(newStr);
					return;
				}
				
				QuantityValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				QuantityValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		TolerPlusValue.addValueChangeListener(e -> {
			try {
				String str = TolerPlusValue.getValue();
				String newStr = TolerPlusValue.getValue().trim().replaceAll(",", "");
				
				if(!str.equals(newStr)){
					TolerPlusValue.setValue(newStr);
					return;
				}
				TolerPlusValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				TolerPlusValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		TolerMinusValue.addValueChangeListener(e -> {
			try {
				String str = TolerMinusValue.getValue();
				String newStr = TolerMinusValue.getValue().trim().replaceAll(",", "");
				
				if(!str.equals(newStr)){
					TolerMinusValue.setValue(newStr);
					return;
				}
				TolerMinusValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				TolerMinusValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		unitValue.addValueChangeListener(e -> {
			try {
				unitValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				unitValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		currencyValue.addValueChangeListener(e -> {
			try {
				currencyValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				currencyValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		PriceShortFormValue.addValueChangeListener(e -> {
			try {
				PriceShortFormValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				PriceShortFormValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		priceFormulaValue.addValueChangeListener(e -> {
			try {
				priceFormulaValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				priceFormulaValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		laycanStartDateValue.addValueChangeListener(e -> {
			if (laycanStartDateValue.getValue() != null) {
				if (laycanEndDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(laycanEndDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan Start Date must be less than Laycan End Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}else {
					Calendar c = Calendar.getInstance();
					c.setTime(laycanStartDateValue.getValue());
					c.set(Calendar.DAY_OF_YEAR, c.get(Calendar.DAY_OF_YEAR) + 9);
					laycanEndDateValue.setValue(c.getTime());
				}

				if (latestShipmentDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(latestShipmentDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan Start Date must be less than Latest shipment Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}

				if (latestArrivalPeriodDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan Start Date must be less than Latest Arrival Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}
			}
		});

		laycanEndDateValue.addValueChangeListener(e -> {
			if (laycanEndDateValue.getValue() != null) {
				if (laycanStartDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(laycanEndDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan End Date must be greater than Laycan Start Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}

				if (latestShipmentDateValue.getValue() != null) {
					if (laycanEndDateValue.getValue().compareTo(latestShipmentDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan End Date must be less than Latest shipment Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}

				if (latestArrivalPeriodDateValue.getValue() != null) {
					if (laycanEndDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan End Date must be less than Latest Arrival Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}
			}

		});

		loadPortValue.addValueChangeListener(e -> {
			try {
				loadPortValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				loadPortValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		dischargingPortValue.addValueChangeListener(e -> {
			try {
				dischargingPortValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				dischargingPortValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		settlementValue.addValueChangeListener(e -> {
			try {
				settlementValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				settlementValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		priceUintValue.addValueChangeListener(e -> {
			try {
				priceUintValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				priceUintValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		ProvisionalQPRemarksValue.addValueChangeListener(e -> {
			try {
				ProvisionalQPRemarksValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ProvisionalQPRemarksValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		FinalQPRemarksValue.addValueChangeListener(e -> {
			try {
				FinalQPRemarksValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				FinalQPRemarksValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		demurrageRateValue.addValueChangeListener(e -> {
			try {
				demurrageRateValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				demurrageRateValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		latestShipmentDateValue.addValueChangeListener(e -> {
			if (latestShipmentDateValue.getValue() != null) {
				if (laycanStartDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(latestShipmentDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Shipment Date must be greater than Laycan Start Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}

				if (laycanEndDateValue.getValue() != null) {
					if (laycanEndDateValue.getValue().compareTo(latestShipmentDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Shipment Date must be greater than Laycan End Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}

				if (latestArrivalPeriodDateValue.getValue() != null) {
					if (latestShipmentDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Shipment Date must be less than Latest Arrival Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}
			}

		});

		latestArrivalPeriodDateValue.addValueChangeListener(e -> {
			if (latestArrivalPeriodDateValue.getValue() != null) {
				if (laycanStartDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Arrival Date must be greater than Laycan Start Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}

				if (laycanEndDateValue.getValue() != null) {
					if (laycanEndDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Arrival Date must be greater than Laycan End Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}

				if (latestShipmentDateValue.getValue() != null) {
					if (latestShipmentDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Arrival Date must be greater than Latest Shipment Date.");
						submit.setEnabled(false);
						return;
					}else{
						submit.setEnabled(true);
					}
				}
			}

		});

	}
	
	public void save(){
			if (CommodityValue.getValue() == null || CommodityValue.getValue().equals("")) {
				NotificationUtil.error("Commodity cannot be null");
				return;
			}
			if (BrandValue.getValue() == null || BrandValue.getValue().equals("")) {
				NotificationUtil.error("Brand cannot be null");
				return;
			}
			if (QuantityValue.getValue() == null || QuantityValue.getValue().equals("")) {
				NotificationUtil.error("Quantity cannot be null");
				return;
			}
			if (unitValue.getValue() == null || unitValue.getValue().equals("")) {
				NotificationUtil.error("Unit cannot be null");
				return;
			}
			if (currencyValue.getValue() == null || currencyValue.getValue().equals("")) {
				NotificationUtil.error("Currency cannot be null");
				return;
			}
			if (loadPortValue.getValue() == null || loadPortValue.getValue().equals("")) {
				NotificationUtil.error("Load Port cannot be null");
				return;
			}
			if (dischargingPortValue.getValue() == null || dischargingPortValue.getValue().equals("")) {
				NotificationUtil.error("Discharging Port cannot be null");
				return;
			}
			if (settlementValue.getValue() == null) {
				NotificationUtil.error("Settlement cannot be null");
				return;
			}

			if (priceUintValue.getValue() == null) {
				NotificationUtil.error("Uint Settlement cannot be null");
				return;
			}

			resourceItem.setCommodity((Commodity) BrandValue.getValue());
			resourceItem.setQuantity(NumberUtils.toBigDecimal(QuantityValue.getValue()));
			resourceItem.setBalQty(NumberUtils.toBigDecimal(QuantityValue.getValue()));
			resourceItem.setTolerancePlus(NumberUtils.toBigDecimal(TolerPlusValue.getValue()));
			resourceItem
			.setToleranceMinus(NumberUtils.toBigDecimal(TolerMinusValue.getValue()));
			resourceItem.setResourceRef(resourceId);
			resourceItem.setCurrency((Item) currencyValue.getValue());
			resourceItem.setUint((Item) unitValue.getValue());
			resourceItem.setCounterpartyResource(
					contractresourceService.findByResourceRef(CounterpartyResourceValue.getValue()));

			if (PriceShortFormValue.getValue() == null || PriceShortFormValue.getValue().equals(""))
				resourceItem.setPriceDetail(null);
			else
				resourceItem.setPriceDetail(PriceShortFormValue.getValue());

			if (priceFormulaValue.getValue() == null || priceFormulaValue.getValue().equals(""))
				resourceItem.setPriceFormula(null);
			else
				resourceItem.setPriceFormula(priceFormulaValue.getValue());

			if (incotermsValue.getValue() == null)
				resourceItem.setIncoterms(null);
			else
				resourceItem.setIncoterms((Item) incotermsValue.getValue());

			if (loadPortValue.getValue() == null)
				resourceItem.setLoadPort(null);
			else
				resourceItem.setLoadPort((Port) loadPortValue.getValue());

			if (priceUintValue.getValue() == null)
				resourceItem.setPriceUint(null);
			else
				resourceItem.setPriceUint((Item) priceUintValue.getValue());

			if (dischargingPortValue.getValue() == null)
				resourceItem.setDischargingPort(null);
			else
				resourceItem.setDischargingPort((Port) dischargingPortValue.getValue());

			resourceItem.setLaycanStartDate(laycanStartDateValue.getValue());
			resourceItem.setLaycanEndDate(laycanEndDateValue.getValue());
			resourceItem.setLatestShipmentDate(latestShipmentDateValue.getValue());
			resourceItem.setLatestArrivalPeriodDate(latestArrivalPeriodDateValue.getValue());

			if (memoValue.getValue() == null || memoValue.getValue().equals(""))
				resourceItem.setMemo(null);
			else
				resourceItem.setMemo(memoValue.getValue());

			if (settlementValue.getValue() == null)
				resourceItem.setSettlement(null);
			else
				resourceItem.setSettlement((Item) settlementValue.getValue());

			if (feSettlementValue.getValue() == null)
				resourceItem.setFeSettlement(null);
			else
				resourceItem.setFeSettlement((Item) feSettlementValue.getValue());

			if (chemicalSettlementValue.getValue() == null)
				resourceItem.setChemicalSettlement(null);
			else
				resourceItem.setChemicalSettlement((Item) chemicalSettlementValue.getValue());

			resourceItem.setIsFloorPrice(isFloorPriceValue.getValue());

			if (floorPriceDetailsValue.getValue().equals(""))
				resourceItem.setFloorPriceDetails(null);
			else
				resourceItem.setFloorPriceDetails(floorPriceDetailsValue.getValue());

			if (ProvisionalQPRemarksValue.getValue().equals(""))
				resourceItem.setProvisionalQPRemarks(null);
			else
				resourceItem.setProvisionalQPRemarks(ProvisionalQPRemarksValue.getValue());

			if (FinalQPRemarksValue.getValue().equals(""))
				resourceItem.setFinalQPRemarks(null);
			else
				resourceItem.setFinalQPRemarks(FinalQPRemarksValue.getValue());

			resourceItem.setTurntime(turntimeValue.getValue());

			//resourceItem.setLatestLcDate(latestLcDateValue.getValue());
			resourceItem.setLatestLcDateDesc(latestLcDateDescValue.getValue());
			//resourceItem.setLatestCiqDate(latestCiqDateValue.getValue());
			resourceItem.setLatestCiqDateDesc(latestCiqDateDescValue.getValue());


			if (!StringUtils.isTrimEmpty(demurrageRateValue.getValue()))
				resourceItem.setDemurrageRate(demurrageRateValue.getValue());

			if (resourceItem.getId() == null) {

				resourceItem = contractresourceService.save(resourceItem);

				List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService
						.findByCommodity(resourceItem.getCommodity());

			//	boolean water = false;
				BigDecimal waterValue = new BigDecimal(0);

				for (CommodityTypicalValue typicalValue : typicalValueList) {
					ResourceComponent resourcecomponent = new ResourceComponent();
					resourcecomponent.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);
					ContractShipmentEvent contractShipEvent = contractShipmentEventService
							.findByContractAndEventId(resourceItem.getContract(), contractEvent);
					resourcecomponent.setEvent(contractShipEvent);
					resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
					resourcecomponent.setValue(NumberUtils.toBigDecimal(typicalValue.getStandardValue()));
					resourcecomponent.setComponentName("Contract Value");
					resourceComponentService.save(resourcecomponent);
					if (typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_Moisture) {
					//	water = true;
						waterValue = NumberUtils.toBigDecimal(typicalValue.getStandardValue());
					}
				}

				if (((Item) unitValue.getValue()).getName().equals("DMT")) {
					ResourceComponent resourcecomponentDMT = new ResourceComponent();
					resourcecomponentDMT.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);
					ContractShipmentEvent contractShipEvent = contractShipmentEventService
							.findByContractAndEventId(resourceItem.getContract(), contractEvent);
					PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
					PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
					resourcecomponentDMT.setEvent(contractShipEvent);
					resourcecomponentDMT.setPriceComponent(DMT);
					
					BigDecimal DMTValue = resourceItem.getQuantity();
					resourcecomponentDMT.setValue(DMTValue);
					
					BigDecimal maxValue = new BigDecimal(100).add(resourceItem.getTolerancePlus())
							.multiply(DMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					resourcecomponentDMT.setMaxValue(maxValue);
					
					BigDecimal minValue = new BigDecimal(100).subtract(resourceItem.getToleranceMinus())
							.multiply(DMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					resourcecomponentDMT.setMinValue(minValue);
					
					resourcecomponentDMT.setComponentName("Contract Value");
					resourceComponentService.save(resourcecomponentDMT);

					BigDecimal dry = new BigDecimal(100).subtract(waterValue);
					
					BigDecimal WMTValue = DMTValue.multiply(new BigDecimal(100))
							.divide(dry, 5, BigDecimal.ROUND_HALF_UP);
					
					ResourceComponent resourcecomponentWMT = new ResourceComponent();
					resourcecomponentWMT.setContractresource(resourceItem);
					resourcecomponentWMT.setEvent(contractShipEvent);
					resourcecomponentWMT.setPriceComponent(WMT);
					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setComponentName("Contract Value");
					
					maxValue = new BigDecimal(100).add(resourceItem.getTolerancePlus())
							.multiply(WMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					resourcecomponentWMT.setMaxValue(maxValue);
					
					minValue = new BigDecimal(100).subtract(resourceItem.getToleranceMinus())
							.multiply(WMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					resourcecomponentWMT.setMinValue(minValue);
					
					resourceComponentService.save(resourcecomponentWMT);

				} else if (((Item) unitValue.getValue()).getName().equals("WMT")) {
					ResourceComponent resourcecomponentDMT = new ResourceComponent();
					resourcecomponentDMT.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);
					ContractShipmentEvent contractShipEvent = contractShipmentEventService
							.findByContractAndEventId(resourceItem.getContract(), contractEvent);
					PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
					PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
					resourcecomponentDMT.setEvent(contractShipEvent);
					resourcecomponentDMT.setPriceComponent(DMT);
					
					BigDecimal dry = new BigDecimal(100).subtract(waterValue);
					
					BigDecimal WMTValue = resourceItem.getQuantity();
					
					BigDecimal DMTValue = WMTValue.multiply(dry)
							.divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setComponentName("Contract Value");
					
					BigDecimal maxValue = new BigDecimal(100).add(resourceItem.getTolerancePlus())
							.multiply(DMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					resourcecomponentDMT.setMaxValue(maxValue);
					
					BigDecimal minValue = new BigDecimal(100).subtract(resourceItem.getToleranceMinus())
							.multiply(DMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					resourcecomponentDMT.setMinValue(minValue);
					
					resourceComponentService.save(resourcecomponentDMT);

					ResourceComponent resourcecomponentWMT = new ResourceComponent();
					resourcecomponentWMT.setContractresource(resourceItem);
					resourcecomponentWMT.setEvent(contractShipEvent);
					resourcecomponentWMT.setPriceComponent(WMT);
					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setComponentName("Contract Value");
					
					maxValue = new BigDecimal(100).add(resourceItem.getTolerancePlus())
							.multiply(WMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					resourcecomponentWMT.setMaxValue(maxValue);
					
					minValue = new BigDecimal(100).subtract(resourceItem.getToleranceMinus())
							.multiply(WMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
					resourcecomponentWMT.setMinValue(minValue);
					resourceComponentService.save(resourcecomponentWMT);
				}

			} else {

				resourcePriceQPService.deleteByContractresource(resourceItem);
				contractresourcePriceService.deleteByContractResource(resourceItem);

				// 
				resourceItem = contractresourceService.save(resourceItem);
				Item contractEvent = new Item();
				contractEvent.setId(ItemConstants.ITEM_CONTRACT);
				ContractShipmentEvent contractShipEvent = contractShipmentEventService
						.findByContractAndEventId(resourceItem.getContract(), contractEvent);

				List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService
						.findByCommodity(resourceItem.getCommodity());

				for (CommodityTypicalValue typicalValue : typicalValueList) {
					ResourceComponent resourcecomponent = new ResourceComponent();
					resourcecomponent.setContractresource(resourceItem);
					resourcecomponent.setEvent(contractShipEvent);
					resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
					resourcecomponent.setValue(NumberUtils.toBigDecimal(typicalValue.getStandardValue()));
					resourcecomponent.setComponentName("Contract Value");

					ResourceComponent resourcecomponentTypical = resourceComponentService
							.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent,
									typicalValue.getPriceComponent());
					if (resourcecomponentTypical == null) {
						resourceComponentService.save(resourcecomponent);
					} else {
						break;
					}
				}

				PriceIndex WATER = priceComponentService.findById(ItemConstants.PRICE_INDEX_Moisture);

				ResourceComponent resourcecomponentWater = resourceComponentService
						.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, WATER);

				PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
				PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);

				if (resourcecomponentWater != null) {

					BigDecimal waterValue = resourcecomponentWater.getValue();

					ResourceComponent resourcecomponentDMT = resourceComponentService
							.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, DMT);
					if (resourcecomponentDMT == null) {
						resourcecomponentDMT = new ResourceComponent();
						resourcecomponentDMT.setContractresource(resourceItem);
						resourcecomponentDMT.setEvent(contractShipEvent);
						resourcecomponentDMT.setPriceComponent(DMT);
					}

					ResourceComponent resourcecomponentWMT = resourceComponentService
							.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, WMT);
					if (resourcecomponentWMT == null) {
						resourcecomponentWMT = new ResourceComponent();
						resourcecomponentWMT.setContractresource(resourceItem);
						resourcecomponentWMT.setEvent(contractShipEvent);
						resourcecomponentWMT.setPriceComponent(WMT);
					}

					BigDecimal dry = new BigDecimal(100).subtract(waterValue);
					
					if (((Item) unitValue.getValue()).getName().equals("DMT")) {

						BigDecimal DMTValue = resourceItem.getQuantity();
						resourcecomponentDMT.setValue(DMTValue);
						
						BigDecimal maxValue = new BigDecimal(100).add(resourceItem.getTolerancePlus())
								.multiply(DMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						resourcecomponentDMT.setMaxValue(maxValue);
						
						BigDecimal minValue = new BigDecimal(100).subtract(resourceItem.getToleranceMinus())
								.multiply(DMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						resourcecomponentDMT.setMinValue(minValue);
						
						resourceComponentService.save(resourcecomponentDMT);
						
						BigDecimal WMTValue = DMTValue.multiply(new BigDecimal(100))
								.divide(dry, 5, BigDecimal.ROUND_HALF_UP);;

						resourcecomponentWMT.setValue(WMTValue);
						
						maxValue = new BigDecimal(100).add(resourceItem.getTolerancePlus())
								.multiply(WMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						resourcecomponentWMT.setMaxValue(maxValue);
						
						minValue = new BigDecimal(100).subtract(resourceItem.getToleranceMinus())
								.multiply(WMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						resourcecomponentWMT.setMinValue(minValue);
						
						resourceComponentService.save(resourcecomponentWMT);

					} else if (((Item) unitValue.getValue()).getName().equals("WMT")) {

						BigDecimal WMTValue = resourceItem.getQuantity();
						
						BigDecimal DMTValue = WMTValue.multiply(dry)
								.divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						
						resourcecomponentDMT.setValue(DMTValue);
						
						BigDecimal maxValue = new BigDecimal(100).add(resourceItem.getTolerancePlus())
								.multiply(DMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						resourcecomponentDMT.setMaxValue(maxValue);
						
						BigDecimal minValue = new BigDecimal(100).subtract(resourceItem.getToleranceMinus())
								.multiply(DMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						resourcecomponentDMT.setMinValue(minValue);
						
						resourceComponentService.save(resourcecomponentDMT);

						resourcecomponentWMT.setValue(WMTValue);
						
						maxValue = new BigDecimal(100).add(resourceItem.getTolerancePlus())
								.multiply(WMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						resourcecomponentWMT.setMaxValue(maxValue);
						
						minValue = new BigDecimal(100).subtract(resourceItem.getToleranceMinus())
								.multiply(WMTValue).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
						resourcecomponentWMT.setMinValue(minValue);
						resourceComponentService.save(resourcecomponentWMT);
					}
				}
			}

			for (ContractResourcePrice provisionalPriceItem : provisionalPriceContainer.getItemIds()) {
				provisionalPriceItem.setContractResource(resourceItem);
				ContractResourcePrice priceItem = contractresourcePriceService.save(provisionalPriceItem);

				for (ResourcePriceQp resourcePriceQp : provisionalPriceItem.getResourcePriceQps()) {
					resourcePriceQp.setContractResourcePrice(priceItem);
					resourcePriceQPService.save(resourcePriceQp);
				}
			}

			for (ContractResourcePrice finalPriceItem : finalPriceContainer.getItemIds()) {
				finalPriceItem.setContractResource(resourceItem);

				ContractResourcePrice priceItem = contractresourcePriceService.save(finalPriceItem);

				for (ResourcePriceQp resourcePriceQp : finalPriceItem.getResourcePriceQps()) {
					resourcePriceQp.setContractResourcePrice(priceItem);
					resourcePriceQPService.save(resourcePriceQp);
				}
			}

			refreshCounterPartyResourceBal(resourceItem);
			
			int flag = 1;
			if (resourceItem.getCounterpartyResource() != null) {
				refreshCounterPartyResourceBal(resourceItem.getCounterpartyResource());
			}
			if(flag == 1){
				if (counterpartyResource != null) {
					refreshCounterPartyResourceBal(counterpartyResource);
				}

				commitAfter();
			}
			
	}
	
	public void commitAfter() {
		close();
		PostContractDetailView view = (PostContractDetailView) UI.getCurrent().getNavigator().getCurrentView();
		view.refreshCommodity();
	}

	
	public int refreshCounterPartyResourceBal(Contractresource resource) {
		BigDecimal useAmount = contractresourceService.findCounterPartyAmnout(resource);
		if (useAmount != null) {
			resource.setBalQty(resource.getQuantity().subtract(useAmount));
		} else {
			resource.setBalQty(resource.getQuantity());
		}
		contractresourceService.save(resource);
		if(resource.getBalQty().compareTo(new BigDecimal(0)) < 0){
			NotificationUtil.error("The Quantity cannot be greater than the Bal Qty");
			return 0;
		}
		contractresourceService.save(resource);
		return 1;
	}

	

	public void initNewData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		resourceId = resourceItem.getContract().getContractId();
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			//AllcateAmount.setVisible(false);
			//AllcateAmountValue.setVisible(false);
		} else {

			ResourceOrBatch = "Batch Ref.: ";
		}

		TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());
		//ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());
		//provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

		BrandValue.addValueChangeListener(e -> {
			if (BrandValue.getValue() != null) {
				resourceId = contractresourceService.findResourceRef(resourceItem.getContract(),
						(Commodity) BrandValue.getValue());
				ResourceRef.setValue(ResourceOrBatch + resourceId);
			}
		});
	}
	
	public void initData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		resourceId = resourceItem.getResourceRef();
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			//AllcateAmount.setVisible(false);
			//AllcateAmountValue.setVisible(false);
		}

		if (resourceItem.getCommodity() != null)
			CommodityValue.setValue(resourceItem.getCommodity().getGroup());
		if (resourceItem.getResourceRef() != null) {
			ResourceRef.setValue(ResourceOrBatch + resourceItem.getResourceRef());
		} else {
			ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());
		}
		BrandValue.setValue(resourceItem.getCommodity());
		QuantityValue.setValue(resourceItem.getQuantity().toString());
		if (resourceItem.getTolerancePlus() != null)
			TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		if (resourceItem.getToleranceMinus() != null)
			TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());

		if (resourceItem.getPriceDetail() != null && !resourceItem.getPriceDetail().equals(""))
			PriceShortFormValue.setValue(resourceItem.getPriceDetail());

		if (resourceItem.getPriceFormula() != null && !resourceItem.getPriceFormula().equals(""))
			priceFormulaValue.setValue(resourceItem.getPriceFormula());

		currencyValue.setValue(resourceItem.getCurrency());
		unitValue.setValue(resourceItem.getUint());
		incotermsValue.setValue(resourceItem.getIncoterms());
		loadPortValue.setValue(resourceItem.getLoadPort());
		priceUintValue.setValue(resourceItem.getPriceUint());
		// loadStartDateValue.setValue(resourceItem.getLoadDateStart());
		// loadEndDateValue.setValue(resourceItem.getLoadDateEnd());
		dischargingPortValue.setValue(resourceItem.getDischargingPort());
		// dischargeEndDateValue.setValue(resourceItem.getUnloadDateEnd());
		laycanStartDateValue.setValue(resourceItem.getLaycanStartDate());
		laycanEndDateValue.setValue(resourceItem.getLaycanEndDate());
		latestShipmentDateValue.setValue(resourceItem.getLatestShipmentDate());
		latestArrivalPeriodDateValue.setValue(resourceItem.getLatestArrivalPeriodDate());
		settlementValue.setValue(resourceItem.getSettlement());
		feSettlementValue.setValue(resourceItem.getFeSettlement());
		chemicalSettlementValue.setValue(resourceItem.getChemicalSettlement());
		isFloorPriceValue.setValue(resourceItem.getIsFloorPrice());
		if (resourceItem.getFloorPriceDetails() != null && !resourceItem.getFloorPriceDetails().equals(""))
			floorPriceDetailsValue.setValue(resourceItem.getFloorPriceDetails());

		if(resourceItem.getTurntime()!=null)
			turntimeValue.setValue(resourceItem.getTurntime());

		if (resourceItem.getDemurrageRate() != null)
			demurrageRateValue.setValue(resourceItem.getDemurrageRate().toString());

		if (resourceItem.getCounterpartyResource() != null) {
			CounterpartyResourceValue.setValue(resourceItem.getCounterpartyResource().getResourceRef());
			//AllcateAmountValue.setValue(NumberUtils.doubleToString(resourceItem.getQuantity()));
		}
		counterpartyResource = resourceItem.getCounterpartyResource();

		BrandValue.addValueChangeListener(e -> {
			if (BrandValue.getValue() != null) {
				resourceId = contractresourceService.findResourceRef(resourceItem.getContract(),
						(Commodity) BrandValue.getValue());
				ResourceRef.setValue(ResourceOrBatch + resourceId);
			}
		});

		// 2017-02-12 BE-63
		if (resourceItem.getProvisionalQPRemarks() != null && !resourceItem.getProvisionalQPRemarks().equals(""))
			ProvisionalQPRemarksValue.setValue(resourceItem.getProvisionalQPRemarks());
		if (resourceItem.getFinalQPRemarks() != null && !resourceItem.getFinalQPRemarks().equals(""))
			FinalQPRemarksValue.setValue(resourceItem.getFinalQPRemarks());

		if (resourceItem.getMemo() == null || resourceItem.getMemo().equals(""))
			memoValue.clear();
		else
			memoValue.setValue(resourceItem.getMemo());

		//latestLcDateValue.setValue(resourceItem.getLatestLcDate());
		if (resourceItem.getLatestLcDateDesc() != null)
			latestLcDateDescValue.setValue(resourceItem.getLatestLcDateDesc());
		//latestCiqDateValue.setValue(resourceItem.getLatestCiqDate());
		if (resourceItem.getLatestCiqDateDesc() != null)
			latestCiqDateDescValue.setValue(resourceItem.getLatestCiqDateDesc());


		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
		provisionalPriceContainer.addAll(
				contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));
		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

		Item finalPriceType = new Item();
		finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
		finalPriceContainer
		.addAll(contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

		this.resourceItem.addContractResourcePrice(provisionalPriceContainer.getItemIds());
		this.resourceItem.addContractResourcePrice(finalPriceContainer.getItemIds());
	}

	
	public TextField getCounterpartyResourceValue() {
		return CounterpartyResourceValue;
	}

	public void setCounterpartyResourceValue(TextField counterpartyResourceValue) {
		CounterpartyResourceValue = counterpartyResourceValue;
	}
	
	private String checkDate() {
		List<Date> dateList = new ArrayList<Date>();
		List<String> dateNameList = new ArrayList<String>();

		if (laycanStartDateValue.getValue() != null) {
			dateList.add(laycanStartDateValue.getValue());
			dateNameList.add("Laycan Start Date");
		}
		if (laycanEndDateValue.getValue() != null) {
			dateList.add(laycanEndDateValue.getValue());
			dateNameList.add("Laycan End Date");
		}

		if (latestShipmentDateValue.getValue() != null) {
			dateList.add(latestShipmentDateValue.getValue());
			dateNameList.add("Latest shipment Date");
		}

		if (latestArrivalPeriodDateValue.getValue() != null) {
			dateList.add(latestArrivalPeriodDateValue.getValue());
			dateNameList.add("Latest Arrival Date");
		}

		if (dateList.size() <= 1)
			return "";

		for (int f = 0; f < dateList.size() - 1; f++) {
			for (int s = f + 1; s < dateList.size(); s++) {
				if (dateList.get(f).compareTo(dateList.get(s)) > 0) {
					return dateNameList.get(f) + " must be less than " + dateNameList.get(s) + ".";
				}
			}
		}

		return "";
	}

	//刷新首款表格
	public void refreshProvisionalPriceTable(List<ContractResourcePrice> contractResourcePrices) {
		provisionalPriceContainer.removeAllItems();
		for (ContractResourcePrice price : contractResourcePrices) {
			System.out.println("5|" + price.getComponentName() + "|" + price.getPriceType().getId());
			if (price.getPriceType().getId() == ItemConstants.ITEM_PROVISIONAL_PRICE) {
				provisionalPriceContainer.addItem(price);
			}
		}

		provisionalPriceTable.setPageLength(provisionalPriceContainer.getItemIds().size());
	}

	//刷新尾款表格
	public void refreshFinalPriceTable(List<ContractResourcePrice> contractResourcePrices) {
		finalPriceContainer.removeAllItems();
		for (ContractResourcePrice price : contractResourcePrices) {
			if (price.getPriceType().getId() == ItemConstants.ITEM_FINAL_PRICE) {
				finalPriceContainer.addItem(price);
			}
		}

		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());
	}

	
	public GridLayout buildGrid(){
		GridLayout infoGridLayout = new GridLayout(4, 22);
		infoGridLayout.addStyleName("erp-form");
		infoGridLayout.setSpacing(true);
		infoGridLayout.setWidth("100%");
		
		// ******************** Line 1 ****************
		// Commodity
		Label Commodity = new Label(StringConstants.COMMODITY);
		CommodityValue = new ComboBox();
		CommodityValue.setRequired(true);
		CommodityValue.setRequiredError("Commodity can not be null.");
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(ItemConstants.GROUP_COMMODITY_TYPE);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		CommodityValue.setContainerDataSource(CommodityValueContainer);
		CommodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CommodityValue.setItemCaptionPropertyId("name");
		CommodityValue.setNullSelectionAllowed(false);

		// Brand
		Label Brand = new Label(StringConstants.Brand);
		BrandValue = new ComboBox();
		BrandValue.setRequired(true);
		BrandValue.setRequiredError("Brand can not be null.");
		BrandValue.setNullSelectionAllowed(false);

		// ******************** Line 2 ****************
		CounterParty = new Label(StringConstants.RESOURCE_REF);
		CounterpartyResourceValue = new TextField();
		CounterpartyResourceValue.setEnabled(false);

		EdidCounterparty = new Button(StringConstants.Allocate);
		HorizontalLayout resouceLayout = new HorizontalLayout();
		resouceLayout.addComponent(CounterpartyResourceValue);
		resouceLayout.addComponent(EdidCounterparty);


		//AllcateAmount = new Label("Allocate Amount");
		//AllcateAmountValue = new TextField();


		// ******************** Line 3 ****************
		Label Quantity = new Label(StringConstants.QUANTITY);
		QuantityValue = new TextField();
		QuantityValue.setRequired(true);
		QuantityValue.setRequiredError("Quantity can not be null.");
		QuantityValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Quantity is a Double and has 1-3 decimal places."));


		// 
		HorizontalLayout ToleranceLayout = new HorizontalLayout();
		Label Tolerplus = new Label("+");
		TolerPlusValue = new TextField();
		TolerPlusValue.setRequired(true);
		TolerPlusValue.setRequiredError("Plus can not be null.");
		TolerPlusValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Plus is a Double and has 1-3 decimal places."));
		TolerPlusValue.setWidth("100");


		Label TolerMinus = new Label("%/-");
		TolerMinusValue = new TextField();
		TolerMinusValue.setRequired(true);
		TolerMinusValue.setRequiredError("Minus can not be null.");
		TolerMinusValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Minus is a Double and has 1-3 decimal places."));
		TolerMinusValue.setWidth("100");
		Label TolerEnd = new Label("%");


		ToleranceLayout.addComponent(Tolerplus);
		ToleranceLayout.addComponent(TolerPlusValue);
		ToleranceLayout.addComponent(TolerMinus);
		ToleranceLayout.addComponent(TolerMinusValue);
		ToleranceLayout.addComponent(TolerEnd);

		// ******************** Line 4 ****************
		// Unit
		Label unitForm = new Label(StringConstants.UNIT);
		unitValue = new ComboBox();
		unitValue.setRequired(true);
		unitValue.setRequiredError("Unit can not be null.");
		ItemGroup unitValueGroup = new ItemGroup();
		unitValueGroup.setId(ItemConstants.GROUP_QUANTITY_TYPE);
		List<Item> unitValueList = itemService.findByItemGroup(unitValueGroup);
		BeanItemContainer<Item> unitValueContainer = new BeanItemContainer<Item>(Item.class);
		unitValueContainer.addAll(unitValueList);
		unitValue.setContainerDataSource(unitValueContainer);
		unitValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		unitValue.setItemCaptionPropertyId("name");
		unitValue.setNullSelectionAllowed(false);


		// WMT
		Item WMTItem = new Item();
		WMTItem.setId(ItemConstants.ITEM_WMT);
		unitValue.setValue(WMTItem);

		// Currency
		Label Currency = new Label(StringConstants.CURRENCY);
		currencyValue = new ComboBox();
		currencyValue.setRequired(true);
		currencyValue.setRequiredError("Currency can not be null.");
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		currencyValue.setContainerDataSource(currencyValueContainer);
		currencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyValue.setItemCaptionPropertyId("name");
		currencyValue.setNullSelectionAllowed(false);
		Item usdCurreny = itemService.findById(ItemConstants.ITEM_USD);
		currencyValue.setValue(usdCurreny);


		// ******************** Line 5 ****************
		Label PriceShortForm = new Label(StringConstants.Price_Short_Form);
		PriceShortFormValue = new TextField();
		PriceShortFormValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-250 characters.", 0, 250, true));
		PriceShortFormValue.setWidth("100%");


		// ******************** Line 6 ****************
		// Price Details
		Label priceFormulaLabel = new Label(StringConstants.Price_Details);
		priceFormulaValue = new TextArea();
		priceFormulaValue.setWidth("100%");
		priceFormulaValue.setHeight("60px");
		priceFormulaValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-250 characters.", 0, 250, true));

		// Load port Laycan Start
		Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
		laycanStartDateValue = new DateField();
		laycanStartDateValue.setDateFormat("yyyy-MM-dd");

		// Load port Laycan End
		Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
		laycanEndDateValue = new DateField();
		laycanEndDateValue.setDateFormat("yyyy-MM-dd");

		// Load Port
		Label loadPortLabel = new Label(StringConstants.Load_Port);
		loadPortValue = new ComboBox();
		loadPortValue.setRequired(true);
		loadPortValue.setRequiredError("Load Port can not be null.");
		BeanItemContainer<Port> loadPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> loadPortValueList = portService.findAll();
		loadPortContainer.addAll(loadPortValueList);
		loadPortValue.setContainerDataSource(loadPortContainer);
		loadPortValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		loadPortValue.setItemCaptionPropertyId("name");
		loadPortValue.setNullSelectionAllowed(false);


		// Discharging Port
		Label dischargingPortLabel = new Label(StringConstants.Discharging_Port);
		dischargingPortValue = new ComboBox();
		dischargingPortValue.setRequired(true);
		dischargingPortValue.setRequiredError("Discharging Port can not be null.");
		BeanItemContainer<Port> dischargingPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> dischargingPortValueList = portService.findAll();
		dischargingPortContainer.addAll(dischargingPortValueList);
		dischargingPortValue.setContainerDataSource(dischargingPortContainer);
		dischargingPortValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		dischargingPortValue.setItemCaptionPropertyId("name");
		dischargingPortValue.setNullSelectionAllowed(false);


		// Incoterms
		Label incotermsLabel = new Label(StringConstants.Incoterms);
		incotermsValue = new ComboBox();
		incotermsValue.setRequired(true);
		incotermsValue.setRequiredError("Incoterms can not be null.");
		ItemGroup incotermsValueGroup = new ItemGroup();
		incotermsValueGroup.setId(ItemConstants.GROUP_INCORTERM_TYPE);
		List<Item> incotermsValueList = itemService.findByItemGroup(incotermsValueGroup);
		BeanItemContainer<Item> incotermsContainer = new BeanItemContainer<Item>(Item.class);
		incotermsContainer.addAll(incotermsValueList);
		incotermsValue.setContainerDataSource(incotermsContainer);
		incotermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		incotermsValue.setItemCaptionPropertyId("name");
		incotermsValue.setNullSelectionAllowed(false);

		// Settlement
		Label settlementLabel = new Label(StringConstants.Weight_Settlement);
		settlementValue = new ComboBox();
		settlementValue.setRequired(true);
		settlementValue.setRequiredError("Weight Settlement can not be null.");
		ItemGroup settlementValueGroup = new ItemGroup();
		settlementValueGroup.setId(ItemConstants.GROUP_WEIGHTP_SETTLEMENT);
		List<Item> settlementValueList = itemService.findByItemGroup(settlementValueGroup);
		BeanItemContainer<Item> settlementContainer = new BeanItemContainer<Item>(Item.class);
		settlementContainer.addAll(settlementValueList);
		settlementValue.setContainerDataSource(settlementContainer);
		settlementValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		settlementValue.setItemCaptionPropertyId("name");
		settlementValue.setNullSelectionAllowed(false);

		// Unit Settlement
		Label priceUintLabel = new Label(StringConstants.Unit_Settlement);
		priceUintValue = new ComboBox();
		priceUintValue.setRequired(true);
		priceUintValue.setRequiredError("Unit Settlement can not be null.");
		ItemGroup priceUintValueGroup = new ItemGroup();
		priceUintValueGroup.setId(ItemConstants.GROUP_QUANTITY_TYPE);
		List<Item> priceUintValueList = itemService.findByItemGroup(priceUintValueGroup);
		BeanItemContainer<Item> priceUintValueContainer = new BeanItemContainer<Item>(Item.class);
		priceUintValueContainer.addAll(priceUintValueList);
		priceUintValue.setContainerDataSource(priceUintValueContainer);
		priceUintValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceUintValue.setItemCaptionPropertyId("name");
		priceUintValue.setNullSelectionAllowed(false);

		//Fe Settlement
		Label feSettlementLabel = new Label(StringConstants.Fe_Settlement);
		feSettlementValue = new ComboBox();
		ItemGroup feSettlementValueGroup = new ItemGroup();
		feSettlementValueGroup.setId(ItemConstants.GROUP_FE_SETTLEMENT);
		List<Item> feSettlementValueList = itemService.findByItemGroup(feSettlementValueGroup);
		BeanItemContainer<Item> feSettlementValueContainer = new BeanItemContainer<Item>(Item.class);
		feSettlementValueContainer.addAll(feSettlementValueList);
		feSettlementValue.setContainerDataSource(feSettlementValueContainer);
		feSettlementValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		feSettlementValue.setItemCaptionPropertyId("name");
		feSettlementValue.setNullSelectionAllowed(false);

		//Chemical Settlement
		Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement);
		chemicalSettlementValue = new ComboBox();
		ItemGroup chemicalSettlementValueGroup = new ItemGroup();
		chemicalSettlementValueGroup.setId(ItemConstants.GROUP_CHEMICAL_SETTLEMENT);
		List<Item> chemicalSettlementValueList = itemService.findByItemGroup(chemicalSettlementValueGroup);
		BeanItemContainer<Item> chemicalSettlementValueContainer = new BeanItemContainer<Item>(Item.class);
		chemicalSettlementValueContainer.addAll(chemicalSettlementValueList);
		chemicalSettlementValue.setContainerDataSource(chemicalSettlementValueContainer);
		chemicalSettlementValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		chemicalSettlementValue.setItemCaptionPropertyId("name");
		chemicalSettlementValue.setNullSelectionAllowed(false);

		// Floor Price Applicable
		Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable);
		isFloorPriceLabel.addStyleName("erp-form-label");
		isFloorPriceValue = new CheckBox();
		isFloorPriceValue.addStyleName("erp-checkbox");

		// Floor Price Details
		Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details);
		floorPriceDetailsValue = new TextArea();
		floorPriceDetailsValue.setWidth("100%");
		floorPriceDetailsValue.setHeight("60px");

		// 2017-02-12 BE-63
		Label ProvisionalQPRemarks = new Label(StringConstants.Provisional_QP_Remarks);
		ProvisionalQPRemarksValue = new TextField();
		ProvisionalQPRemarksValue.addValidator(
				new StringLengthValidator("The Provisional QP Remarks must be 0-250 characters.", 0, 250, true));
		ProvisionalQPRemarksValue.setWidth("250px");

		// 2017-02-12 BE-63
		Label FinalQPRemarks = new Label(StringConstants.Final_QP_Remarks);
		FinalQPRemarksValue = new TextField();
		FinalQPRemarksValue.addValidator(
				new StringLengthValidator("The Final QP Remarks must be 0-250 characters.", 0, 250, true));
		FinalQPRemarksValue.setWidth("250px");

		// Notes
		Label memoLabel = new Label(StringConstants.Notes);
		memoValue = new TextArea();
		memoValue.setWidth("100%");
		memoValue.setHeight("60px");

		Label turntimeLabel = new Label(StringConstants.Turntime);
		turntimeLabel.addStyleName("erp-form-label");
		turntimeValue = new TextField();
		turntimeValue.addStyleName("erp-form-control");

		// Demurrage Rate
		Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate);
		demurrageRateLabel.addStyleName("erp-form-label");
		demurrageRateValue = new TextField();
		/*demurrageRateValue.setRequired(true);
		demurrageRateValue.setRequiredError("Demurrage Rate can not be null.");*/
		demurrageRateValue.addStyleName("erp-form-control");
		/*demurrageRateValue
		.addValidator(new StringLengthValidator("The Demurrage Rate must be 1-250 characters.", 1, 250, false));*/

		// Latest shipment Date
		Label latestShipmentDateLabel = new Label(StringConstants.Latest_Shipment_Date);
		latestShipmentDateValue = new DateField();
		latestShipmentDateValue.setDateFormat("yyyy-MM-dd");


		// Latest Arrival Date
		Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date);
		latestArrivalPeriodDateValue = new DateField();
		latestArrivalPeriodDateValue.setDateFormat("yyyy-MM-dd");


		/*// latestLcDate
		Label latestLcDateLabel = new Label(StringConstants.LATEST_LC_DATE);
		latestLcDateLabel.addStyleName("erp-form-label");
		latestLcDateValue = new DateField();
		latestLcDateValue.addStyleName("erp-form-control");*/

		// latestLcDateDesc
		Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC);
		latestLcDateDescLabel.addStyleName("erp-form-label");
		latestLcDateDescValue = new TextArea();
		latestLcDateDescValue.addStyleName("erp-form-control");
		latestLcDateDescValue.setWidth("100%");
		latestLcDateDescValue.setHeight("60px");

		/*// latestCiqDate
		Label latestCiqDateLabel = new Label(StringConstants.LATEST_CIQ_DATE);
		latestCiqDateLabel.addStyleName("erp-form-label");
		latestCiqDateValue = new DateField();
		latestCiqDateValue.addStyleName("erp-form-control");*/

		// latestCiqDateDesc
		Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC);
		latestCiqDateDescLabel.addStyleName("erp-form-label");
		latestCiqDateDescValue = new TextArea();
		latestCiqDateDescValue.addStyleName("erp-form-control");
		latestCiqDateDescValue.setWidth("100%");
		latestCiqDateDescValue.setHeight("60px");


		infoGridLayout.addComponent(Commodity, 0, 0);
		infoGridLayout.addComponent(CommodityValue, 1, 0);
		infoGridLayout.addComponent(Brand, 2, 0);
		infoGridLayout.addComponent(BrandValue, 3, 0);
		infoGridLayout.addComponent(CounterParty, 0, 1);
		infoGridLayout.addComponent(resouceLayout, 1, 1);
		//infoGridLayout.addComponent(AllcateAmount, 2, 1);
		//infoGridLayout.addComponent(AllcateAmountValue, 3, 1);
		infoGridLayout.addComponent(Quantity, 0, 2);
		infoGridLayout.addComponent(QuantityValue, 1, 2);
		infoGridLayout.addComponent(ToleranceLayout, 2, 2, 3, 2);
		infoGridLayout.addComponent(unitForm, 0, 3);
		infoGridLayout.addComponent(unitValue, 1, 3);
		infoGridLayout.addComponent(Currency, 2, 3);
		infoGridLayout.addComponent(currencyValue, 3, 3);
		infoGridLayout.addComponent(PriceShortForm, 0, 4);
		infoGridLayout.addComponent(PriceShortFormValue, 1, 4, 3, 4);
		infoGridLayout.addComponent(priceFormulaLabel, 0, 5);
		infoGridLayout.addComponent(priceFormulaValue, 1, 5, 3, 5);
		infoGridLayout.addComponent(laycanStartDateLabel, 0, 6);
		infoGridLayout.addComponent(laycanStartDateValue, 1, 6);
		infoGridLayout.addComponent(laycanEndDateLabel, 2, 6);
		infoGridLayout.addComponent(laycanEndDateValue, 3, 6);
		infoGridLayout.addComponent(loadPortLabel, 0, 7);
		infoGridLayout.addComponent(loadPortValue, 1, 7);
		infoGridLayout.addComponent(latestShipmentDateLabel, 2, 7);
		infoGridLayout.addComponent(latestShipmentDateValue, 3, 7);
		infoGridLayout.addComponent(dischargingPortLabel, 0, 8);
		infoGridLayout.addComponent(dischargingPortValue, 1, 8);
		infoGridLayout.addComponent(latestArrivalPeriodDateLabel, 2, 8);
		infoGridLayout.addComponent(latestArrivalPeriodDateValue, 3, 8);
		infoGridLayout.addComponent(incotermsLabel, 0, 9);
		infoGridLayout.addComponent(incotermsValue, 1, 9);
		infoGridLayout.addComponent(settlementLabel, 0, 10);
		infoGridLayout.addComponent(settlementValue, 1, 10);
		infoGridLayout.addComponent(priceUintLabel, 2, 10);
		infoGridLayout.addComponent(priceUintValue, 3, 10);
		infoGridLayout.addComponent(feSettlementLabel, 0, 11);
		infoGridLayout.addComponent(feSettlementValue, 1, 11);
		infoGridLayout.addComponent(chemicalSettlementLabel, 2, 11);
		infoGridLayout.addComponent(chemicalSettlementValue, 3, 11);
		infoGridLayout.addComponent(isFloorPriceLabel, 0, 12);
		infoGridLayout.addComponent(isFloorPriceValue, 1, 12);
		infoGridLayout.addComponent(floorPriceDetailsLabel, 0, 13);
		infoGridLayout.addComponent(floorPriceDetailsValue, 1, 13, 3, 13);
		infoGridLayout.addComponent(ProvisionalQPRemarks, 0, 14);
		infoGridLayout.addComponent(ProvisionalQPRemarksValue, 1, 14);
		infoGridLayout.addComponent(FinalQPRemarks, 2, 14);
		infoGridLayout.addComponent(FinalQPRemarksValue, 3, 14);
		infoGridLayout.addComponent(memoLabel, 0, 15);
		infoGridLayout.addComponent(memoValue, 1, 15, 3, 15);
		infoGridLayout.addComponent(turntimeLabel, 0, 16);
		infoGridLayout.addComponent(turntimeValue, 1, 16);
		infoGridLayout.addComponent(demurrageRateLabel, 2, 16);
		infoGridLayout.addComponent(demurrageRateValue, 3, 16);
		/*infoGridLayout.addComponent(latestLcDateLabel, 0, 17);
		infoGridLayout.addComponent(latestLcDateValue, 1, 17);*/
		infoGridLayout.addComponent(latestLcDateDescLabel, 0, 17);
		infoGridLayout.addComponent(latestLcDateDescValue, 1, 17, 3, 17);
		/*infoGridLayout.addComponent(latestCiqDateLabel, 0, 19);
		infoGridLayout.addComponent(latestCiqDateValue, 1, 19);*/
		infoGridLayout.addComponent(latestCiqDateDescLabel, 0, 18);
		infoGridLayout.addComponent(latestCiqDateDescValue, 1, 18, 3, 18);
		return infoGridLayout;
	}
	

}
