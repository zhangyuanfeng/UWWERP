package com.bpt.ui.view.manage.item.item.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.ItemManageView;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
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
@SpringView(name = EditItemViewImpl.EDITITEM_VIEW)
public class EditItemViewImpl extends CustomComponent implements View, EditItemView {
	public final static String EDITITEM_VIEW = "editItemIdView";
	private EditItemPresenter presenter;
	private BeanItemContainer<ItemGroup> itemGroupContainer;
	private ComboBox itemGroupComboBox;
	private TextField itemName;
	private TextField itemDesc;
	private Button commit;
	private Button back;
	private Button delete;

	public EditItemViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditItemPresenter.class, this);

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
		itemGroupComboBox = new ComboBox();
		itemGroupContainer = new BeanItemContainer<ItemGroup>(ItemGroup.class);
		itemGroupComboBox.setContainerDataSource(itemGroupContainer);
		itemGroupComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		itemGroupComboBox.setItemCaptionPropertyId("groupName");
		itemGroupLayout.addComponent(itemGroupComboBox);

		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		
		Label nameLabel = new Label(StringConstants.ITEM_NAME);
		nameLayout.addComponent(nameLabel);
		itemName = new TextField();
		nameLayout.addComponent(itemName);

		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.ITEM_DESC);
		descLayout.addComponent(descriptionLabel);
		itemDesc = new TextField();
		descLayout.addComponent(itemDesc);
       
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("400px");
		descLayout.addComponent(commit);

		setSizeFull();
		setCompositionRoot(panel);

	}

	public void initEvent() {
		// 保存
		commit.addClickListener(e-> {
				Item item = presenter.getItem();
				
				item.setItemGroup((ItemGroup) itemGroupComboBox.getValue());
				item.setName(itemName.getValue());
				item.setDescription(itemDesc.getValue());
				
				if (itemGroupComboBox.getValue() != null) {
					if (itemName.getValue().isEmpty()) 
						showInfo(StringConstants.ITEM_NAME_CANNOT_BE_NULL);
					 else {
						presenter.save();
					}
				} else {
					showInfo(StringConstants.ITEM_GROUP_CANNOT_BE_NULL);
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

	public EditItemPresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initItem(Item item) {
		if (item.getItemGroup()==null)
			itemGroupComboBox.clear();
		else
			itemGroupComboBox.setValue(item.getItemGroup());
		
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
		itemGroupContainer.removeAllItems();
		itemGroupContainer.addAll(itemGroupList);
		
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

}
