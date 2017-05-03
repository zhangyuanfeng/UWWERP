package com.bpt.ui.view.manage.group.group.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.group.GroupManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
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
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		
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
		delete.addStyleName("erp-btn erp-danger");
		panel.addHeaderComponents(delete);
		//提交
		commit = new Button(StringConstants.SUBMIT);
		commit.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(commit);

		VerticalLayout formLayout = new VerticalLayout();
		formLayout.addStyleName("erp-form");
		panel.addBodyContent(formLayout);
		
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.GROUP_NAME);
		nameLabel.setWidth("120");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.GROUP_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Group Name must be 1-50 characters.", 1, 50, false));
		nameLayout.addComponent(name);

		HorizontalLayout descLayout = new HorizontalLayout();
		descLayout.addStyleName("erp-form-group");
		formLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.GROUP_DESC);
		descriptionLabel.setWidth("120");
		descriptionLabel.addStyleName("erp-form-label");
		descLayout.addComponent(descriptionLabel);
		desc = new TextField();
		desc.addStyleName("erp-form-control");
		desc.addValidator(new StringLengthValidator("The Group Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);

		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

	}

	public void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				name.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});

		desc.addValueChangeListener(e -> {
			try {
				desc.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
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
			UI.getCurrent().addWindow(buildDeleteGroupMessageBox());
		});
		// 返回
		back.addClickListener(e -> back());
	}
	public MessageBox buildDeleteGroupMessageBox(){
		// Price删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			// 删除
			presenter.delete();
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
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
		NotificationUtil.show(info);
	}

	@Override
	public void submitEnable() {
		commit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return StringConstants.Group_details;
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
