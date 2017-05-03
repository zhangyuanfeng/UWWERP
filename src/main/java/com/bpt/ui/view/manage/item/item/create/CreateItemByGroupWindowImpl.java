package com.bpt.ui.view.manage.item.item.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.item.ItemView;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateItemByGroupWindowImpl extends Window implements CreateItemByGroupWindow {

	private TextField name;
	private TextField desc;
	private CreateItemByGroupPresenter presenter;
//	private ComboBox itemGroupComboBox;
//	private BeanItemContainer<ItemGroup> itemGroupContainer;
	private Label itemGroup;
	private Button submit;

	public CreateItemByGroupWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateItemByGroupPresenter.class, this);
//		presenter.init();
	}

	private void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				name.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		desc.addValueChangeListener(e -> {
			try {
				desc.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				desc.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
/*			if (itemGroupComboBox.getValue() == null) {
				showError(StringConstants.ITEM_GROUP_CANNOT_BE_NULL);
				return;
			}
*/
			if (name.getValue().isEmpty()) {
				showError(StringConstants.ITEM_NAME_CANNOT_BE_NULL);
				return;
			}

			Item item = presenter.getItem();
			
//			item.setItemGroup((ItemGroup) itemGroupComboBox.getValue());
			item.setName(name.getValue());
			item.setDescription(desc.getValue());
			
			presenter.submit();

		});

	}

	private void initUI() {
		
		setCaption(StringConstants.Add_Item);
		center();
		setModal(true);
		
		//form
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);
		
		//
		HorizontalLayout itemGroupLayout = new HorizontalLayout();
		itemGroupLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(itemGroupLayout);
		Label itemGroupNameLabel = new Label(StringConstants.ITEM_GROUP);
		itemGroupNameLabel.setWidth("130px");
		itemGroupNameLabel.addStyleName("erp-form-label");
		itemGroupLayout.addComponent(itemGroupNameLabel);
		itemGroup = new Label();
		itemGroup.addStyleName("erp-form-label");
		itemGroupLayout.addComponent(itemGroup);
/*		itemGroupComboBox = new ComboBox();
		itemGroupContainer = new BeanItemContainer<ItemGroup>(ItemGroup.class);
		itemGroupComboBox.setContainerDataSource(itemGroupContainer);
		itemGroupComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		itemGroupComboBox.setItemCaptionPropertyId("groupName");
		itemGroupLayout.addComponent(itemGroupComboBox);
*/		
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.ITEM_NAME);
		nameLabel.setWidth("130px");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.GROUP_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Item Name must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		HorizontalLayout descLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.ITEM_DESC);
		descriptionLabel.setWidth("130px");
		descriptionLabel.addStyleName("erp-form-label");
		descLayout.addComponent(descriptionLabel);
		desc = new TextField();
		desc.addStyleName("erp-form-control");
		desc.addValidator(new StringLengthValidator("The Item Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		

	
	}

	@Override
	public void setItemGroupList(List<ItemGroup> itemGroupList) {
//		itemGroupContainer.removeAllItems();
//		itemGroupContainer.addAll(itemGroupList);
	}

	@Override
	public void showError(String info) {
		Notification.show(info);
	}

	@Override
	public void setItem(Item item) {
//		if (item.getItemGroup() != null)
//			itemGroupComboBox.setValue(item.getItemGroup());
		
		itemGroup.setValue(item.getItemGroup().getGroupName());
		
		if (item.getName() != null)
			name.setValue(item.getName());
		
		if (item.getDescription() != null)
			desc.setValue(item.getDescription());
	}

	@Override
	public void submitAfter() {
		close();
		ItemView itemManageView = (ItemView) UI.getCurrent().getNavigator().getCurrentView();
		itemManageView.refresh();
	}
	
	public void initItem(Integer itemGroupId) {
		presenter.initItem(itemGroupId);
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
