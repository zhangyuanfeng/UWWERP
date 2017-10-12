package com.bpt.ui.view.manage.priceindex;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.PriceIndex;
import com.constant.StringConstants;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

/**
 * @author 周昌旭
 * Price Index 的浏览界面
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowsePriceIndexDetailWindow extends Window {
	private Label nameValue;
	private Label codeValue;
	private Label descriptionValue;
	private Label fullNameValue;
	private Label shipValue;
	private Label sortValue;
	private Label conponentTypeValue;

	public BrowsePriceIndexDetailWindow() {
		super();
		center();
		initUI();

	}
	private void initUI() {
		setModal(true);
		setCaption("Price Index detail");
		setWidth("500");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 7);
		gridLayout.addStyleName("erp-form-view");
		mainLayout.addComponents(gridLayout);
		gridLayout.setSizeFull();
		// name
		Label nameLabel = new Label(StringConstants.COMPONENT_NAME);
		nameLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(nameLabel, 0, 0);
		nameValue = new Label();
		nameValue.addStyleName("erp-form-control");
		gridLayout.addComponent(nameValue, 1, 0);
		// code
		Label code = new Label(StringConstants.COMPONENT_CODE);
		code.addStyleName("erp-control-label");
		gridLayout.addComponent(code, 0, 1);
		codeValue = new Label();
		codeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(codeValue, 1, 1);
		// desc
		Label desc = new Label(StringConstants.COMPONENT_DESC);
		desc.addStyleName("erp-control-label");
		gridLayout.addComponent(desc, 0, 2);
		descriptionValue = new Label();
		descriptionValue.addStyleName("erp-form-control");
		gridLayout.addComponent(descriptionValue, 1, 2);

		// full name
		Label fullName = new Label(StringConstants.COMPONENT_FULL_NAME);
		fullName.addStyleName("erp-control-label");
		gridLayout.addComponent(fullName, 0, 3);
		fullNameValue = new Label();
		fullNameValue.addStyleName("erp-form-control");
		gridLayout.addComponent(fullNameValue, 1, 3);

		// 账户类型
		Label type = new Label(StringConstants.COMPONENT_TYPE);
		type.addStyleName("erp-control-label");
		gridLayout.addComponent(type, 0, 4);

		conponentTypeValue = new Label();
		conponentTypeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(conponentTypeValue, 1, 4);

		Label ship = new Label(StringConstants.Ship);
		ship.addStyleName("erp-control-label");
		gridLayout.addComponent(ship, 0, 5);
		shipValue = new Label();
		shipValue.addStyleName("erp-form-control");
		gridLayout.addComponent(shipValue, 1, 5);		

		Label sort = new Label(StringConstants.SORT);
		sort.addStyleName("erp-control-label");
		gridLayout.addComponent(sort, 0, 6);
		sortValue = new Label();
		sortValue.addStyleName("erp-form-control");
		gridLayout.addComponent(sortValue, 1, 6);

	}

	public void initBrowseData(PriceIndex priceIndex) {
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
			conponentTypeValue.setValue(priceIndex.getComponentType().getName());		
		}
	}
}
