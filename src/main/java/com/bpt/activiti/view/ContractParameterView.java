package com.bpt.activiti.view;
 
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.activiti.listener.UpdateStatusListinerImpl;
import com.bpt.entity.BLDDMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Property;
import com.vaadin.v7.data.Property.ValueChangeEvent;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.server.Page;
import com.vaadin.shared.Position;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Notification;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
 
@SuppressWarnings({ "serial", "deprecation" })
@Component
@UIScope
public class ContractParameterView extends CustomComponent {
 
    private Contract contract;
 
    private ContractresourceService contractresourceService;
 
    private CommodityTypicalValueService commodityTypicalValueService;
 
    private ContractShipmentEventService contractShipmentEventService;
 
    private ResourceComponentService resourceComponentService;
 
    private PriceIndexService priceComponentService;
 
    private BLResourceMappingService blResourceMappingService;
 
    private BLDDMappingService blDDMappingService;
 
    private BillLadingService billLadingService;
    
    private DisportDeclarationService disportDeclarationService;
    
    private BLMappingService blMappingService;
    
    private ItemService itemService;
 
    private Boolean isSell;
 
    private final Logger logger = LoggerFactory.getLogger(UpdateStatusListinerImpl.class);
    
    // 主布局
    private VerticalLayout mainLayout;
    // 标记更新
    private Set<String> loadCol = new HashSet<String>();
    private Set<String> updateCol = new HashSet<String>();
    private boolean updating = false;
 
    public ContractParameterView(@Autowired ApplicationContext context) {
        contract = new Contract();
 
        contractresourceService = context.getBean(ContractresourceService.class);
 
        commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);
 
        contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
 
        priceComponentService = context.getBean(PriceIndexService.class);
 
        resourceComponentService = context.getBean(ResourceComponentService.class);
 
        blResourceMappingService = context.getBean(BLResourceMappingService.class);
 
        blDDMappingService = context.getBean(BLDDMappingService.class);
        
        blMappingService = context.getBean(BLMappingService.class); 
 
        itemService = context.getBean(ItemService.class);
        
        billLadingService = context.getBean(BillLadingService.class);
        
        disportDeclarationService = context.getBean(DisportDeclarationService.class);
 
        setCaption(StringConstants.Parameter);
        setSizeFull();
 
