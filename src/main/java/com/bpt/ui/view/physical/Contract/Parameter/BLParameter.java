package com.bpt.ui.view.physical.Contract.Parameter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.message.EmailDataSourceHelper;
import com.bpt.ui.view.message.SendEmailWindow;
import com.bpt.ui.view.message.SendEmailWindow.EmailDataSource;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.CellStyleGenerator;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BLParameter extends CustomComponent {

	private ERPPanel panel;
	private Table table;
	private Button copy;

	@Autowired
	private PriceIndexService priceIndexService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private BLMappingService blMappingService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private EmailDataSourceHelper emailDataSourceHelper;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CommodityTypicalValueService commodityTypicalValueService;
	@Autowired
	private ContractresourceService contractresourceService;

	private BeanItemContainer<PriceIndex> container;
	// 价格指标组成
	private List<PriceIndex> priceIndexs = new ArrayList<>();
	// 资源组成
	private List<ResourceComponent> resourceComponents = new ArrayList<>();
	// 指标元素
	List<PriceIndex> priceIndexList = new ArrayList<>();
	List<ContractShipmentEvent> actualEvents = new ArrayList<>();
	List<ContractShipmentEvent> ftzEvents = new ArrayList<>();
	List<String> columnNames = new ArrayList<>();
	private boolean isSell;

	private List<TextField> dmtTextFields = new ArrayList<>();
	private List<TextField> wmtTextFields = new ArrayList<>();
	private List<TextField> moistureTextFields = new ArrayList<>();

	private Map<String, TextField> nameMap = new HashMap<String, TextField>();
	private Map<String, TextField> textFieldMap = new HashMap<String, TextField>();

	private Map<String, TextField> varianceMap = new HashMap<String, TextField>();
	private String loadColumnId = "";
	private List<String> disportColumnIds = new ArrayList<>();
	private Map<String, String> disportGSGMap = new HashMap<>();
	private List<String> disportGSGColumnIds = new ArrayList<>();
	private Map<String, Label> varianceLabels = new HashMap<>();

	private ResourceParameter resourceParameter;
	private Contractresource resource;
	private BLSummary bLSummary;

	// 提单的装港干吨，湿吨输入框，存起来以便进行汇总
	private TextField wmtLoadTextField;
	private TextField dmtLoadTextField;
	private List<TextField> ciqWmtTextFieldList = new ArrayList<>();
	private List<TextField> ciqDmtTextFieldList = new ArrayList<>();
	private List<TextField> actualWmtTextFieldList = new ArrayList<>();
	private List<TextField> actualDmtTextFieldList = new ArrayList<>();
	// 存放典型值的映射
	private Map<PriceIndex, CommodityTypicalValue> typicalValueMap = new HashMap<>();

	private static final Logger logger = LoggerFactory.getLogger(BLParameter.class);

	private ContractParameter contractParameter;

	private boolean isInited = false;

	private ResourceComponentTemplete resourceComponentTemplete;
	
	@PostConstruct
	private void init() {
		resourceComponents.clear();
		initData();
		initUI();
		initEvent();
	}

	private void initEvent() {
		copy.addClickListener(e -> {
			resourceParameter.copyBLParameter(resourceComponents);
			NotificationUtil.success("Copy to Rest BL!");
		});
	}

	public void save() {
		resourceComponentService.save(resourceComponents);
		PriceIndex wmt = new PriceIndex();
		wmt.setId(ItemConstants.PRICE_INDEX_WMT);
		
		PriceIndex dmt = new PriceIndex();
		dmt.setId(ItemConstants.PRICE_INDEX_DMT);
		
		for (ResourceComponent resourceComponent : resourceComponents) {
			if(resourceComponent.getValue()!=null && resourceComponent.getComponentValueStage()!=null){
				

				
				if(resourceComponent.getContractresource().getContract().getRoleId().getId().intValue()==2){
					if(resourceComponent.getComponentValueStage().contains("Disport")||resourceComponent.getComponentValueStage().contains("SGS Results")){
						ResourceComponent importCIQ = new ResourceComponent();
						importCIQ.setBl(resourceComponent.getBl());
						importCIQ.setContractresource(resourceComponent.getContractresource().getCounterpartyResource());
						importCIQ.setDisportDeclaration(resourceComponent.getDisportDeclaration());
						importCIQ.setPriceComponent(resourceComponent.getPriceComponent());
						importCIQ.setValue(resourceComponent.getValue());
						importCIQ.setComponentValueStage(resourceComponent.getComponentValueStage());
						importCIQ.setEvent(resourceComponent.getEvent());
						importCIQ.setCreateTime(new Date());
						
						if(resourceComponent.getComponentValueStage().contains("Disport")){
							ResourceComponent old = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
									(importCIQ.getContractresource(),importCIQ.getBl(),importCIQ.getDisportDeclaration(), importCIQ.getPriceComponent(), importCIQ.getEvent());
							if(old== null){
								resourceComponentService.save(importCIQ);
							}else if(old.getValue() == null ) {
								old.setValue(resourceComponent.getValue());
								resourceComponentService.save(old);
							}
							
							if(resourceComponent.getPriceComponent().getId().intValue() == ItemConstants.PRICE_INDEX_Moisture) {
	
								ResourceComponent oldWMT = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
										importCIQ.getContractresource(),importCIQ.getBl(),importCIQ.getDisportDeclaration(), wmt, importCIQ.getEvent());
								ResourceComponent oldDMT = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
										importCIQ.getContractresource(),importCIQ.getBl(),importCIQ.getDisportDeclaration(), dmt, importCIQ.getEvent());
								if(oldWMT!=null&&oldDMT!=null&&oldWMT.getValue()!=null) {
									BigDecimal dmtValue = oldWMT.getValue().multiply(new BigDecimal(100).subtract(resourceComponent.getValue())).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
									oldDMT.setValue(dmtValue);
									resourceComponentService.save(oldDMT);
								}
							}
						}else {
							ResourceComponent old = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(importCIQ.getContractresource(), importCIQ.getComponentValueStage(), importCIQ.getPriceComponent());
							
							if(old== null){
								resourceComponentService.save(importCIQ);
							}else if(old.getValue() == null ) {
								old.setValue(resourceComponent.getValue());
								resourceComponentService.save(old);
							}
						}
					}else if(resourceComponent.getComponentValueStage().contains("Load")) {
						ResourceComponent importLD = new ResourceComponent();
						importLD.setBl(blMappingService.findParentByChildBL(resourceComponent.getBl()));
						importLD.setContractresource(resourceComponent.getContractresource().getCounterpartyResource());
						importLD.setPriceComponent(resourceComponent.getPriceComponent());
						importLD.setValue(resourceComponent.getValue());
						importLD.setComponentValueStage(resourceComponent.getComponentValueStage());	
						importLD.setCreateTime(new Date());
						ResourceComponent old = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
								(importLD.getContractresource(),importLD.getBl(),importLD.getDisportDeclaration(), importLD.getPriceComponent(), importLD.getEvent());						
						if(old== null){
							resourceComponentService.save(importLD);
						}else if(old.getValue() == null ) {
							old.setValue(resourceComponent.getValue());
							resourceComponentService.save(old);
						}
						
						if(resourceComponent.getPriceComponent().getId().intValue() == ItemConstants.PRICE_INDEX_Moisture) {

							ResourceComponent oldWMT = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
									importLD.getContractresource(),importLD.getBl(),importLD.getDisportDeclaration(), wmt, importLD.getEvent());
							ResourceComponent oldDMT = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
									importLD.getContractresource(),importLD.getBl(),importLD.getDisportDeclaration(), dmt, importLD.getEvent());
							
							if(oldWMT!=null&&oldDMT!=null&&oldWMT.getValue()!=null) {
								BigDecimal dmtValue = oldWMT.getValue().multiply(new BigDecimal(100).subtract(resourceComponent.getValue())).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
								oldDMT.setValue(dmtValue);
								resourceComponentService.save(oldDMT);
							}
						}
					}
				}else if (resourceComponent.getContractresource().getContract().getRoleId().getId().intValue()==1){
					if(resourceComponent.getComponentValueStage().contains("Load")) {	
						List<Ladingbill> ladingbills = blMappingService.findByParentBL(resourceComponent.getBl());
						for (Ladingbill templadingbill : ladingbills) {
							BLResourceMapping resourceMapping = blResourceMappingService.findByLadingbill(templadingbill);
							if(resourceMapping!=null){
								ResourceComponent exportLD = new ResourceComponent();
								exportLD.setBl(templadingbill);
								exportLD.setContractresource(resourceMapping.getContractResource());
								exportLD.setPriceComponent(resourceComponent.getPriceComponent());
								exportLD.setValue(resourceComponent.getValue());
								String valueStage = resourceComponent.getComponentValueStage().replace(resourceComponent.getBl().getBlRef(), templadingbill.getBlRef());
								valueStage = valueStage.replace(resourceComponent.getBl().getLoadingPort().getName(), templadingbill.getLoadingPort().getName());
								exportLD.setComponentValueStage(valueStage);	
								exportLD.setCreateTime(new Date());
								ResourceComponent old = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
										(exportLD.getContractresource(),exportLD.getBl(),exportLD.getDisportDeclaration(), exportLD.getPriceComponent(), exportLD.getEvent());	
								
								if(old== null){
									resourceComponentService.save(exportLD);
								}else if(old.getValue() == null ) {
									old.setValue(resourceComponent.getValue());
									resourceComponentService.save(old);
								}
								
								if(resourceComponent.getPriceComponent().getId().intValue() == ItemConstants.PRICE_INDEX_Moisture) {

									ResourceComponent oldWMT = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
											exportLD.getContractresource(),exportLD.getBl(),exportLD.getDisportDeclaration(), wmt, exportLD.getEvent());
									ResourceComponent oldDMT = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
											exportLD.getContractresource(),exportLD.getBl(),exportLD.getDisportDeclaration(), dmt, exportLD.getEvent());
									
									if(oldWMT!=null&&oldDMT!=null&&oldWMT.getValue()!=null) {
										BigDecimal dmtValue = oldWMT.getValue().multiply(new BigDecimal(100).subtract(resourceComponent.getValue())).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
										oldDMT.setValue(dmtValue);
										resourceComponentService.save(oldDMT);
									}
								}
							}
						}
					}else if(resourceComponent.getComponentValueStage().contains("Disport")||resourceComponent.getComponentValueStage().contains("SGS Results")){
						BLResourceMapping resourceMapping = blResourceMappingService.findByLadingbill(resourceComponent.getBl());
						if(resourceMapping!=null){
							ResourceComponent exportCIQ = new ResourceComponent();
							exportCIQ.setBl(resourceComponent.getBl());
							exportCIQ.setContractresource(resourceMapping.getContractResource());
							exportCIQ.setDisportDeclaration(resourceComponent.getDisportDeclaration());
							exportCIQ.setPriceComponent(resourceComponent.getPriceComponent());
							exportCIQ.setValue(resourceComponent.getValue());
							exportCIQ.setComponentValueStage(resourceComponent.getComponentValueStage());	
							exportCIQ.setEvent(resourceComponent.getEvent());
							exportCIQ.setCreateTime(new Date());
							
							if(resourceComponent.getComponentValueStage().contains("Disport")){
								ResourceComponent old = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
										(exportCIQ.getContractresource(),exportCIQ.getBl(),exportCIQ.getDisportDeclaration(), exportCIQ.getPriceComponent(), exportCIQ.getEvent());	
								
								if(old== null){
									resourceComponentService.save(exportCIQ);
								}else if(old.getValue() == null ) {
									old.setValue(resourceComponent.getValue());
									resourceComponentService.save(old);
								}
								
								if(resourceComponent.getPriceComponent().getId().intValue() == ItemConstants.PRICE_INDEX_Moisture) {
	
									ResourceComponent oldWMT = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
											exportCIQ.getContractresource(),exportCIQ.getBl(),exportCIQ.getDisportDeclaration(), wmt, exportCIQ.getEvent());
									ResourceComponent oldDMT = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
											exportCIQ.getContractresource(),exportCIQ.getBl(),exportCIQ.getDisportDeclaration(), dmt, exportCIQ.getEvent());
									
									if(oldWMT!=null&&oldDMT!=null&&oldWMT.getValue()!=null) {
										BigDecimal dmtValue = oldWMT.getValue().multiply(new BigDecimal(100).subtract(resourceComponent.getValue())).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
										oldDMT.setValue(dmtValue);
										resourceComponentService.save(oldDMT);
									}
								}
							}else {
								ResourceComponent old = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(exportCIQ.getContractresource(), exportCIQ.getComponentValueStage(), exportCIQ.getPriceComponent());
								
								if(old== null){
									resourceComponentService.save(exportCIQ);
								}else if(old.getValue() == null ) {
									old.setValue(resourceComponent.getValue());
									resourceComponentService.save(old);
								}
							}
						}
						
					}
				}
			}
		}
	}

	private void initUI() {
		// 自定义容器
		panel = new ERPPanel();
		panel.setWidth("100%");
		setCompositionRoot(panel);

		// 表格
		table = buildTable();
		panel.addBodyContent(table);

		copy = new Button(StringConstants.Copy_Data);
		copy.addStyleName("erp-btn erp-dark erp-mr-5");
		// panel.addHeaderComponents(save);
		// panel.addHeaderComponents(copy);

	}

	@Override
	public void attach() {
		super.attach();
		refreshData();
		isInited = true;
	}

	private void refreshData() {
		updateVarianceLoad();
		if (disportGSGMap.size() > 0) {
			updateVarianceCIQ();
		}
		//bLSummary.refreshSummary();
	}

	private void initData() {
		Item componentGroup = new Item();
		componentGroup.setId(ItemConstants.ITEM_QUANTITY_COMPONENT);
		priceIndexList.addAll(priceIndexService.findByComponentType(componentGroup));
		componentGroup.setId(ItemConstants.ITEM_COMMODITY_COMPONENT);
		priceIndexList.addAll(priceIndexService.findByComponentType(componentGroup));
		componentGroup.setId(ItemConstants.ITEM_PHYSICAL_COMPONENT);
		priceIndexList.addAll(priceIndexService.findByComponentType(componentGroup));

	}

	private Table buildTable() {
		// 表格
		Table table = new Table() {
			@Override
			public void refreshRowCache() {
				super.refreshRowCache();
				if (isInited) {
					refreshData();
				}
			}
		};
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.addStyleName("components-inside");
		table.addStyleName("v-table");

		container = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		table.setContainerDataSource(container);

		return table;

	}

	private void addStyleForActualResults(Table table) {
		table.setCellStyleGenerator(new CellStyleGenerator() {
			@Override
			public String getStyle(Table source, Object itemId, Object propertyId) {
				// 为Actual Results列添加样式进行区别
				if (propertyId != null && propertyId.toString().contains("|Actual Results|"))
					return "gray";

				return "";
			}
		});

	}

	private void initData(Contractresource resource,ResourceComponentTemplete resourceComponentTemplete) {
		actualEvents.clear();
		ftzEvents.clear();
		
		this.resourceComponentTemplete = resourceComponentTemplete;
		
		//SGS 
		Item SGSItem = itemService.findById(ItemConstants.ITEM_SGS_RESULTS);
		actualEvents.addAll(contractShipmentEventService.findByContractresourceAndEventId(resource, SGSItem));
		
		//Actual
		Item actualItem = itemService.findById(ItemConstants.ITEM_ACTUAL_RESULTS);
		actualEvents.addAll(contractShipmentEventService.findByContractresourceAndEventId(resource, actualItem));
		
		//保税区
		ftzEvents.addAll(contractShipmentEventService.findByContractresourceAndEventId(resource,
				ItemEnum.getInstance().CONTRACT_EVENT_FTZ_PORT.getItem()));
	}

	public void initResourceParameterData(ResourceParameter resourceParameter) {
		this.resourceParameter = resourceParameter;
	}

	public void copyData(List<ResourceComponent> resourceComponents) {
		for (ResourceComponent resourceComponent : resourceComponents) {
			if (resourceComponent.getValue() == null) {
				continue;
			}
			for (ResourceComponent thisResourceComponent : this.resourceComponents) {
				if (resourceComponent.getBl().getId() == thisResourceComponent.getBl().getId()) {
					return;
				} else {
					break;
				}
			}
			String name = resourceComponent.getComponentValueStage()
					.substring(resourceComponent.getComponentValueStage().indexOf("|") + 1);
			TextField textField = nameMap.get(name + "|" + resourceComponent.getPriceComponent().getId());
			if (textField != null && ObjectUtils.isEmpty(textField.getValue())) {
				textField.setValue(resourceComponent.getValue().toString());
			}
		}
	}

	public void initData(BLResourceMapping mapping,ResourceComponentTemplete resourceComponentTemplete) {

		// 获取资源与提单
		resource = mapping.getContractResource();
		Ladingbill ladingbill = mapping.getBl();

		setPanelCaption(ladingbill);
		initData(resource,resourceComponentTemplete);
		initTable(resource, ladingbill);
		addStyleForActualResults(table);
		initTableData(resource, ladingbill);
	}

	// 创建输入框
	private TextField buildTextField(ResourceComponent resourceComponent, String itemProperty) {
		resourceComponents.add(resourceComponent);
		TextField textField = new TextField();
		textField.setWidth("100%");
		textField.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,5})?$",
				"The Parameter is a BigDecimal and has 1-5 decimal places."));
		if (resourceComponent.getValue() != null) {
			textField.setValue(resourceComponent.getValue().toString());
			checkRangeValue(textField, resourceComponent.getPriceComponent());
		}

		//

		PriceIndex priceIndex = resourceComponent.getPriceComponent();
		switch (priceIndex.getId()) {
		case ItemConstants.PRICE_INDEX_WMT:
			wmtTextFields.add(textField);
			break;
		case ItemConstants.PRICE_INDEX_DMT:
			dmtTextFields.add(textField);
			break;
		case ItemConstants.PRICE_INDEX_Moisture:
			moistureTextFields.add(textField);
			break;
		}

		textField.addValueChangeListener(e -> {
			String text = textField.getValue().trim();
			if (text.isEmpty()) {
				resourceComponent.setValue(null);
			} else if (!NumberUtils.isFloatNumber(text)) {
				resourceComponent.setValue(null);
			} else {
				resourceComponent.setValue(new BigDecimal(text));
			}
			updateDmt(priceIndex, textField);
			// 最后再计算差额
			updateVarianceLoad();
			if (disportGSGMap.size() > 0) {
				updateVarianceCIQ();
			}
			// 检查是否超出范围
			checkRangeValue(textField, resourceComponent.getPriceComponent());
		});
		
		// 提单干吨、湿吨汇总处理，以装港指标来处理
		if (itemProperty.contains("|Load|")) {
			switch (priceIndex.getId()) {
			case ItemConstants.PRICE_INDEX_WMT:
				wmtLoadTextField = textField;
				break;
			case ItemConstants.PRICE_INDEX_DMT:
				dmtLoadTextField = textField;
				break;
			}
		} else if (itemProperty.contains("|Disport|")) {
			switch (priceIndex.getId()) {
			case ItemConstants.PRICE_INDEX_WMT:
				ciqWmtTextFieldList.add(textField);
				break;
			case ItemConstants.PRICE_INDEX_DMT:
				ciqDmtTextFieldList.add(textField);
				break;
			}
		} else if (itemProperty.contains("|Actual Results|")) {
			switch (priceIndex.getId()) {
			case ItemConstants.PRICE_INDEX_WMT:
				actualWmtTextFieldList.add(textField);
				break;
			case ItemConstants.PRICE_INDEX_DMT:
				actualDmtTextFieldList.add(textField);
				break;
			}
		}
		return textField;
	}

	private void checkRangeValue(TextField textField, PriceIndex priceIndex) {
		// 移除错误样式，初始化操作哦
		textField.removeStyleName("erp-txt-red");

		String valueStr = textField.getValue().trim();
		if (valueStr.isEmpty()) {
			return;
		}
		BigDecimal value = new BigDecimal(valueStr);

		// 对于典型值，如果为空或者为0，无需比较处理
		ResourceComponent resourceComponent = contractParameter.getByPriceIndex(priceIndex);
		if (resourceComponent == null) {
			return;
		}

		if (resourceComponent.getMaxValue() != null) {
			BigDecimal maxValue = resourceComponent.getMaxValue();
			if (maxValue.compareTo(new BigDecimal("0")) != 0 && value.compareTo(maxValue) > 0) {
				// 添加红色
				textField.addStyleName("erp-txt-red");
				return;
			}
		}

		if (resourceComponent.getMinValue() != null) {
			BigDecimal minValue = resourceComponent.getMinValue();
			if (minValue.compareTo(new BigDecimal("0")) != 0 && value.compareTo(minValue) < 0) {
				// 添加红色
				textField.addStyleName("erp-txt-red");
				return;
			}
		}

	}

	private TextField buildTextField(BigDecimal value) {
		TextField textField = new TextField();
		textField.setWidth("100%");
		textField.setEnabled(false);
		if (value != null) {
			textField.setValue(value.toString());
		}
		return textField;
	}

	// 创建装港列
	private void createLoadColumn(Contractresource resource, Ladingbill ladingbill) {
		String propertyName = ladingbill.getBlRef() + "|Load|" + ladingbill.getLoadingPort().getName();
		String displayName = "|L|"+ladingbill.getLoadingPort().getName();

		displayName = displayName.replace(ladingbill.getLoadingPort().getName(),
				ladingbill.getLoadingPort().getShortname());

		columnNames.add(displayName);

		loadColumnId = displayName;
		table.addGeneratedColumn(displayName, new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceIndex priceIndex = (PriceIndex) itemId;
				// 对于复制，粘贴，邮件特殊处理
				if (priceIndex.getId() == null) {
					// 生成复制，粘贴
					GridLayout layout = buildAction(columnId.toString(), propertyName);
					// 如果是装港，卸港添加邮件功能
					layout.addComponent(buildEmailBtn(columnId.toString(), null));
					return layout;

				}

				boolean isUpdateDwt = false;

				if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
					TextField textField = buildTextField(ladingbill.getWeight());
					varianceMap.put(columnId.toString() + priceIndex.getComponentCode(), textField);

					// email
					textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);
					return textField;
				}
				
