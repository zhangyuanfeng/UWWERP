package com.bpt.ui.view.user.team.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.team.query.QueryTeamView;
import com.bpt.ui.view.user.team.query.QueryTeamViewImpl;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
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
@SpringView(name = EditTeamViewImpl.EDITTEAM_VIEW)
public class EditTeamViewImpl extends CustomComponent implements BaseView, EditTeamView 
{
	public final static String EDITTEAM_VIEW = "editTeamIdView";
	private EditTeamPresenter presenter;
	private BeanItemContainer<Company> companyContainer;
	private ComboBox companyComboBox;
	private BeanItemContainer<CompanyDepartment> departmentContainer;
	private ComboBox departmentComboBox;
	private TextField name;
	private Button submit;
	private Button back;
	private Button delete;

	public EditTeamViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditTeamPresenter.class, this);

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
		
		VerticalLayout companyLayout = new VerticalLayout();
//		mainLayout.addComponent(companyLayout);
		
		Label companyLabel = new Label(StringConstants.TEAM_COMPANY);
		companyLayout.addComponent(companyLabel);
		companyComboBox = new ComboBox();
		companyContainer = new BeanItemContainer<Company>(Company.class);
		companyComboBox.setContainerDataSource(companyContainer);
		companyComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyComboBox.setItemCaptionPropertyId("companyName");
		companyLayout.addComponent(companyComboBox);

		VerticalLayout departmentLayout = new VerticalLayout();
//		mainLayout.addComponent(departmentLayout);
		
		Label departmentLabel = new Label(StringConstants.TEAM_DEPARTMENT);
		departmentLayout.addComponent(departmentLabel);
		departmentComboBox = new ComboBox();
		departmentComboBox.setWidth("150px");
		departmentComboBox.setRequired(true);
		departmentComboBox.setRequiredError(StringConstants.TEAM_DEPARTMENT_CANNOT_BE_NULL);
		departmentComboBox.setImmediate(true);
		departmentContainer = new BeanItemContainer<CompanyDepartment>(CompanyDepartment.class);
		departmentComboBox.setContainerDataSource(departmentContainer);
		departmentComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		departmentComboBox.setItemCaptionPropertyId("name");
		departmentLayout.addComponent(departmentComboBox);
		
		HorizontalLayout horizontalLayout = new HorizontalLayout();
		mainLayout.addComponent(horizontalLayout);
		horizontalLayout.addComponents(companyLayout, departmentLayout);

		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		
		Label nameLabel = new Label(StringConstants.TEAM_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.TEAM_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Team Name must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		nameLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		submit = new Button(StringConstants.SUBMIT);
		submit.setWidth("400px");
		nameLayout.addComponent(submit);

		setSizeFull();
		setCompositionRoot(panel);

	}

	public void initEvent() {
		companyComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				Company company = (Company) event.getProperty().getValue();
				presenter.initDepartmentList(company);
				departmentComboBox.setValue(null);
			}
		});
		
		departmentComboBox.addValueChangeListener(e -> {
			try {
				departmentComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				departmentComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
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
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);

			if (departmentComboBox.getValue() == null) {
				showInfo(StringConstants.TEAM_DEPARTMENT_CANNOT_BE_NULL);
				submit.setEnabled(true);
				return ;
			}
			
			if (StringUtils.isTrimEmpty(name.getValue())) {
				showInfo(StringConstants.TEAM_NAME_CANNOT_BE_NULL);
				submit.setEnabled(true);
				return ;
			}

			CompanyTeam team = presenter.getTeam();
			
			CompanyDepartment department = (CompanyDepartment) departmentComboBox.getValue();
			team.setDepartment(department);
			team.setName(StringUtils.formatSpaces(name.getValue()));

			presenter.save();
		});
		// 删除
		delete.addClickListener(e-> {
				presenter.delete();
				back();
			});
		// 返回
		back.addClickListener(e->{back();});
	}

	public EditTeamPresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initTeam(CompanyTeam team) {
		if (team.getDepartment() == null)
			departmentComboBox.clear();
		else {
			companyComboBox.setValue(team.getDepartment().getCompany());
			departmentComboBox.setValue(team.getDepartment());
		}
		
		if (team.getName()==null)
			name.clear();
		else
			name.setValue(team.getName());
	}

	public void initCompanyCombox(List<Company> companyList) {
		companyContainer.removeAllItems();
		companyContainer.addAll(companyList);
	}
	
	public void initDepartmentCombox(List<CompanyDepartment> departmentList) {
		departmentContainer.removeAllItems();
		departmentContainer.addAll(departmentList);
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(QueryTeamViewImpl.TEAM_VIEW);
		QueryTeamView view = (QueryTeamView) UI.getCurrent().getNavigator().getCurrentView();
		view.search();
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
		submit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return "Team details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USER;
	}

	@Override
	public String getViewName() {
		return EDITTEAM_VIEW;
	}

	@Override
	public String getParentViewName() {
		return QueryTeamViewImpl.TEAM_VIEW;
	}
}