        // 主布局
        mainLayout = new VerticalLayout();
        mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
        mainLayout.setSizeFull();
        mainLayout.setSpacing(true);
        setCompositionRoot(mainLayout);
    }
 
    public void initDate(Contract contract) {
    	
    	logger.info("StartViewParameter");
        
        if(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted || contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost ){
            this.setEnabled(false);
        }else{
            this.setEnabled(true);
        }
        
 
        DecimalFormat df = new DecimalFormat("##.###");
 
        this.contract = contract;
 
        if (contract.getRoleId().getId() == 1) {
            isSell = false;
        } else {
            isSell = true;
        }
 
        mainLayout.removeAllComponents();
 
        List<Contractresource> resourceList = contractresourceService.findByContract(contract);
 
        Item contractEvent = new Item();
        contractEvent.setId(ItemConstants.ITEM_CONTRACT);
 
        ContractShipmentEvent contractShipEvent = contractShipmentEventService.findByContractAndEventId(contract,
                contractEvent);
 
        // 标题
        int i = 1;
        for (Contractresource resourceItem : resourceList) {
            // 自定义容器
            ERPPanel panel = new ERPPanel();
            panel.setHeight("");
            panel.setPanelHeight("500");
            panel.setWidth("100%");
            mainLayout.addComponent(panel);
 
            List<ContractShipmentEvent> resourceeventList = null;
 
            Item actualResult = itemService.findById(ItemConstants.ITEM_ACTUAL_RESULTS);
 
            List<ContractShipmentEvent> resulteventList = contractShipmentEventService
                    .findByContractresourceAndEventId(resourceItem, actualResult);
            
            List<Ladingbill> blList = blResourceMappingService.findBLByResource(resourceItem);
            
            if (resourceItem.getCounterpartyResource() != null) {
                resourceeventList = contractShipmentEventService
                        .findByContractAndParamenterUpdateNeed(resourceItem.getCounterpartyResource().getContract(), 1);
            }
 
            if (!isSell) {
                panel.setHeader("Commodity " + i + " Resource Id:" + resourceItem.getResourceRef());
            } else {
                if (resourceItem.getCounterpartyResource() != null) {
                    panel.setHeader("Commodity " + i + " Batch Id:" + resourceItem.getResourceRef() + " Resource Id:"
                            + resourceItem.getCounterpartyResource().getResourceRef());
                } else {
                    panel.setHeader(
                            "Commodity " + i + " Batch Id:" + resourceItem.getResourceRef() + " No Resource Allocate.");
                }
            }
 
            // save按钮
            Button save = new Button(StringConstants.SAVE);
            save.addStyleName("erp-btn erp-dark erp-mr-5");
            panel.addHeaderComponents(save);
            
            // add按钮
            Button addOneRow = new Button(StringConstants.Add_Component);
            addOneRow.addStyleName("erp-btn erp-primary");
            panel.addBottomComponents(addOneRow, null);
 
            if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted) {
                save.setVisible(false);
                addOneRow.setVisible(false);
            }
            
            
            // 表格
            Table table = new Table();
            table.addStyleName("erp-table erp-table-striped erp-mb-10");
            table.setColumnHeader("ParameterName", StringConstants.Parameter_Name);
            table.setColumnHeader("TypicalValue", StringConstants.Contract_Value);
            table.setColumnHeader("MaxValue", StringConstants.Max_Value);
            table.setColumnHeader("MinValue", StringConstants.Min_Value);
 
            // 指标元素
            List<PriceIndex> elementNameList = new Vector();
            Item componentGroup = new Item();
            componentGroup.setId(ItemConstants.ITEM_QUANTITY_COMPONENT);
            elementNameList.addAll(priceComponentService.findByComponentType(componentGroup));
            componentGroup.setId(ItemConstants.ITEM_COMMODITY_COMPONENT);
            elementNameList.addAll(priceComponentService.findByComponentType(componentGroup));
            componentGroup.setId(ItemConstants.ITEM_PHYSICAL_COMPONENT);
            elementNameList.addAll(priceComponentService.findByComponentType(componentGroup));
            
            table.addStyleName("components-inside");
 
            table.addContainerProperty("ParameterName", ComboBox.class, null);
            table.addContainerProperty("TypicalValue", TextField.class, null);
            table.addContainerProperty("MaxValue", TextField.class, null);
            table.addContainerProperty("MinValue", TextField.class, null);
 
            
            List<Object> visableList = new Vector();
            visableList.add("ParameterName");
            visableList.add("TypicalValue");
            visableList.add("MaxValue");
            visableList.add("MinValue");
            
            List<ResourceComponent> typicalComponent = resourceComponentService
                    .findByContractresourceAndEvent(resourceItem, contractShipEvent);
            // 下拉框对象
            List<String> selectList = new ArrayList<String>();
            // 对应的resource event
            List<String> commodityList = new ArrayList<String>();
 
            for (Ladingbill bl : blList) {
                visableList.add(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
                table.addContainerProperty(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName(), TextField.class, null);
                
                loadCol.add(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
                
                if (!isSell) {
                    List<Ladingbill> sellblList = blMappingService.findByParentBL(bl);
                    for (Ladingbill sellbl : sellblList) {
                        List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
                        for(BLDDMapping blDDMap:blDDMapList){
                            visableList.add(sellbl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName());
                            table.addContainerProperty(sellbl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName(), TextField.class, null);
                        }
                    }
                } else {
                        List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(bl);
                        for(BLDDMapping blDDMap:blDDMapList){
                            visableList.add(bl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName());
                            table.addContainerProperty(bl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName(), TextField.class, null);
                        }
                }
                
                for (ContractShipmentEvent resultevent : resulteventList) {
                    visableList.add(bl.getBlRef()+"|"+resultevent.getEventName());
                    table.addContainerProperty(bl.getBlRef()+"|"+resultevent.getEventName(), TextField.class, null);
                }
                
            }
 
            
            int j = 1;
            
            if(blList.size()>0){
                PriceIndex BLsize = priceComponentService.findById(ItemConstants.PRICE_COMPONENT_BL);
                
                ComboBox ParameterNameTypical = new ComboBox();
                BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
                elementName.addAll(elementNameList);
                ParameterNameTypical.setContainerDataSource(elementName);
                ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
                ParameterNameTypical.setItemCaptionPropertyId("componentCode");
                ParameterNameTypical.setValue(BLsize);
                ParameterNameTypical.setEnabled(false);
                
                TextField TypicalValueTypical = new TextField();
                TypicalValueTypical.setEnabled(false);
                
                TextField MaxValueTypical = new TextField();
                MaxValueTypical.setEnabled(false);
                
                TextField MinValueTypical = new TextField();
                MinValueTypical.setEnabled(false);
                
                List<Object> titleListTypical = new Vector();
                titleListTypical.add(ParameterNameTypical);
                titleListTypical.add(TypicalValueTypical);
                titleListTypical.add(MaxValueTypical);
                titleListTypical.add(MinValueTypical);
                
                for (Ladingbill bl : blList) {
                    ResourceComponent resourcecomponentEvent = resourceComponentService
                            .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, bl, null ,
                                    BLsize);
                    TextField oneTextField = new TextField();
                    if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
                        oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
                    else
                        oneTextField.setValue(df.format(bl.getWeight()));
                    titleListTypical.add(oneTextField);
                    
                    oneTextField.addValueChangeListener(e1 -> {
                        if (updating) {
                            if (updateCol.size() == 0) {
                                updating = false;
                            }
                        } else {
                            updating = true;
                            
                            updateCol.addAll(loadCol);
                            updateCol.remove(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
                            
                            updateLoadParameter(table, 0, BLsize, oneTextField.getValue());
                        }
                    });
                    
                    if (!isSell) {
                            List<Ladingbill> sellblList = blMappingService.findByParentBL(bl);
                            for(Ladingbill sellbl:sellblList){
                                List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
                                for(BLDDMapping blDDMap:blDDMapList){
                                    resourcecomponentEvent = resourceComponentService
                                            .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, sellbl, blDDMap.getDisportDeclaration() ,
                                                    BLsize);
                                    TextField oneblTextField = new TextField();
                                    if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
                                        oneblTextField.setValue(df.format(resourcecomponentEvent.getValue()));
                                    else
                                        oneblTextField.setValue(df.format(blDDMap.getAmount()));
                                    titleListTypical.add(oneblTextField);}
                            }
                        
                    } else {
                            List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(bl);
                            for(BLDDMapping blDDMap:blDDMapList){
                                resourcecomponentEvent = resourceComponentService
                                        .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, bl, blDDMap.getDisportDeclaration() ,
                                                BLsize);
                                TextField oneblTextField = new TextField();
                                if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
                                    oneblTextField.setValue(df.format(resourcecomponentEvent.getValue()));
                                else
                                    oneblTextField.setValue(df.format(blDDMap.getAmount()));
                                titleListTypical.add(oneblTextField);
                                }
                        
                    }
                    
                    for(ContractShipmentEvent resultevent : resulteventList){
                        TextField oneResultTextField = new TextField();
                        oneResultTextField.setEnabled(false);
                        titleListTypical.add(oneResultTextField);
                    }
                    
                    
                }
                
                
                Object[] linesTypical = new Object[titleListTypical.size()];
 
                for (int k = 0; k < titleListTypical.size(); k++) {
                    linesTypical[k] = titleListTypical.get(k);
                }
                table.addItem(linesTypical, new Integer(j));
                j++;
                
            }
            
            boolean Moisture = false;
            boolean WMT = false;
            boolean DMT = false;
                
            for (ResourceComponent typicalValue : typicalComponent) {
                if(typicalValue.getPriceComponent().getId() != ItemConstants.PRICE_COMPONENT_BL){
                BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
                elementName.addAll(elementNameList);
                ComboBox ParameterNameTypical = new ComboBox();
                ParameterNameTypical.setContainerDataSource(elementName);
                ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
                ParameterNameTypical.setItemCaptionPropertyId("componentCode");
                ParameterNameTypical.setValue(typicalValue.getPriceComponent());
                ParameterNameTypical.setEnabled(false);
                
                if (typicalValue.getPriceComponent() != null && !StringUtils.isTrimEmpty(typicalValue.getPriceComponent().getComponentCode()))
                    if (typicalValue.getPriceComponent().getComponentCode().toLowerCase().equals("moisture")) {
                        Moisture = true;
                    } else if (typicalValue.getPriceComponent().getComponentCode().toLowerCase().equals("wmt")) {
                        WMT = true;
                    } /*else if (typicalValue.getPriceComponent().getComponentCode().toLowerCase().equals("dmt")) {
                        DMT = true;
                    }*/ else {
                        Moisture = false;
                        WMT = false;
                        DMT = false;
                    }
                
                TextField TypicalValueTypical = new TextField();
                TypicalValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
                        "The Max Value is a BigDecimal and has 1-3 decimal places."));
                if (typicalValue.getValue() != null)
                    TypicalValueTypical.setValue(df.format(typicalValue.getValue()));
                else
                    TypicalValueTypical.setValue("");
                TypicalValueTypical.addValueChangeListener(e1 -> {
                    try {
                        String value = TypicalValueTypical.getValue();
                        String newstr = TypicalValueTypical.getValue().trim().replaceAll(",", "");
 
                        if (!value.equals(newstr)) {
                            TypicalValueTypical.setValue(newstr);
                            return;
                        }
                        
                        TypicalValueTypical.validate();
                        save.setEnabled(true);
 
                    } catch (InvalidValueException e2) {
                        NotificationUtil.error(e2.getMessage());
                        TypicalValueTypical.setValidationVisible(true);
                        save.setEnabled(false);
                    }
                });
 
                TextField MaxValueTypical = new TextField();
                MaxValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
                        "The Max Value is a BigDecimal and has 1-3 decimal places."));
                MaxValueTypical.addValueChangeListener(e1 -> {
                    try {
                        String value = MaxValueTypical.getValue();
                        String newVal = MaxValueTypical.getValue().trim().replaceAll(",", "");
 
                        if (!value.equals(newVal)) {
                            MaxValueTypical.setValue(newVal);
                            return;
                        }
                        
                        MaxValueTypical.validate();
                        save.setEnabled(true);
 
                    } catch (InvalidValueException e2) {
                        NotificationUtil.error(e2.getMessage());
                        MaxValueTypical.setValidationVisible(true);
                        save.setEnabled(false);
                    }
                });
                if (typicalValue != null && typicalValue.getMaxValue() != null)
                    MaxValueTypical.setValue(df.format(typicalValue.getMaxValue()));
                else
                    MaxValueTypical.setValue("");
                
                TextField MinValueTypical = new TextField();
                MinValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
                        "The Max Value is a BigDecimal and has 1-3 decimal places."));
                MinValueTypical.addValueChangeListener(e1 -> {
                    try {
                        String value = MinValueTypical.getValue();
                        String newstr = MinValueTypical.getValue().trim().replaceAll(",", "");
 
                        if (!value.equals(newstr)) {
                            MinValueTypical.setValue(newstr);
                            return;
                        }
 
                        
                        MinValueTypical.validate();
                        save.setEnabled(true);
 
                    } catch (InvalidValueException e2) {
                        NotificationUtil.error(e2.getMessage());
                        MinValueTypical.setValidationVisible(true);
                        save.setEnabled(false);
                    }
                });
 
                if (typicalValue != null && typicalValue.getMinValue() != null)
                    MinValueTypical.setValue(df.format(typicalValue.getMinValue()));
                else
                    MinValueTypical.setValue("");
                
                if (Moisture || WMT) {
                    TypicalValueTypical.addValueChangeListener(e1 -> {
                        CountDWT(table, "TypicalValue");
                    });
                    
                    MaxValueTypical.addValueChangeListener(e1 -> {
                        CountDWT(table, "MaxValue");
                    });
                    
                    MinValueTypical.addValueChangeListener(e1 -> {
                        CountDWT(table, "MinValue");
                    });
                }
 
                List<Object> titleListTypical = new Vector();
                titleListTypical.add(ParameterNameTypical);
                titleListTypical.add(TypicalValueTypical);
                titleListTypical.add(MaxValueTypical);
                titleListTypical.add(MinValueTypical);
                
                int col = 4;
                for (Ladingbill bl : blList) {
                    ResourceComponent resourcecomponentEvent = resourceComponentService
                            .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, bl, null ,
                                    typicalValue.getPriceComponent());
                    TextField oneTextField = new TextField();
                    if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null){
                        oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
                    }else if(typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_WMT){
                        oneTextField.setValue(df.format(bl.getWeight()));
                    }else if(isSell){
                    
                            ResourceComponent resourcecomponentBuyEvent = resourceComponentService
                                    .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem.getCounterpartyResource(), bl, null ,
                                            typicalValue.getPriceComponent());
                            if (resourcecomponentBuyEvent != null && resourcecomponentBuyEvent.getValue() != null){
                                oneTextField.setValue(df.format(resourcecomponentBuyEvent.getValue()));
                            }else{
                                Ladingbill pBLlist = blMappingService.findParentByChildBL(bl);
                                if(pBLlist !=null){
                                    ResourceComponent resourcecomponentPBuyEvent = resourceComponentService
                                            .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem.getCounterpartyResource(), pBLlist, null ,
                                                    typicalValue.getPriceComponent());
                                    if (resourcecomponentPBuyEvent != null && resourcecomponentPBuyEvent.getValue() != null)
                                        oneTextField.setValue(df.format(resourcecomponentPBuyEvent.getValue()));
                                }
                            }
                    }
                    titleListTypical.add(oneTextField);
                    
                    if (Moisture || WMT) {
                        String itemProperty = (String) visableList.get(col);
                        oneTextField.addValueChangeListener(e1 -> {
                            if (updating) {
                                if (updateCol.size() == 0) {
                                    updating = false;
                                }
                            } else {
                                updating = true;
                                
                                updateCol.addAll(loadCol);
                                updateCol.remove(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
                                
                                updateLoadParameter(table, 0, typicalValue.getPriceComponent(), oneTextField.getValue());
                            }
                            
                            if (!updating && updateCol.size() == 0) {
                                CountDWT(table, itemProperty);
                            }
                        });
                    } else {
                        oneTextField.addValueChangeListener(e2 -> {
                            String title = bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName();
                            
                            if (updating) {
                                if (updateCol.size() == 0) {
                                    updating = false;
                                }
                            } else {
                                updating = true;
                                
                                updateCol.addAll(loadCol);
                                updateCol.remove(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
                                
                                updateLoadParameter(table, 0, typicalValue.getPriceComponent(), oneTextField.getValue());
                            }
                        });
                    }
                    
                    col ++;
                    
                    if (!isSell) {
                            List<Ladingbill> sellblList = blMappingService.findByParentBL(bl);
                            for(Ladingbill sellbl:sellblList){
                                List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
                                for(BLDDMapping blDDMap:blDDMapList){
                                     resourcecomponentEvent = resourceComponentService
                                            .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, sellbl, blDDMap.getDisportDeclaration() ,
                                                    typicalValue.getPriceComponent());
                                    TextField oneblTextField = new TextField();
                                    if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null){
                                        oneblTextField.setValue(df.format(resourcecomponentEvent.getValue()));
                                    }else{
                                        BLResourceMapping sellresourceMapping = blResourceMappingService.findByLadingbill(sellbl);
                                        ResourceComponent resourcecomponentSellEvent = resourceComponentService
                                                .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(sellresourceMapping.getContractResource(), sellbl, blDDMap.getDisportDeclaration() ,
                                                        typicalValue.getPriceComponent());
                                        if (resourcecomponentSellEvent != null && resourcecomponentSellEvent.getValue() != null){
                                            oneblTextField.setValue(df.format(resourcecomponentSellEvent.getValue()));
                                        }
                                    }
                                    titleListTypical.add(oneblTextField);
                                    
                                    if (Moisture || WMT) {
                                        String itemProperty = (String) visableList.get(col);
                                        oneblTextField.addValueChangeListener(e1 -> {
                                            CountDWT(table, itemProperty);
                                        });
                                    }
                                    
                                    col ++;
                                }
                            }
                        } else {
                            List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(bl);
                            for (BLDDMapping blDDMap : blDDMapList) {
                                resourcecomponentEvent = resourceComponentService
                                        .findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem,
                                                bl, blDDMap.getDisportDeclaration(), typicalValue.getPriceComponent());
                                TextField oneblTextField = new TextField();
                                if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null){
                                    oneblTextField.setValue(df.format(resourcecomponentEvent.getValue()));
                                }else{
                                    oneblTextField.setValue("");
                                }
                                titleListTypical.add(oneblTextField);
 
                                if (Moisture || WMT) {
                                    String itemProperty = (String) visableList.get(col);
                                    oneblTextField.addValueChangeListener(e1 -> {
                                        CountDWT(table, itemProperty);
                                    });
                                }
                                
                                col ++;
                            }
                        }
                    
                    for(ContractShipmentEvent resultevent : resulteventList){
                         resourcecomponentEvent = resourceComponentService
                                .findByContractresourceAndBlAndEventAndPriceComponent(resourceItem,bl,resultevent,
                                        typicalValue.getPriceComponent());
                        TextField oneResultTextField = new TextField();
                        if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
                            oneResultTextField.setValue(df.format(resourcecomponentEvent.getValue()));
                        else
                            oneResultTextField.setValue("");
                        titleListTypical.add(oneResultTextField);
                        
                        if (Moisture || WMT) {
                            String itemProperty = (String) visableList.get(col);
                            oneResultTextField.addValueChangeListener(e1 -> {
                                CountDWT(table, itemProperty);
                            });
                        }
                        
                        col ++;
                    }
                }
 
                
                Object[] linesTypical = new Object[titleListTypical.size()];
 
                for (int k = 0; k < titleListTypical.size(); k++) {
                    linesTypical[k] = titleListTypical.get(k);
                }
                table.addItem(linesTypical, new Integer(j));
                j++;
                }
            }
 
            List<PriceIndex> addtionItemList;
 
            Object[] title = new Object[visableList.size()];
 
            for (int k = 0; k < visableList.size(); k++) {
                title[k] = visableList.get(k);
            }
 
            table.setVisibleColumns(title);
            panel.addBodyContent(table);
 
            if (isSell) {
                addOneRow.setVisible(false);
            }
            
            addOneRow.addClickListener(e -> {
                ComboBox ParameterNameTypical = new ComboBox();
                BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
                elementName.addAll(elementNameList);
                ParameterNameTypical.setContainerDataSource(elementName);
                ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
                ParameterNameTypical.setItemCaptionPropertyId("componentCode");
                ParameterNameTypical.setNullSelectionAllowed(false);
                TextField TypicalValueTypical = new TextField();
                TextField MaxValueTypical = new TextField();
 
                MaxValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
                        "The Max Value is a BigDecimal and has 1-3 decimal places."));
 
                MaxValueTypical.addValueChangeListener(new Property.ValueChangeListener() {
                    public void valueChange(ValueChangeEvent event) {
                        try {
                            String value = MaxValueTypical.getValue();
                            String newstr = MaxValueTypical.getValue().trim().replaceAll(",", "");
 
                            if (!value.equals(newstr)) {
                                MaxValueTypical.setValue(newstr);
                                return;
                            }
                            
                            MaxValueTypical.validate();
                            save.setEnabled(true);
 
                        } catch (InvalidValueException e2) {
                            NotificationUtil.error(e2.getMessage());
                            MaxValueTypical.setValidationVisible(true);
                            save.setEnabled(false);
                        }
                    }
                });
                TextField MinValueTypical = new TextField();
                MinValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
                        "The Min Value is a BigDecimal and has 1-3 decimal places."));
                MinValueTypical.addValueChangeListener(new Property.ValueChangeListener() {
                    public void valueChange(ValueChangeEvent event) {
                        try {
                            String value = MinValueTypical.getValue();
                            String newstr = MinValueTypical.getValue().trim().replaceAll(",", "");
 
                            if (!value.equals(newstr)) {
                                MinValueTypical.setValue(newstr);
                                return;
                            }
 
                            
                            MinValueTypical.validate();
                            save.setEnabled(true);
 
                        } catch (InvalidValueException e2) {
                            NotificationUtil.error(e2.getMessage());
                            MinValueTypical.setValidationVisible(true);
                            save.setEnabled(false);
                        }
                    }
                });
                List<Object> titleListTypical = new Vector();
                titleListTypical.add(ParameterNameTypical);
                titleListTypical.add(TypicalValueTypical);
                titleListTypical.add(MaxValueTypical);
                titleListTypical.add(MinValueTypical);
 
                for (Ladingbill bl : blList) {
                    TextField oneTextField = new TextField();
                    titleListTypical.add(oneTextField);
                    
                    oneTextField.addValueChangeListener(e1 -> {
                        if (updating) {
                            if (updateCol.size() == 0) {
                                updating = false;
                            }
                        } else {
                            updating = true;
                            
                            updateCol.addAll(loadCol);
                            updateCol.remove(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
                            
                            updateLoadParameter(table, new Integer(table.getItemIds().size()) + 1, null, oneTextField.getValue());
                        }
                    });
                    
                    if (!isSell) {
                            List<Ladingbill> sellblList = blMappingService.findByParentBL(bl);
                            for(Ladingbill sellbl:sellblList){
                                List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
                                for(BLDDMapping blDDMap:blDDMapList){
                                    TextField oneblTextField = new TextField();
                                    titleListTypical.add(oneblTextField);
                                }
                            }
                    } else {
                            List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(bl);
                            for(BLDDMapping blDDMap:blDDMapList){
                                TextField oneblTextField = new TextField();
                                titleListTypical.add(oneblTextField);
                                }
                        
                    }
                    
                    for(ContractShipmentEvent resultevent : resulteventList){
                        TextField oneResultTextField = new TextField();
                        titleListTypical.add(oneResultTextField);
                    }
                    
                    
                }
 
                Object[] linesTypical = new Object[titleListTypical.size()];
 
                for (int k = 0; k < titleListTypical.size(); k++) {
                    linesTypical[k] = titleListTypical.get(k);
                }
                table.addItem(linesTypical, new Integer(table.getItemIds().size()) + 1);
                table.setPageLength(table.getItemIds().size());
            });
            
            save.addClickListener(e -> {});
            
            table.setPageLength(table.getItemIds().size());
            i++;
        }
 
    }
 
    public Contract getContract() {
        return contract;
    }
 
    public void setContract(Contract contract) {
        this.contract = contract;
    }
 
    @SuppressWarnings("rawtypes")
    private void CountDWT(Table table, String itemProperty) {
        int MoistureCol = 0;
        int WMTCol = 0;
        int DMTCol = 0;
        
        for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
            int iid = (Integer) ids.next();
            
            com.vaadin.v7.data.Item item = table.getItem(iid);
            
            ComboBox ParameterName = (ComboBox) (item.getItemProperty("ParameterName").getValue());
            
            if (ParameterName.getValue() != null) {
                PriceIndex priceIndex = (PriceIndex) ParameterName.getValue();
                
                if (priceIndex.getComponentCode().toLowerCase().equals("moisture")) {
                    MoistureCol = iid;
                } else if (priceIndex.getComponentCode().toLowerCase().equals("wmt")) {
                    WMTCol = iid;
                } else if (priceIndex.getComponentCode().toLowerCase().equals("dmt")) {
                    DMTCol = iid;
                }
            }
        }
 
        if (MoistureCol > 0 && WMTCol > 0 && DMTCol > 0) {
            BigDecimal MoistureValue = new BigDecimal(0);
            BigDecimal WMTValue = new BigDecimal(0);
            BigDecimal DMTValue = new BigDecimal(0);
            
            com.vaadin.v7.data.Item DMTItemTmp = table.getItem(DMTCol);
            TextField DMTTmp = (TextField) (DMTItemTmp.getItemProperty(itemProperty).getValue());
            
            com.vaadin.v7.data.Item TypicalItemTmp = table.getItem(WMTCol);
            TextField TypicalTmp = (TextField) (TypicalItemTmp.getItemProperty(itemProperty).getValue());
            if (!StringUtils.isTrimEmpty(TypicalTmp.getValue()) && TypicalTmp.getValue().matches("^\\d+(.\\d*)?$"))
                WMTValue = new BigDecimal(TypicalTmp.getValue().replaceAll(",", ""));
            
            com.vaadin.v7.data.Item MoistureItemTmp = table.getItem(MoistureCol);
            TextField MoistureTmp = (TextField) (MoistureItemTmp.getItemProperty(itemProperty).getValue());
            if (!StringUtils.isTrimEmpty(MoistureTmp.getValue()) && MoistureTmp.getValue().matches("^\\d+(.\\d*)?$"))
                MoistureValue = new BigDecimal(MoistureTmp.getValue().replaceAll(",", ""));
            
            DMTValue = new BigDecimal(100).subtract(MoistureValue);
            DMTValue = WMTValue.multiply(DMTValue).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
            
            DecimalFormat df = new DecimalFormat("######.###");
            DMTTmp.setValue(df.format(DMTValue));
        }
    }
    
    @SuppressWarnings("rawtypes")
    private void updateLoadParameter(Table table, int col, PriceIndex priceIndex, String value) {
        if (ObjectUtils.isEmpty(updateCol)) {
            updating = false;
            return ;
        }
        
        if (col == 0 
                && (priceIndex == null || priceIndex.getId() == null))
            return ;
        
        for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
            int iid = (Integer) ids.next();
            
            com.vaadin.v7.data.Item item = table.getItem(iid);
            
            boolean update = false;
            if (priceIndex != null) {
                ComboBox priceComponentValue = (ComboBox) (item.getItemProperty("ParameterName").getValue());
                
                PriceIndex priceComponent = (PriceIndex) priceComponentValue.getValue();
                
                if (priceIndex.getId().intValue() == priceComponent.getId().intValue()) {
                    update = true;
                }
            }
            
            if (col > 0 && col == iid) {
                update = true;
            }
            
            if (update) {
                Iterator<String> iterator = updateCol.iterator();
                while (iterator.hasNext()) {
                    String title = iterator.next();
                    updateCol.remove(title);
                    
                    if (item.getItemProperty(title) != null) {
                        TextField oneblTextField = (TextField) (item.getItemProperty(title).getValue());
                        oneblTextField.setValue(value);
                    }
                }
                
                break ;
            }
        }
    }
}
