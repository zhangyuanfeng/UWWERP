package com.bpt.ui.view.manage.item.item.edit;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.component.ERPPanel;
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
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		
		//自定义容器
		ERPPanel panel = new ERPPanel();
		panel.setWidth("500");
		panel.setHeader("Detail");
		mainLayout.addComponent(panel);

		//返回
		back = new Button(StringConstants.BACK);
		back.addStyleName("erp-btn erp-secondary");
		panel.addHeaderComponents(back);
		//删除
		delete = new Button(StringConstants.DELETE);
//		operation.addComponent(delete);
//		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);
		//提交
		commit = new Button(StringConstants.SUBMIT);
		commit.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(commit);
		
		//表单
		VerticalLayout formLayout = new VerticalLayout();
		formLayout.addStyleName("erp-form");
		panel.addBodyContent(formLayout);
				
		//
		HorizontalLayout itemGroupLayout = new HorizontalLayout();
		itemGroupLayout.addStyleName("erp-form-group");
		formLayout.addComponent(itemGroupLayout);	
		Label itemGroupLabel = new Label(StringConstants.ITEM_GROUP);
		itemGroupLabel.setWidth("150px");
		itemGroupLabel.addStyleName("erp-form-label");
		itemGroupLayout.addComponent(itemGroupLabel);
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
		itemGroupLayout.addStyleName("erp-form-group");
		formLayout.addComponent(itemGroupLayout);
		Label nameLabel = new Label(StringConstants.ITEM_NAME);
		nameLabel.setWidth("150px");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		itemName = new TextField();
		itemName.addStyleName("erp-form-label");
		itemName.setRequired(true);
		itemName.setRequiredError(StringConstants.GROUP_NAME_CANNOT_BE_NULL);
		itemName.addValidator(new StringLengthValidator("The Item Name must be 1-50 characters.", 1, 50, false));
		itemName.setImmediate(true);
		nameLayout.addComponent(itemName);

		//
		HorizontalLayout descLayout = new HorizontalLayout();
		descLayout.addStyleName("erp-form-group");
		formLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.ITEM_DESC);
		descriptionLabel.setWidth("150px");
		descriptionLabel.addStyleName("erp-form-label");
		descLayout.addComponent(descriptionLabel);
		itemDesc = new TextField();
		itemDesc.addStyleName("erp-form-control");
		itemDesc.addValidator(new StringLengthValidator("The Item Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(itemDesc);
		
		//
		HorizontalLayout createByLayout = new HorizontalLayout();
		createByLayout.addStyleName("erp-form-group");
		formLayout.addComponent(createByLayout);
		Label createByLabel = new Label("Create By");
		createByLabel.addStyleName("erp-form-label");
		createByLabel.setWidth("150px");
		createByLayout.addComponent(createByLabel);
		createBy = new Label();
		createBy.addStyleName("erp-form-label");
		createByLayout.addComponent(createBy);
		
		//
		HorizontalLayout createTimeLayout = new HorizontalLayout();
		createTimeLayout.addStyleName("erp-form-group");
		formLayout.addComponent(createTimeLayout);
		Label createTimeLabel = new Label("Create Time");
		createTimeLabel.addStyleName("erp-form-label");
		createTimeLabel.setWidth("150px");
		createTimeLayout.addComponent(createTimeLabel);
		createTime = new Label();
		createTime.addStyleName("erp-form-label");
		createTimeLayout.addComponent(createTime);
	
		//
		HorizontalLayout updateByLayout = new HorizontalLayout();
		updateByLayout.addStyleName("erp-form-group");
		formLayout.addComponent(updateByLayout);
		Label updateByLabel = new Label("Last Update By");
		updateByLabel.addStyleName("erp-form-label");
		updateByLabel.setWidth("150px");
		updateByLayout.addComponent(updateByLabel);
		updateBy = new Label();
		updateBy.addStyleName("erp-form-label");
		updateByLayout.addComponent(updateBy);
		
		//
		HorizontalLayout updateTimeLayout = new HorizontalLayout();
		updateTimeLayout.addStyleName("erp-form-group");
		formLayout.addComponent(updateTimeLayout);
		Label updateTimeLabel = new Label("Last Update Time");
		updateTimeLabel.addStyleName("erp-form-label");
		updateTimeLabel.setWidth("150px");
		updateTimeLayout.addComponent(updateTimeLabel);
		updateTime = new Label();
		updateTime.addStyleName("erp-form-label");
		updateTimeLayout.addComponent(updateTime);


		setCompositionRoot(mainLayout);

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
		return StringConstants.Item_details;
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