//				ResourceComponent resourceComponent = resourceComponentService
//						.findByContractresourceAndComponentNameAndPriceComponent(resource, propertyName, priceIndex);
				
				ResourceComponent resourceComponent = resourceComponentTemplete.getByComponentNameAndPriceComponent(propertyName, priceIndex);

				if (resourceComponent == null) {
					resourceComponent = new ResourceComponent();
					resourceComponent.setContractresource(resource);
					resourceComponent.setBl(ladingbill);
					resourceComponent.setDisportDeclaration(null);
					resourceComponent.setPriceComponent(priceIndex);
					resourceComponent.setComponentValueStage(propertyName);
					resourceComponent.setCreateTime(new Date());
					// 根据PriceIndex是否是第一种做特殊处理
					if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
						resourceComponent.setValue(ladingbill.getWeight());
					}
					if(priceIndex.getId().equals(ItemConstants.PRICE_INDEX_DMT)){
						isUpdateDwt = true;
					}
				}
				
				TextField textField = buildTextField(resourceComponent, propertyName);
				
				// 在水份不存在时使用默认值时，会动态更新
				if (isUpdateDwt) {
					updateDmt(priceIndex, textField);
				}
				
				String name = propertyName.substring(propertyName.indexOf("|") + 1);
				
				nameMap.put(name + "|" + resourceComponent.getPriceComponent().getId(), textField);

				textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);

				varianceMap.put(columnId.toString() + priceIndex.getComponentCode(), textField);

				return textField;
			}
		});
	}

	private GridLayout buildAction(String propertyName, String componentName) {
		GridLayout mainLayout = new GridLayout(2, 2);
		mainLayout.setSpacing(true);

		Button copy = new Button(StringConstants.COPY);
		copy.addStyleName("erp-btn erp-dark");
		copy.addClickListener((e) -> {
			resourceParameter.getCopyComponents().clear();
			for (ResourceComponent resourceComponent : this.resourceComponents) {
				PriceIndex priceIndex = resourceComponent.getPriceComponent();
				// 过滤掉重量数据
				if (priceIndex.getId() == null || priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)
						|| priceIndex.getId().equals(ItemConstants.PRICE_INDEX_DMT)
						|| priceIndex.getId().equals(ItemConstants.PRICE_INDEX_WMT)) {
					continue;
				}
				if (!resourceComponent.getComponentValueStage().equals(componentName)) {
					continue;
				}
				resourceParameter.getCopyComponents().add(resourceComponent);
			}

			NotificationUtil.success("Copy data completed!");

		});

		Button paste = new Button(StringConstants.PASTE);
		paste.addStyleName("erp-btn erp-dark");
		paste.addClickListener((e) -> {
			if (resourceParameter.getCopyComponents().size() == 0) {
				NotificationUtil.errorrYellowCenter("Copy data before paste, please!");
				return;
			}

			for (ResourceComponent resourceComponent : resourceParameter.getCopyComponents()) {
				PriceIndex priceIndex = resourceComponent.getPriceComponent();
				// 过滤掉重量数据
				if (priceIndex.getId() == null || priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)
						|| priceIndex.getId().equals(ItemConstants.PRICE_INDEX_DMT)
						|| priceIndex.getId().equals(ItemConstants.PRICE_INDEX_WMT)) {
					continue;
				}
				// 粘贴的输入框
				TextField afterTextField = textFieldMap.get(propertyName + priceIndex.getId());
				if (resourceComponent.getValue() != null)
					afterTextField.setValue(resourceComponent.getValue().toString());
			}

			NotificationUtil.success("Paste data completed!");
		});
		
		//copy to all bl with the same stage and vessel
		ConfirmButton copyToAllBL = new ConfirmButton(StringConstants.COPY_TO_ALL_BL,"确定要将所选列的指标复制到其他提单同阶段同港口的列中吗？");
		copyToAllBL.addStyleName("erp-btn erp-primary");
		copyToAllBL.addClickListener((e) -> {
			//清空用于存放copy的component集合
			resourceParameter.getCopyComponents().clear();
			
			//将点击的某一列的指标放到用于存放copy的component集合中
			for (ResourceComponent resourceComponent : this.resourceComponents) {
				PriceIndex priceIndex = resourceComponent.getPriceComponent();
				// 过滤掉重量数据
				if (priceIndex.getId() == null || priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)
						|| priceIndex.getId().equals(ItemConstants.PRICE_INDEX_DMT)
						|| priceIndex.getId().equals(ItemConstants.PRICE_INDEX_WMT)) {
					continue;
				}
				if (!resourceComponent.getComponentValueStage().equals(componentName)) {
					continue;
				}
				resourceParameter.getCopyComponents().add(resourceComponent);
			}
			if (resourceParameter.getCopyComponents().size() == 0) {
				NotificationUtil.errorrYellowCenter("wow, no data to Copy!");
				return;
			}
			//			
			resourceParameter.setStageAndPort(propertyName.substring(propertyName.indexOf("|")));
			
			//复制到其他列
			resourceParameter.copyToAllBL();
			
			//
			NotificationUtil.success("Copy To All BL completed!");

		});
		
		mainLayout.addComponents(copy, paste, copyToAllBL);

		return mainLayout;
	}
	
	//粘贴指标
	public void pasteComponent() {		
		String stageAndPort = resourceParameter.getStageAndPort();
		for (ResourceComponent resourceComponent : resourceParameter.getCopyComponents()) {
			PriceIndex priceIndex = resourceComponent.getPriceComponent();
			// 过滤掉重量数据
			if (priceIndex.getId() == null || priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)
					|| priceIndex.getId().equals(ItemConstants.PRICE_INDEX_DMT)
					|| priceIndex.getId().equals(ItemConstants.PRICE_INDEX_WMT)
					||(resourceComponent.getValue() == null)) {
				continue;
			}
			
			// 粘贴的输入框
			String stageAndPortAndPriceIndex = stageAndPort+ priceIndex.getId();
			for(String propertyName: textFieldMap.keySet()) {
				if(propertyName.endsWith(stageAndPortAndPriceIndex)) {
					TextField afterTextField = textFieldMap.get(propertyName);
					afterTextField.setValue(resourceComponent.getValue().toString());
				}
			}							
		}
	}

	// 如果是装港、卸港时，才有Email功能
	private Button buildEmailBtn(String propertyName, BLDDMapping bLDDMapping) {
		Button emailBtn = new Button(StringConstants.EMAIL);
		emailBtn.addStyleName("erp-btn erp-primary");
		emailBtn.addClickListener((e) -> {
			// 将该列的信息生成Email
			List<ResourceComponent> resourceComponents = new ArrayList<>();
			for (PriceIndex priceIndex : priceIndexs) {
				if (priceIndex.getId() == null)
					continue;
				// 这里使用ResourceComponent来封装数据
				ResourceComponent resourceComponent = new ResourceComponent();
				TextField textField = textFieldMap.get(propertyName + priceIndex.getId());

				BigDecimal value = textField.getValue().trim().isEmpty() ? null : new BigDecimal(textField.getValue());
				resourceComponent.setValue(value);
				resourceComponent.setPriceComponent(priceIndex);
				resourceComponent.setContractresource(resource);
				resourceComponent.setCreateTime(new Date());
				resourceComponents.add(resourceComponent);
			}

			List<ContractShipmentEvent> loadEvents = contractShipmentEventService.findByContractresourceAndEventId(
					resource, ItemEnum.getInstance().CONTRACT_EVENT_LOADING_QUANTITY.getItem());
			ContractShipmentEvent loadEvent = loadEvents.get(0);

			EmailDataSource emailDataSource = null;
			if (bLDDMapping == null) {
				emailDataSource = emailDataSourceHelper.buildLoadParameterEmailDataSource(resource, resourceComponents,
						loadEvent.getLoadingPort());
			} else {
				emailDataSource = emailDataSourceHelper.buildCIQParameterEmailDataSource(resource, resourceComponents,
						loadEvent.getLoadingPort(), bLDDMapping.getDisportDeclaration().getPort());

			}
			Window window = context.getBean(SendEmailWindow.class, emailDataSource);
			UI.getCurrent().addWindow(window);
		});
		return emailBtn;
	}

	// 创建宣港列、结算列
	private void createDisportColumn(Contractresource resource, Ladingbill ladingbill) {
		// 这里使用提单中的资源
		// Contractresource contractResource =
		// blResourceMappingService.findByLadingbill(ladingbill).getContractResource();
		// 根据出口提单获取相应的宣港
		List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(ladingbill);
		if (bLDDMappings.size() == 0 && actualEvents.size() > 0) {
			NotificationUtil.show("Actual Event Detected But No Disport Event Declared");
		}
		String propertyName = "";
		
		for (BLDDMapping bLDDMapping : bLDDMappings) {
			propertyName = ladingbill.getBlRef() + "|Disport|" + bLDDMapping.getDisportDeclaration().getPort().getName();
			
			String displayName = "|D|"+bLDDMapping.getDisportDeclaration().getPort().getShortname();
			columnNames.add(displayName);
			
			String pName = propertyName;

			disportColumnIds.add(displayName);
			
			table.addGeneratedColumn(displayName, new ColumnGenerator() {
				@Override
				public Object generateCell(Table source, Object itemId, Object columnId) {
					PriceIndex priceIndex = (PriceIndex) itemId;
					// 对于复制，粘贴特殊处理
					if (priceIndex.getId() == null) {
						// 生成复制，粘贴
						GridLayout layout = buildAction(columnId.toString(), pName);
						// 如果是装港，卸港添加邮件功能
						layout.addComponent(buildEmailBtn(columnId.toString(), bLDDMapping));
						return layout;
					}

					if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
						TextField textField = buildTextField(bLDDMapping.getAmount());
						textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);
						
						return buildLabel(columnId.toString(), priceIndex, textField);
					}
					
					ResourceComponent resourceComponent = resourceComponentTemplete.getByComponentNameAndPriceComponent(pName, priceIndex);
					
					if (resourceComponent == null) {
						resourceComponent = new ResourceComponent();
						resourceComponent.setContractresource(resource);
						resourceComponent.setBl(ladingbill);
						resourceComponent.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
						resourceComponent.setPriceComponent(priceIndex);
						resourceComponent.setComponentValueStage(pName);
						resourceComponent.setCreateTime(new Date());
						ResourceComponent disportresourceComponent = resourceComponentService
								.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
										bLDDMapping.getDisportDeclaration().getResource(), ladingbill,
										bLDDMapping.getDisportDeclaration(), priceIndex, null);
						if (disportresourceComponent != null) {
							resourceComponent.setValue(disportresourceComponent.getValue());
						}
					}
					
//					// ERP-545
//					if (resourceComponent.getValue() == null && !isSell) {
//						List<Contractresource> resourceList = contractresourceService.findByCounterpartyResource(resource);
//						for(Contractresource subResource : resourceList) {
//							List<ResourceComponent> componentList = 
//									resourceComponentService.findByContractresourceAndPriceIndex(subResource, priceIndex);
//							for(ResourceComponent component : componentList) {
//								if (component.getComponentValueStage().contains("|Disport|")
//										&& component.getValue() != null) {
//									resourceComponent.setValue(component.getValue());
//									break;
//								}
//							}
//							
//							if (resourceComponent.getValue() != null) {
//								break;
//							}
//						}
//					}

					TextField textField = buildTextField(resourceComponent, pName);
					textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);
					
					String name = resourceComponent.getComponentValueStage()
							.substring(resourceComponent.getComponentValueStage().indexOf("|") + 1);
					nameMap.put(name + "|" + resourceComponent.getPriceComponent().getId(), textField);

					return buildLabel(columnId.toString(), priceIndex, textField);
				}
			});

			for (ContractShipmentEvent actualEvent : actualEvents) {
				propertyName = ladingbill.getBlRef() + "|" + actualEvent.getEventName() + "|"
						+ bLDDMapping.getDisportDeclaration().getPort().getName();
				
				String displayResultName = "|" + actualEvent.getEventName() + "|"+
						bLDDMapping.getDisportDeclaration().getPort().getShortname();
				columnNames.add(displayResultName);
				
				String ppName = propertyName;
				
				if (actualEvent.getEventId().getId().intValue() == ItemConstants.ITEM_SGS_RESULTS) {
					disportGSGMap.put(bLDDMapping.getDisportDeclaration().getPort().getName(), displayResultName);
					disportGSGColumnIds.add(displayResultName);
				}
				
				table.addGeneratedColumn(displayResultName, new ColumnGenerator() {
					@Override
					public Object generateCell(Table source, Object itemId, Object columnId) {
						PriceIndex priceIndex = (PriceIndex) itemId;
						// 对于复制，粘贴特殊处理
						if (priceIndex.getId() == null) {
							return buildAction(columnId.toString(), ppName);
						}

						if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
							TextField textField = buildTextField(null);
							textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);
							
							if (actualEvent.getEventId().getId().intValue() == ItemConstants.ITEM_SGS_RESULTS) {
								return buildLabel(columnId.toString(), priceIndex, textField);
							} else {
								return textField;
							}
						}
						

						ResourceComponent resourceComponent = resourceComponentTemplete.getByComponentNameAndPriceComponent(ppName, priceIndex);
						
						if (resourceComponent == null) {
							resourceComponent = new ResourceComponent();
							resourceComponent.setContractresource(resource);
							resourceComponent.setBl(ladingbill);
							resourceComponent.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
							resourceComponent.setPriceComponent(priceIndex);
							resourceComponent.setComponentValueStage(ppName);
							resourceComponent.setEvent(actualEvent);
							resourceComponent.setCreateTime(new Date());
						}

						if (resourceComponent.getValue() == null && !isSell) {
							List<Contractresource> resourceList = contractresourceService.findByCounterpartyResource(resource);
							for(Contractresource subResource : resourceList) {
								List<ResourceComponent> componentList = 
										resourceComponentService.findByContractresourceAndPriceIndex(subResource, priceIndex);
								for(ResourceComponent component : componentList) {
									if (component.getComponentValueStage().contains("|SGS Results|") && component.getDisportDeclaration().getId().intValue() == resourceComponent.getDisportDeclaration().getId().intValue()
											&& component.getValue() != null) {
										resourceComponent.setValue(component.getValue());
										break;
									}
								}
								
								if (resourceComponent.getValue() != null) {
									break;
								}
							}
						}

						if (resourceComponent.getId() == null || resourceComponent.getValue() == null) {
							ResourceComponent resourcecomponentEventCIQ = resourceComponentService
									.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(resource,
											ladingbill, bLDDMapping.getDisportDeclaration(), priceIndex, null);
							if (resourcecomponentEventCIQ != null && resourcecomponentEventCIQ.getValue() != null) {
								resourceComponent.setValue(resourcecomponentEventCIQ.getValue());
							}
						}
						
						TextField textField = buildTextField(resourceComponent, ppName);
						textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);
						
						String name = resourceComponent.getComponentValueStage()
								.substring(resourceComponent.getComponentValueStage().indexOf("|") + 1);
						nameMap.put(name + "|" + resourceComponent.getPriceComponent().getId(), textField);
						
						
						if (actualEvent.getEventId().getId().intValue() == ItemConstants.ITEM_SGS_RESULTS) {
							return buildLabel(columnId.toString(), priceIndex, textField);
						} else {
							return textField;
						}
					}
				});
			}
		}
	}

	// 创建保税区列、结算列
	private void createFTZDisportColumn(Contractresource resource, Ladingbill ladingbill) {
		// 这里使用提单中的资源
		String propertyName = "";

		for (ContractShipmentEvent ftzEvent : ftzEvents) {
			propertyName = ladingbill.getBlRef() + "|FTZPort|" + ftzEvent.getUnloadingPort().getName();
			String displayName = propertyName.replace(ftzEvent.getUnloadingPort().getName(),
					ftzEvent.getUnloadingPort().getShortname());
			columnNames.add(displayName);
			String pName = propertyName;

			disportColumnIds.add(displayName);
			table.addGeneratedColumn(displayName, new ColumnGenerator() {

				@Override
				public Object generateCell(Table source, Object itemId, Object columnId) {
					PriceIndex priceIndex = (PriceIndex) itemId;
					// 对于复制，粘贴特殊处理
					if (priceIndex.getId() == null) {
						// 生成复制，粘贴
						GridLayout layout = buildAction(columnId.toString(), pName);
						return layout;
					}

					if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
						TextField textField = buildTextField(new BigDecimal(0));
						textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);
						return buildLabel(columnId.toString(), priceIndex, textField);
					}
					ResourceComponent resourceComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resource, pName, priceIndex);

					if (resourceComponent == null) {
						resourceComponent = new ResourceComponent();
						resourceComponent.setContractresource(resource);
						resourceComponent.setBl(ladingbill);
						resourceComponent.setEvent(ftzEvent);
						resourceComponent.setPriceComponent(priceIndex);
						resourceComponent.setComponentValueStage(pName);
						resourceComponent.setCreateTime(new Date());
						ResourceComponent disportresourceComponent = resourceComponentService
								.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(resource,
										ladingbill, null, priceIndex, ftzEvent);
						if (disportresourceComponent != null) {
							resourceComponent.setValue(disportresourceComponent.getValue());
						}
					}

					TextField textField = buildTextField(resourceComponent, pName);
					String name = resourceComponent.getComponentValueStage()
							.substring(resourceComponent.getComponentValueStage().indexOf("|") + 1);
					nameMap.put(name + "|" + resourceComponent.getPriceComponent().getId(), textField);

					textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);

					return buildLabel(columnId.toString(), priceIndex, textField);
				}
			});

			for (ContractShipmentEvent actualEvent : actualEvents) {
				propertyName = ladingbill.getBlRef() + "|FTZ" + actualEvent.getEventName() + "|"
						+ ftzEvent.getUnloadingPort().getName();
				String displayResultName = propertyName.replace(ftzEvent.getUnloadingPort().getName(),
						ftzEvent.getUnloadingPort().getShortname());
				columnNames.add(displayResultName);
				String ppName = propertyName;
				table.addGeneratedColumn(displayResultName, new ColumnGenerator() {
					@Override
					public Object generateCell(Table source, Object itemId, Object columnId) {
						PriceIndex priceIndex = (PriceIndex) itemId;
						// 对于复制，粘贴特殊处理
						if (priceIndex.getId() == null) {
							return buildAction(columnId.toString(), ppName);
						}

						if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
							TextField textField = buildTextField(null);
							textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);
							return textField;
						}
						ResourceComponent resourceComponent = resourceComponentService
								.findByContractresourceAndComponentNameAndPriceComponent(resource, ppName, priceIndex);
						if (resourceComponent == null) {
							resourceComponent = new ResourceComponent();
							resourceComponent.setContractresource(resource);
							resourceComponent.setBl(ladingbill);
							resourceComponent.setPriceComponent(priceIndex);
							resourceComponent.setComponentValueStage(ppName);
							resourceComponent.setEvent(actualEvent);
						}

						if (resourceComponent.getId() == null || resourceComponent.getValue() == null) {
							ResourceComponent resourcecomponentEventCIQ = resourceComponentService
									.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(resource,
											ladingbill, null, priceIndex, actualEvent);
							if (resourcecomponentEventCIQ != null && resourcecomponentEventCIQ.getValue() != null) {
								resourceComponent.setValue(resourcecomponentEventCIQ.getValue());
							}
						}
						TextField textField = buildTextField(resourceComponent, ppName);
						String name = resourceComponent.getComponentValueStage()
								.substring(resourceComponent.getComponentValueStage().indexOf("|") + 1);
						nameMap.put(name + "|" + resourceComponent.getPriceComponent().getId(), textField);
						textFieldMap.put(columnId.toString() + priceIndex.getId(), textField);
						return textField;
					}
				});
			}
		}
	}

	private HorizontalLayout buildLabel(String columnId, PriceIndex priceIndex, TextField textField) {
		varianceMap.put(columnId.toString() + priceIndex.getComponentCode(), textField);

		Label varianceLabel = new Label("0.00");
		varianceLabels.put(columnId.toString() + priceIndex.getComponentCode(), varianceLabel);

		Label percentLabel = new Label("%");

		HorizontalLayout layout = new HorizontalLayout();
		layout.setWidth("100%");
		layout.setSpacing(true);

		layout.addComponents(textField, varianceLabel, percentLabel);
		layout.setComponentAlignment(textField, Alignment.MIDDLE_LEFT);
		layout.setComponentAlignment(varianceLabel, Alignment.MIDDLE_CENTER);
		layout.setComponentAlignment(percentLabel, Alignment.MIDDLE_RIGHT);
		layout.setExpandRatio(textField, 6);
		layout.setExpandRatio(varianceLabel, 2);
		layout.setExpandRatio(percentLabel, 1);

		return layout;
	}

	private void createPriceIndex() {
		String propertyName = "priceIndex";
		columnNames.add(propertyName);
		table.setColumnHeader(propertyName, "Parameter");
		table.addGeneratedColumn(propertyName, new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceIndex priceIndex = (PriceIndex) itemId;

				// 复制、删除，做特殊处理
				if (priceIndex.getId() == null) {
					return null;
				}

//				BeanItemContainer<PriceIndex> priceIndexContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
//				priceIndexContainer.addAll(priceIndexList);
//				ComboBox priceIndexComboBox = new ComboBox();
//				priceIndexComboBox.setEnabled(false);
//				priceIndexComboBox.setContainerDataSource(priceIndexContainer);
//				priceIndexComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
//				priceIndexComboBox.setItemCaptionPropertyId("componentCode");
//				priceIndexComboBox.setValue(priceIndex);
//				return priceIndexComboBox;
				return new Label(priceIndex.getComponentCode());
			}
		});
	}

	// 动态生成表格的列
	private void initTable(Contractresource resource, Ladingbill ladingbill) {
		nameMap.clear();
		textFieldMap.clear();
		varianceMap.clear();
		loadColumnId = "";
		disportColumnIds.clear();
		disportGSGMap.clear();
		disportGSGColumnIds.clear();
		varianceLabels.clear();

		createPriceIndex();

		// 合同类型：买盘、卖盘
		isSell = resource.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
		
		// 生成装港列
		createLoadColumn(resource, ladingbill);
		
		if (isSell) {// 卖盘
			createDisportColumn(resource, ladingbill);
		} else {// 买盘
			// 获取买盘提单对应的出口提单
			createFTZDisportColumn(resource, ladingbill);
			List<Ladingbill> ladingbills = blMappingService.findByParentBL(ladingbill);
			for (Ladingbill templadingbill : ladingbills) {
				createDisportColumn(resource, templadingbill);
			}
		}
		table.setVisibleColumns(columnNames.toArray());

	}

	// 初始化数据
	private void initTableData(Contractresource resource, Ladingbill ladingbill) {

		columnNames.clear();
		priceIndexs.clear();
		container.removeAllItems();

		// 获取合同事件
		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);
		
		ContractShipmentEvent contractShipEvent = contractShipmentEventService
				.findByContractAndEventId(resource.getContract(), contractEvent);
		
		List<ResourceComponent> resourceComponents = resourceComponentService.findByContractresourceAndEvent(resource,
				contractShipEvent);

		// 将提单类型的去掉
		for (ResourceComponent resourceComponent : resourceComponents) {
			PriceIndex priceIndex = resourceComponent.getPriceComponent();
			if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
				continue;
			}
			priceIndexs.add(resourceComponent.getPriceComponent());
		}
		
		// 找到提单的资源组成
		PriceIndex blPriceIndex = priceIndexService.findById(ItemConstants.PRICE_COMPONENT_BL);
		priceIndexs.add(0, blPriceIndex);

		// 添加一个空的记录用来生成，复制、粘贴按钮
		PriceIndex nullPriceIndex = new PriceIndex();
		priceIndexs.add(nullPriceIndex);

		// 在向Table中方数据之前处理当前商品可用的典型值
		List<CommodityTypicalValue> commodityTypicalValues = commodityTypicalValueService
				.findByCommodityId(resource.getCommodityId());
		for (CommodityTypicalValue commodityTypicalValue : commodityTypicalValues) {
			typicalValueMap.put(commodityTypicalValue.getPriceComponent(), commodityTypicalValue);
		}

		try{
			specialSort(this.priceIndexs);
		}catch(Exception e){
			logger.info(e.getMessage());
		}
		
		container.addAll(this.priceIndexs);
		table.setPageLength(container.size());
	}

	private static void specialSort(List<PriceIndex> priceIndexs) {
		List<PriceIndex> targetPriceIndexs = new ArrayList<>();

		priceIndexs.stream().filter((priceIndex) -> {
			return priceIndex.getComponentCode().equals("BL/Declare MT");
		}).findFirst().ifPresent((priceIndex) -> {
			targetPriceIndexs.add(priceIndex);
		});
		
		priceIndexs.stream().filter((priceIndex) -> {
			return priceIndex.getComponentCode().equals("DMT");
		}).findFirst().ifPresent((priceIndex) -> {
			targetPriceIndexs.add(priceIndex);
		});

		priceIndexs.stream().filter((priceIndex) -> {
			return priceIndex.getComponentCode().equals("WMT");
		}).findFirst().ifPresent((priceIndex) -> {
			targetPriceIndexs.add(priceIndex);
		});

		priceIndexs.removeAll(targetPriceIndexs);
		targetPriceIndexs.addAll(priceIndexs);
		priceIndexs.clear();
		priceIndexs.addAll(targetPriceIndexs);
	}

	// 根据合同类型显示标题
	private void setPanelCaption(Ladingbill ladingbill) {
		panel.setHeader("LadingBill:" + ladingbill.getBlRef());
	}

	// 当数值发生变化后更新差额，注意该方法必须在界面被渲染后才可调用，因此重写了Component的attach()方法。
	private void updateVarianceLoad() {

		logger.debug("updateVariance1...");

		for (PriceIndex priceIndex : priceIndexs) {

			// 对于某指标，获取其装港，以及装港对应的所有卸港值，并计算
			TextField loadTextField = varianceMap.get(loadColumnId + priceIndex.getComponentCode());
			if (loadTextField == null)
				continue;

			BigDecimal loadValue = new BigDecimal("0");
			if (loadTextField.getValue() != null && !loadTextField.getValue().isEmpty() && NumberUtils.isFloatNumber(loadTextField.getValue()))
				loadValue = new BigDecimal(loadTextField.getValue());

			for (String disportColumnId : disportColumnIds) {

				TextField disportTextField = varianceMap.get(disportColumnId + priceIndex.getComponentCode());
				BigDecimal disportValue = new BigDecimal("0");
				if (disportTextField.getValue() != null && !disportTextField.getValue().isEmpty())
					disportValue = new BigDecimal(disportTextField.getValue());

				// 计算：（卸港-装港）/装港，并转换称百分数
				BigDecimal value = new BigDecimal("0");
				if (priceIndex.getId() == ItemConstants.PRICE_INDEX_WMT
						|| priceIndex.getId() == ItemConstants.PRICE_INDEX_DMT) {
					if (loadValue.compareTo(new BigDecimal("0"))!=0) {
						value = disportValue.subtract(loadValue).multiply(new BigDecimal("100"))
								.divide(loadValue, 4, BigDecimal.ROUND_HALF_EVEN);
					}
				} else {
					value = disportValue.subtract(loadValue);
				}

				Label varianceLabel = varianceLabels.get(disportColumnId + priceIndex.getComponentCode());
				varianceLabel.setValue(FormatUtil.formatBigDecimal(value));
			}

		}
	}
	
	// 当数值发生变化后更新差额，注意该方法必须在界面被渲染后才可调用，因此重写了Component的attach()方法。
	private void updateVarianceCIQ() {

		logger.debug("updateVariance2...");

		for (PriceIndex priceIndex : priceIndexs) {

			for (String disportColumnId : disportColumnIds) {
				// 对于某指标，获取CIQ值，并计算
				TextField disportTextField = varianceMap.get(disportColumnId + priceIndex.getComponentCode());
				BigDecimal disportValue = new BigDecimal("0");
				if (disportTextField!=null && disportTextField.getValue() != null && !disportTextField.getValue().isEmpty()){
					disportValue = new BigDecimal(disportTextField.getValue());
				}else{
					continue;
				}
				
				String disport = disportColumnId.replace("|D|", "");
				String disportGSGColumnId = disportGSGMap.get(disport);
				
				// 对于某指标，获取GSG值，并计算
				TextField disportGSGTextField = varianceMap.get(disportGSGColumnId + priceIndex.getComponentCode());
				BigDecimal disportGSGValue = new BigDecimal("0");
				if (disportGSGTextField!=null && disportGSGTextField.getValue() != null && !disportGSGTextField.getValue().isEmpty())
					disportGSGValue = new BigDecimal(disportGSGTextField.getValue());

				// 计算：（卸港-装港）/装港，并转换称百分数
				BigDecimal value = new BigDecimal("0");
				if (priceIndex.getId() == ItemConstants.PRICE_INDEX_WMT
						|| priceIndex.getId() == ItemConstants.PRICE_INDEX_DMT) {
					if (!disportValue.equals(new BigDecimal("0")))
						value = disportGSGValue.subtract(disportValue).multiply(new BigDecimal("100"))
								.divide(disportValue, 2, BigDecimal.ROUND_HALF_EVEN);
				} else {
					value = disportGSGValue.subtract(disportValue);
				}

				Label varianceLabel = varianceLabels.get(disportGSGColumnId + priceIndex.getComponentCode());
				if(varianceLabel!=null)
					varianceLabel.setValue(FormatUtil.formatBigDecimal(value));
			}

		}
	}

	// 当湿吨、水份发生变化时，动态计算干吨；而干吨发生变化时，不会反过来影响湿吨、水份
	private void updateDmt(PriceIndex priceIndex, TextField textField) {
		int index = 0;
		switch (priceIndex.getId()) {
		case ItemConstants.PRICE_INDEX_WMT:
			index = wmtTextFields.indexOf(textField);
			break;
		case ItemConstants.PRICE_INDEX_Moisture:
			index = moistureTextFields.indexOf(textField);
			break;
		default:
			// 干吨给排除掉
			return;
		}

		if(moistureTextFields.size()==0)
			return;
		
		TextField dmtTextField = dmtTextFields.get(index);
		TextField wmtTextField = wmtTextFields.get(index);
		TextField moistureTextField = moistureTextFields.get(index);

		if (moistureTextField != null && wmtTextField.getValue()!=null) {
			BigDecimal moistureValue = new BigDecimal(0);
			BigDecimal wmtValue = new BigDecimal(0);
			BigDecimal dmtValue = new BigDecimal(0);

			if (!StringUtils.isTrimEmpty(wmtTextField.getValue()) && wmtTextField.getValue().matches("^\\d+(.\\d*)?$"))
				wmtValue = new BigDecimal(wmtTextField.getValue().replaceAll(",", ""));

			// 获取水份组件

			if (moistureTextField.getValue()!=null&&!StringUtils.isTrimEmpty(moistureTextField.getValue())
					&& moistureTextField.getValue().matches("^\\d+(.\\d*)?$"))
				moistureValue = new BigDecimal(moistureTextField.getValue().replaceAll(",", ""));

			dmtValue = new BigDecimal(100).subtract(moistureValue);
			dmtValue = wmtValue.multiply(dmtValue).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
			
			if(dmtValue!=null)
				dmtTextField.setValue(dmtValue.toString());

		}

	}

	public BigDecimal getWmtValue() {
		if (wmtLoadTextField != null && !wmtLoadTextField.getValue().trim().isEmpty()) {
			return new BigDecimal(wmtLoadTextField.getValue().trim());
		}
		return new BigDecimal("0");
	}

	public BigDecimal getDmtValue() {
		if (dmtLoadTextField != null && !dmtLoadTextField.getValue().trim().isEmpty()) {
			return new BigDecimal(dmtLoadTextField.getValue().trim());
		}
		return new BigDecimal("0");
	}

	public BigDecimal getCiqWmtValue() {
		BigDecimal value = new BigDecimal("0");
		for (TextField textField : ciqWmtTextFieldList) {
			if (!textField.getValue().trim().isEmpty()) {
				value = value.add(new BigDecimal(textField.getValue().trim()));
			}
		}
		return value;
	}

	public BigDecimal getCiqDmtValue() {
		BigDecimal value = new BigDecimal("0");
		for (TextField textField : ciqDmtTextFieldList) {
			if (!textField.getValue().trim().isEmpty()) {
				value = value.add(new BigDecimal(textField.getValue().trim()));
			}
		}
		return value;
	}
	
	public BigDecimal getActualWmtValue() {
		BigDecimal value = new BigDecimal("0");
		for (TextField textField : actualWmtTextFieldList) {
			if (!textField.getValue().trim().isEmpty()) {
				value = value.add(new BigDecimal(textField.getValue().trim()));
			}
		}
		return value;
	}

	public BigDecimal getActualDmtValue() {
		BigDecimal value = new BigDecimal("0");
		for (TextField textField : actualDmtTextFieldList) {
			if (!textField.getValue().trim().isEmpty()) {
				value = value.add(new BigDecimal(textField.getValue().trim()));
			}
		}
		return value;
	}

	public void setbLSummary(BLSummary bLSummary) {
		this.bLSummary = bLSummary;
	}

	public void setContractParameter(ContractParameter contractParameter) {
		this.contractParameter = contractParameter;
	}

	public void checkRangeByPriceIndex(PriceIndex priceIndex) {
		Set<Entry<String, TextField>> entrys = textFieldMap.entrySet();
		for (Entry<String, TextField> entry : entrys) {
			String key = entry.getKey();
			TextField textField = entry.getValue();
			if (key.endsWith(priceIndex.getId().toString())) {
				checkRangeValue(textField, priceIndex);
			}

		}
	}

}
