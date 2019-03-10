package com.bpt.ui.view.manage.priceindex.create;

import java.util.List;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceIndex;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.view.manage.priceindex.PriceIndexManageView;
import com.bpt.util.NotificationUtil;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

/**
 * @author 周昌旭
 * PriceIndex 的新增编辑界面
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddPriceIndexWindow extends Window {	
	private TextField nameValue;
	private TextField codeValue;
	private TextField descriptionValue;
	private TextField fullNameValue;
	private TextField shipValue;
	private TextField sortValue;
	private TextField pdfFileNameValue;
	private TextField pdfFilePathValue;
	private TextField precisionValue;
	private ComboBox conponentTypeValue;

	private Button submit;
	private PriceIndex priceIndex;

	@Autowired
	private PriceIndexService priceIndexService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ItemGroupService itemGroupService;
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {

		submit.addClickListener(e -> {
			//submit.setEnabled(false);

			if(priceIndex==null){
				priceIndex = new PriceIndex();
			}

			if (nameValue.getValue() == null || nameValue.getValue().equals("")) {
				NotificationUtil.error("component Name can not be null.");
				return;
			}		

			if (conponentTypeValue.getValue() == null) {
				NotificationUtil.error("Component Type Type can not be null.");
				return;
			}
			
			if(testTxt()==true){
				if(nameValue.getValue() !=null)
					priceIndex.setComponentName(nameValue.getValue());
				if (codeValue.getValue() != null)
					priceIndex.setComponentCode(codeValue.getValue());

				if (descriptionValue.getValue() != null)
					priceIndex.setComponentDesc(descriptionValue.getValue());

				if (fullNameValue.getValue() != null)
					priceIndex.setComponentFullName(fullNameValue.getValue());

				if (conponentTypeValue.getValue() !=null)
					priceIndex.setComponentType((Item) conponentTypeValue.getValue());

				if (sortValue.getValue() !=null && !sortValue.getValue().equals(""))
					priceIndex.setSort(Integer.valueOf(sortValue.getValue()));

				if (shipValue.getValue() !=null && !shipValue.getValue().equals(""))
					priceIndex.setShip(Integer.valueOf(shipValue.getValue()));
				
				priceIndex.setPdfFileName(pdfFileNameValue.getValue());
				
				priceIndex.setPdfPathDescription(pdfFilePathValue.getValue());
				
				if(precisionValue.getValue()!=null && !precisionValue.getValue().equals("")) {
					priceIndex.setPrecision(Integer.valueOf(precisionValue.getValue()));
				}

				priceIndexService.save(priceIndex);

				commitAfter();
			}
			
		});

	}
    // 验证输入框
	private Boolean testTxt() {		
		String txt="^[1-9]\\d*$";	
		if(shipValue.getValue()!=null && !shipValue.getValue().equals("")){				
			if(!shipValue.getValue().matches(txt)){
				NotificationUtil.error("Please enter a positive integer in ship");
				return false;
			}	
		}
		if(sortValue.getValue()!=null && !sortValue.getValue().equals("")){				
			if(!sortValue.getValue().matches(txt)){
				NotificationUtil.error("Please enter a positive integer in sort");
				return false;
			}	
		}
		if(precisionValue.getValue()!=null && !precisionValue.getValue().equals("")){				
			if(!precisionValue.getValue().matches(txt)){
				NotificationUtil.error("Please enter a positive integer in precision");
				return false;
			}	
		}
		return true;
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("500");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 11);
		gridLayout.addStyleName("erp-form");
		mainLayout.addComponents(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		// name
		Label nameLabel = new Label(StringConstants.COMPONENT_NAME);
		nameLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(nameLabel, 0, 0);
		nameValue = new TextField();
		nameValue.addStyleName("erp-form-control");
		gridLayout.addComponent(nameValue, 1, 0);
		// code
		Label code = new Label(StringConstants.COMPONENT_CODE);
		code.addStyleName("erp-form-label");
		gridLayout.addComponent(code, 0, 1);
		codeValue = new TextField();
		codeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(codeValue, 1, 1);
		// desc
		Label desc = new Label(StringConstants.COMPONENT_DESC);
		desc.addStyleName("erp-form-label");
		gridLayout.addComponent(desc, 0, 2);
		descriptionValue = new TextField();
		descriptionValue.addStyleName("erp-form-control");
		gridLayout.addComponent(descriptionValue, 1, 2);

		// full name
		Label fullName = new Label(StringConstants.COMPONENT_FULL_NAME);
		fullName.addStyleName("erp-form-label");
		gridLayout.addComponent(fullName, 0, 3);
		fullNameValue = new TextField();
		fullNameValue.addStyleName("erp-form-control");
		gridLayout.addComponent(fullNameValue, 1, 3);

		// 账户类型
		Label type = new Label(StringConstants.COMPONENT_TYPE);
		type.addStyleName("erp-form-label");
		gridLayout.addComponent(type, 0, 4);

		conponentTypeValue = new ComboBox();
		conponentTypeValue.addStyleName("erp-form-control");

		ItemGroup group = itemGroupService.findByName(ItemGroupConst.Price_Component_Type);
		List<Item> priceComponentList = itemService.findByItemGroup(group);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(priceComponentList);
		gridLayout.addComponent(conponentTypeValue, 1, 4);
		conponentTypeValue.setContainerDataSource(currencyValueContainer);
		conponentTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		conponentTypeValue.setItemCaptionPropertyId("name");
		conponentTypeValue.setNullSelectionAllowed(false);

		Label ship = new Label(StringConstants.Ship);
		ship.addStyleName("erp-form-label");
		gridLayout.addComponent(ship, 0, 5);
		shipValue = new TextField();
		shipValue.addStyleName("erp-form-control");
		gridLayout.addComponent(shipValue, 1, 5);		

		Label sort = new Label(StringConstants.SORT);
		sort.addStyleName("erp-form-label");
		gridLayout.addComponent(sort, 0, 6);
		sortValue = new TextField();
		sortValue.addStyleName("erp-form-control");
		gridLayout.addComponent(sortValue, 1, 6);
		
		Label pdfFileName = new Label(StringConstants.pdfFileName);
		pdfFileName.addStyleName("erp-form-label");
		gridLayout.addComponent(pdfFileName, 0, 7);
		pdfFileNameValue = new TextField();
		pdfFileNameValue.addStyleName("erp-form-control");
		gridLayout.addComponent(pdfFileNameValue, 1, 7);
		
		Label pdfFilePath = new Label(StringConstants.pdfPathDesc);
		pdfFilePath.addStyleName("erp-form-label");
		gridLayout.addComponent(pdfFilePath, 0, 8);
		pdfFilePathValue = new TextField();
		pdfFilePathValue.addStyleName("erp-form-control");
		gridLayout.addComponent(pdfFilePathValue, 1, 8);
		
		Label precision = new Label(StringConstants.PRECISION);
		precision.addStyleName("erp-form-label");
		gridLayout.addComponent(precision, 0, 9);
		precisionValue = new TextField();
		precisionValue.addStyleName("erp-form-control");
		gridLayout.addComponent(precisionValue, 1, 9);
		
		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	}

	// 提交后关闭
	public void commitAfter() {
		close();
		UI.getCurrent().getNavigator().navigateTo(PriceIndexManageView.PRICE_INDEX_MANAGE_VIEW);
		PriceIndexManageView view = (PriceIndexManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.updateData();
	}

	public void initEditPriceIndex(PriceIndex priceIndex) {
		this.priceIndex = priceIndex;

		if (priceIndex.getComponentName() != null) {
			nameValue.setValue(priceIndex.getComponentName());
		}else{
			nameValue.setValue("");
		}

		if (priceIndex.getComponentFullName() != null){
			fullNameValue.setValue(priceIndex.getComponentFullName());
		}else{
			fullNameValue.setValue("");
		}			

		if (priceIndex.getComponentCode() != null){
			codeValue.setValue(priceIndex.getComponentCode());
		}else{
			codeValue.setValue("");
		}			

		if(priceIndex.getComponentDesc() !=null){
			descriptionValue.setValue(priceIndex.getComponentDesc());
		}else{
			descriptionValue.setValue("");
		}	

		if(priceIndex.getShip() !=null){
			shipValue.setValue(priceIndex.getShip().toString());
		}else{
			shipValue.setValue("");
		}	

		if(priceIndex.getSort() !=null){
			sortValue.setValue(priceIndex.getSort().toString());
		}else{
			sortValue.setValue("");
		}	

		if(priceIndex.getComponentType() !=null){
			conponentTypeValue.setValue(priceIndex.getComponentType());		
		}
		
		if(priceIndex.getPdfFileName()!=null) {
			pdfFileNameValue.setValue(priceIndex.getPdfFileName());
		}
		
		if(priceIndex.getPdfPathDescription()!=null) {
			pdfFilePathValue.setValue(priceIndex.getPdfPathDescription());
			
		}
		
		if(priceIndex.getPrecision()!=null) {
			precisionValue.setValue(priceIndex.getPrecision().toString());
		}
	}

}
