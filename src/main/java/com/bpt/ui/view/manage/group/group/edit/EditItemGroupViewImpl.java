package com.bpt.ui.view.manage.group.group.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.group.GroupManageView;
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
@SpringView(name = EditItemGroupViewImpl.EDITITEMGROUP_VIEW)
public class EditItemGroupViewImpl extends CustomComponent implements BaseView, EditItemGroupView {

	public final static String EDITITEMGROUP_VIEW = "editItemGroupView";
	private EditItemGroupPresenter presenter;
	private TextField name;
	private TextField desc;
	private Button commit;
	private Button delete;
	private Button back;

	public EditItemGroupViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditItemGroupPresenter.class, this);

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
		operation.addComponent(delete);
		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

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

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("400px");
		descLayout.addComponent(commit);

		setSizeFull();
		setCompositionRoot(panel);
	}

	public void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				name.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		desc.addValueChangeListener(e -> {
			try {
				desc.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				desc.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		commit.addClickListener(e -> {
			commit.setEnabled(false);

			if (name.getValue().isEmpty()) {
				showInfo(StringConstants.GROUP_NAME_CANNOT_BE_NULL);
			} else {
				ItemGroup itemGroup = presenter.getItemGroup();
				itemGroup.setGroupName(name.getValue());
				itemGroup.setGroupDesc(desc.getValue());
				presenter.save();
			}
		});
		// 删除
		delete.addClickListener(e -> {
			presenter.delete();
		});
		// 返回
		back.addClickListener(e -> back());
	}

	@Override
	public void initItemGroup(ItemGroup itemGroup) {
		if (itemGroup.getGroupName() != null) {
			name.setValue(itemGroup.getGroupName());
		} else {
			name.clear();
		}

		if (itemGroup.getGroupDesc() != null) {
			desc.setValue(itemGroup.getGroupDesc());
		} else {
			desc.clear();
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	// 返回之前的界面并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(GroupManageView.GROUP_MANAGE_VIEW);
		GroupManageView districtManageView = (GroupManageView) UI.getCurrent().getNavigator().getCurrentView();
		districtManageView.refresh();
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
		return "Group details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return EDITITEMGROUP_VIEW;
	}

	@Override
	public String getParentViewName() {
		return GroupManageView.GROUP_MANAGE_VIEW;
	}
}
