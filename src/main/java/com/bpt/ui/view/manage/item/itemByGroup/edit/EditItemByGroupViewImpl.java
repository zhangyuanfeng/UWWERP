package com.bpt.ui.view.manage.item.itemByGroup.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.ItemManageView;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditItemByGroupViewImpl.EDITITEMBYGROUP_VIEW)
public class EditItemByGroupViewImpl extends CustomComponent implements View, EditItemByGroupView {
	public final static String EDITITEMBYGROUP_VIEW = "editItemByGroupView";
	private EditItemByGroupPresenter presenter;
//	private BeanItemContainer<ItemGroup> itemGroupContainer;
//	private ComboBox itemGroupComboBox;
	private Label itemGroup;
	private TextField itemName;
	private TextField itemDesc;
	private Button commit;
	private Button back;
	private Button delete;

	public EditItemByGroupViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditItemByGroupPresenter.class, this);

		initUI();
		initEvent();
	}

	public void initUI() {
		addStyleName("default-textfield");
		
		Panel panel = new Panel();
		panel.setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		HorizontalLayout operation = new HorizontalLayout();
		mainLayout.addComponent(operation);
		operation.setWidth("400px");

		back = new Button(StringConstants.BACK);
		operation.addComponent(back);
		operation.setComponentAlignment(back, Alignment.MIDDLE_LEFT);
		
		delete = new Button(StringConstants.DELETE);
//		operation.addComponent(delete);
//		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

		VerticalLayout itemGroupLayout = new VerticalLayout();
		mainLayout.addComponent(itemGroupLayout);
		
		Label itemGroupLabel = new Label(StringConstants.ITEM_GROUP);
		itemGroupLayout.addComponent(itemGroupLabel);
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
		itemName = new TextField();
		itemName.setRequired(true);
		itemName.setRequiredError(StringConstants.GROUP_NAME_CANNOT_BE_NULL);
		itemName.addValidator(new StringLengthValidator("The Item Name must be 1-50 characters.", 1, 50, false));
		itemName.setImmediate(true);
		nameLayout.addComponent(itemName);

		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.ITEM_DESC);
		descLayout.addComponent(descriptionLabel);
		itemDesc = new TextField();
		itemDesc.addValidator(new StringLengthValidator("The Item Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(itemDesc);
       
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("400px");
		descLayout.addComponent(commit);

		setSizeFull();
		setCompositionRoot(panel);

	}

	public void initEvent() {
		itemName.addValueChangeListener(e -> {
			try {
				itemName.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				itemName.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		itemDesc.addValueChangeListener(e -> {
			try {
				itemDesc.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				itemDesc.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		commit.addClickListener(e -> {
			commit.setEnabled(false);
			
			Item item = presenter.getItem();

			// item.setItemGroup((ItemGroup) itemGroupComboBox.getValue());
			item.setName(itemName.getValue());
			item.setDescription(itemDesc.getValue());

			/*
			 * if (itemGroupComboBox.getValue() != null) { } else {
			 * showInfo(StringConstants.ITEM_GROUP_CANNOT_BE_NULL); }
			 */

			if (itemName.getValue().isEmpty())
				showInfo(StringConstants.ITEM_NAME_CANNOT_BE_NULL);
			else {
				presenter.save();
			}
		});
		// 删除
		delete.addClickListener(e-> {
				presenter.delete();
				back();
			});
		// 返回
		back.addClickListener(e->{back();});
	}

	public EditItemByGroupPresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initItem(Item item) {
/*		if (item.getItemGroup()==null)
			itemGroupComboBox.clear();
		else
			itemGroupComboBox.setValue(item.getItemGroup());
*/		
		itemGroup.setValue(item.getItemGroup().getGroupName());
		
		if (item.getName()==null)
			itemName.clear();
		else
			itemName.setValue(item.getName());
		
		if (item.getDescription() == null)
			itemDesc.clear();
		else
			itemDesc.setValue(item.getDescription());
	}

	// 初始化国家下拉框
	public void initItemGroupCombox(List<ItemGroup> itemGroupList) {
//		itemGroupContainer.removeAllItems();
//		itemGroupContainer.addAll(itemGroupList);
		
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(ItemManageView.ITEM_MANAGE_VIEW);
		ItemManageView itemManageView = (ItemManageView) UI.getCurrent().getNavigator().getCurrentView();
		itemManageView.refresh();
	}

	@Override
	public void init(Integer id) {
		presenter.findOne(id);
	}

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public void submitEnable() {
		commit.setEnabled(true);
	}
}
