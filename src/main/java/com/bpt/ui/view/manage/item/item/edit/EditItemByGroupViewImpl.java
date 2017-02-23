package com.bpt.ui.view.manage.item.item.edit;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.item.ItemManageView;
import com.bpt.ui.view.manage.item.item.ItemView;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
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
public class EditItemByGroupViewImpl extends CustomComponent implements BaseView, EditItemByGroupView {
	public final static String EDITITEMBYGROUP_VIEW = "editItemByGroupView";
	private EditItemByGroupPresenter presenter;
//	private BeanItemContainer<ItemGroup> itemGroupContainer;
//	private ComboBox itemGroupComboBox;
	private Label itemGroup;
	private TextField itemName;
	private TextField itemDesc;
	private Label createBy;
	private Label createTime;
	private Label updateBy;
	private Label updateTime;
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
		
		VerticalLayout createByLayout = new VerticalLayout();
//		mainLayout.addComponent(itemGroupLayout);
		Label createByLabel = new Label("Create By");
		createByLabel.setWidth("150px");
		createByLayout.addComponent(createByLabel);
		createBy = new Label();
		createByLayout.addComponent(createBy);
		
		VerticalLayout createTimeLayout = new VerticalLayout();
//		mainLayout.addComponent(itemGroupLayout);
		Label createTimeLabel = new Label("Create Time");
		createTimeLabel.setWidth("150px");
		createTimeLayout.addComponent(createTimeLabel);
		createTime = new Label();
		createTimeLayout.addComponent(createTime);
		
		HorizontalLayout createlLayout = new HorizontalLayout();
		mainLayout.addComponent(createlLayout);
		createlLayout.addComponents(createByLayout, createTimeLayout);
		
		VerticalLayout updateByLayout = new VerticalLayout();
//		mainLayout.addComponent(itemGroupLayout);
		Label updateByLabel = new Label("Last Update By");
		updateByLabel.setWidth("150px");
		updateByLayout.addComponent(updateByLabel);
		updateBy = new Label();
		updateByLayout.addComponent(updateBy);
		
		VerticalLayout updateTimeLayout = new VerticalLayout();
//		mainLayout.addComponent(itemGroupLayout);
		Label updateTimeLabel = new Label("Last Update Time");
		updateTimeLabel.setWidth("150px");
		updateTimeLayout.addComponent(updateTimeLabel);
		updateTime = new Label();
		updateTimeLayout.addComponent(updateTime);
		
		HorizontalLayout updatelLayout = new HorizontalLayout();
		mainLayout.addComponent(updatelLayout);
		updatelLayout.addComponents(updateByLayout, updateTimeLayout);
		
		VerticalLayout commitLayout = new VerticalLayout();
		mainLayout.addComponent(commitLayout);
       
		commitLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("400px");
		commitLayout.addComponent(commit);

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
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); 
		
		if (item.getCreateBy() == null) {
			createBy.setValue("");
			createTime.setValue("");
		}
		else {
			createBy.setValue(item.getCreateBy().getUserid());
			createTime.setValue(sdf.format(item.getCreateTime()));
		}
		
		if (item.getUpdateBy() == null) {
			updateBy.setValue("");
			updateTime.setValue("");
		}
		else {
			updateBy.setValue(item.getUpdateBy().getUserid());
			updateTime.setValue(sdf.format(item.getUpdateTime()));
		}
	}

	// 初始化国家下拉框
	public void initItemGroupCombox(List<ItemGroup> itemGroupList) {
//		itemGroupContainer.removeAllItems();
//		itemGroupContainer.addAll(itemGroupList);
		
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(ItemView.ITEM_VIEW);
		ItemView itemManageView = (ItemView) UI.getCurrent().getNavigator().getCurrentView();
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

	@Override
	public String getPathName() {
		return "Item details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return EDITITEMBYGROUP_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ItemView.ITEM_VIEW;
	}
}
