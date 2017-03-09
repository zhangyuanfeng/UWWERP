package com.bpt.ui.view.manage.group.group.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.group.GroupManageView;
import com.bpt.ui.view.manage.item.item.ItemView;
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
		name.setRequired(true);
		name.setRequiredError(StringConstants.GROUP_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Group Name must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.GROUP_DESC);
		descLayout.addComponent(descriptionLabel);
		desc = new TextField();
		desc.addValidator(new StringLengthValidator("The Group Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		descLayout.addComponent(submit);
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
		GroupManageView groupManageView = (GroupManageView) UI.getCurrent().getNavigator().getCurrentView();
		groupManageView.refresh();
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
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
