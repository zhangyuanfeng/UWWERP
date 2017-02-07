package com.bpt.ui.view.manage.item.itemByGroup.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.ItemManageView;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.ui.Button;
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
		addStyleName("default-textfield");

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		VerticalLayout itemGroupLayout = new VerticalLayout();
		mainLayout.addComponent(itemGroupLayout);
		
		Label itemGroupNameLabel = new Label(StringConstants.ITEM_GROUP);
		itemGroupLayout.addComponent(itemGroupNameLabel);
		itemGroup = new Label();
		itemGroupLayout.addComponent(itemGroup);
/*		itemGroupComboBox = new ComboBox();
		itemGroupContainer = new BeanItemContainer<ItemGroup>(ItemGroup.class);
		itemGroupComboBox.setContainerDataSource(itemGroupContainer);
		itemGroupComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		itemGroupComboBox.setItemCaptionPropertyId("groupName");
		itemGroupLayout.addComponent(itemGroupComboBox);
*/		
		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.ITEM_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.GROUP_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Item Name must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.ITEM_DESC);
		descLayout.addComponent(descriptionLabel);
		desc = new TextField();
		desc.addValidator(new StringLengthValidator("The Item Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		// 留白
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("100%");
		descLayout.addComponent(submit);

		panel.setContent(mainLayout);
		setContent(panel);

		setCaption("Add Item");
		center();
		setModal(true);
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
		ItemManageView itemManageView = (ItemManageView) UI.getCurrent().getNavigator().getCurrentView();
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
