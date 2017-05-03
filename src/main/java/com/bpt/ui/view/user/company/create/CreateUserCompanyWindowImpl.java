package com.bpt.ui.view.user.company.create;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.UserCompany;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.user.company.query.QueryUserCompanyViewImpl;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateUserCompanyWindowImpl extends Window implements CreateUserCompanyWindow {

	private CreateUserCompanyPresenter presenter;
	
	private Table table;
	private BeanItemContainer<UserCompany> container;
	
	private Button submit;
	
	private ApplicationContext context;
	
	public CreateUserCompanyWindowImpl(@Autowired ApplicationContext context) {
		this.context = context;
		
		initUI();
		initEvent();

		presenter = context.getBean(CreateUserCompanyPresenter.class, this);
	}

	private void initEvent() {
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);

			List<UserCompany> userCompanys = container.getItemIds();
			if (ObjectUtils.isEmpty(userCompanys)) {
				showInfo(StringConstants.USER_COMPANY_CANNOT_BE_NULL);
				submitEnable();
				return;
			}
			
			presenter.submit(userCompanys);
		});

	}

	public void initUI() {
		setCaption(StringConstants.ADD);
		center();
		setModal(true);

		// 总布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		//放置客户与主要联系人的信息布局
		VerticalLayout replacePanel = buildPanel();
		mainLayout.addComponent(replacePanel);

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	public VerticalLayout buildPanel() {
	   //替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout replacePanel = new VerticalLayout();
		replacePanel.setWidth("750px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");

		//用于放置Table的布局
		VerticalLayout teamsContent = bulidCompanys();
		replacePanel.addComponent(teamsContent);

		return replacePanel;
	}

	public VerticalLayout bulidCompanys() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setSpacing(true);
		mainLayout.setComponentAlignment(btnLayout, Alignment.TOP_RIGHT);

		Button selectTeam = new Button("Select Company");
		selectTeam.addStyleName("erp-btn erp-primary erp-mb-5");
		selectTeam.setIcon(FontAwesome.PLUS);
		btnLayout.addComponent(selectTeam);
		selectTeam.addClickListener(e -> {
			AfterSelectCompany prvAfter = new AfterSelectCompany() {
				@Override
				public void afterSelected(List<UserCompany> userCompanys) {
					container.addAll(userCompanys);
					table.setPageLength(container.size());
				}
			};
			
			List<UserCompany> companyList = new ArrayList<UserCompany>();
			
			companyList.addAll(container.getItemIds());
			companyList.addAll(presenter.getUserCompanyList());
			
			SelectCompanyWindow window = context.getBean(SelectCompanyWindow.class, 
					companyList, prvAfter);
			UI.getCurrent().addWindow(window);
		});
		
		table = bulidCompanysTable();
		mainLayout.addComponent(table);

		return mainLayout;
	}

	
	public Table bulidCompanysTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		
		container = new BeanItemContainer<UserCompany>(UserCompany.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("companyName", StringConstants.COMPANY_NAME);
		table.setColumnHeader("companyCode", StringConstants.COMPANY_CODE);
		table.setColumnHeader("companyType", StringConstants.COMPANY_TYPE);
		table.setColumnHeader("companyNameCn",StringConstants.COMPANY_NAME_CN);
		table.setColumnHeader("action", StringConstants.ACTION);
		table.setPageLength(3);
		
		table.setColumnExpandRatio("companyName", 2.5F);
		table.setColumnExpandRatio("companyCode", 1.0F);
		table.setColumnExpandRatio("companyType", 1.0F);
		table.setColumnExpandRatio("companyNameCn", 1.5F);
		table.setColumnExpandRatio("action", 1.0F);
		
		table.addGeneratedColumn("companyName", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyName());
		    }
		});
		
		table.addGeneratedColumn("companyType", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyType().getName());
		    }
		});
		
		table.addGeneratedColumn("companyNameCn", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyNameCn());
		    }
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				UserCompany elementData = (UserCompany) itemId;
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				Button deleteButton = new Button(StringConstants.DELETE);
				operationLayout.addComponents(deleteButton);
				deleteButton.setStyleName("link");
				deleteButton.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteCompanyMessageBox(elementData));
				});

				return operationLayout;
			}
		});
		
		table.setVisibleColumns("companyName", "companyCode", "companyType", "companyNameCn", "action");

		return table;
	}
	public MessageBox buildDeleteCompanyMessageBox(UserCompany elementData){
		// 从table中删除公司，删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			// 删除
			deleteCompany(elementData);
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
	}
	// 从table中删除公司
	public void deleteCompany(UserCompany elementData){
		container.removeItem(elementData);
	}
	@Override
	public void setUserCompanyList(List<UserCompany> userCompanyList) {
		container.removeAllItems();
		container.addAll(userCompanyList);
		
		table.setPageLength(table.getItemIds().size());
	}

	@Override
	public void showInfo(String info) {
		NotificationUtil.show(info);
	}

	@Override
	public void submitAfter() {
		close();
		QueryUserCompanyViewImpl view = (QueryUserCompanyViewImpl) UI.getCurrent().getNavigator().getCurrentView();
		view.search();
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
