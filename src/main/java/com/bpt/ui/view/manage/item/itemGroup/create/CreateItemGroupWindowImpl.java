package com.bpt.ui.view.manage.item.itemGroup.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.ItemManageView;
import com.constant.StringConstants;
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
public class CreateItemGroupWindowImpl extends Window implements CreateItemGroupWindow {

	private TextField name;
	private TextField desc;
	private CreateItemGroupPresenter presenter;

	private Button submit;

	public CreateItemGroupWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateItemGroupPresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			if (name.getValue().isEmpty()) {
				Notification.show(StringConstants.GROUP_NAME_CANNOT_BE_NULL);
			} else {
				ItemGroup itemGroup = presenter.getItemGroup();
				itemGroup.setGroupName(name.getValue());
				itemGroup.setGroupDesc(desc.getValue());
				
				presenter.submit(itemGroup);
			}
		});

	}

	private void initUI() {
		addStyleName("default-textfield");
		// 主布局
		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.GROUP_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		nameLayout.addComponent(name);
		
		VerticalLayout codeLayout = new VerticalLayout();
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.GROUP_DESC);
		codeLayout.addComponent(descriptionLabel);
		desc = new TextField();
		codeLayout.addComponent(desc);
		
		codeLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("100%");
		codeLayout.addComponent(submit);
		panel.setContent(mainLayout);

		setContent(panel);
		center();
		setCaption("Add Item Group");
		setModal(true);

	}

	@Override
	public void showError(String info) {
		Notification.show(info);
	}

	@Override
	public void submitAfter() {
		close();
		ItemManageView itemManageView = (ItemManageView) UI.getCurrent().getNavigator().getCurrentView();
		itemManageView.refresh();
	}

	@Override
	public void setCountry(ItemGroup itemGroup) {
		if (itemGroup.getGroupName() != null) {
			name.setValue(itemGroup.getGroupName());
		}

		if (itemGroup.getGroupDesc() != null) {
			desc.setValue(itemGroup.getGroupDesc());
		}
	}
}
