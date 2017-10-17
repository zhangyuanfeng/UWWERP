package com.bpt.ui.view.physical.Contract.Parameter;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.FormatUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseResourceComponentPenaltyWindow extends Window {

	private Table table;
	private BeanItemContainer<ResourceComponentPenalty> container;
	private ResourceComponent resourceComponent;
	private Label parameterNameValue;
	private Button addbtn;

	@Autowired
	private ResourceComponentPenaltyService resourceComponentPenaltyService;
	@Autowired
	private ApplicationContext context;

	@PostConstruct
	public void init() {
		initUI();
		initEvent();

	}

	private void initUI() {
		setCaption(StringConstants.Browse);
		setModal(true);
		center();

		Panel panel = new Panel();
		setContent(panel);

		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setWidth("800px");
		mainlayout.setMargin(true);
		mainlayout.setSpacing(true);
		panel.setContent(mainlayout);

		// 显示parametername
		HorizontalLayout labelLayout = new HorizontalLayout();
		labelLayout.setSpacing(true);
		Label parameterNameLabel = new Label(StringConstants.PARAMETER_NAME + ":");
		parameterNameValue = new Label();
		labelLayout.addComponents(parameterNameLabel, parameterNameValue);
		mainlayout.addComponent(labelLayout);

		// 建表,展示已有的数据
		Table infoTable = buildTable();
		mainlayout.addComponent(infoTable);

		// 新增
		addbtn = new Button(StringConstants.ADD);
		addbtn.setWidth("200px");
		addbtn.addStyleName("erp-btn erp-primary");
		mainlayout.addComponent(addbtn);
		mainlayout.setComponentAlignment(addbtn, Alignment.MIDDLE_CENTER);

	}

	private void initEvent() {
		addbtn.addClickListener(e -> {
			AddResourceComponentPenaltyWindow window = context.getBean(AddResourceComponentPenaltyWindow.class);
			ResourceComponentPenalty resourceComponentPenalty = new ResourceComponentPenalty();
			resourceComponentPenalty.setResourceComponent(resourceComponent);
			window.initData(resourceComponentPenalty);
			window.addCloseListener(new CloseListener() {

				@Override
				public void windowClose(CloseEvent e) {
					initData(resourceComponent);
				}
			});
			UI.getCurrent().addWindow(window);
		});
	}

	// 初始化
	public void initData(ResourceComponent resourceComponent) {
		this.resourceComponent = resourceComponent;

		parameterNameValue.setValue(resourceComponent.getPriceComponent().getComponentCode());

		List<ResourceComponentPenalty> resourceComponentPenaltyList = resourceComponentPenaltyService
				.findByResourceComponent(resourceComponent);

		container.removeAllItems();
		container.addAll(resourceComponentPenaltyList);

	}

	// 建table
	private Table buildTable() {
		table = new Table();
		table.setWidth("100%");
		container = new BeanItemContainer<ResourceComponentPenalty>(ResourceComponentPenalty.class);
		table.setContainerDataSource(container);
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("greaterThan", StringConstants.GREATER_THAN);
		table.setColumnHeader("lessThan", StringConstants.LESS_THAN);
		table.setColumnHeader("adjustUnit", StringConstants.ADJUST_UNIT);
		table.setColumnHeader("adjustFactor", StringConstants.ADJUST_FACTOR);
		table.setColumnHeader("detail", StringConstants.DETAIL);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("greaterThan", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponentPenalty resourceComponentPenalty = (ResourceComponentPenalty) itemId;
				if (resourceComponentPenalty.getGreaterThan() == null) {
					return null;
				}

				String value = FormatUtil.formatBigDecimal(resourceComponentPenalty.getGreaterThan());
				value += resourceComponentPenalty.getGreaterInclude() == true ? "(Include)" : "(Not Include)";
				return new Label(value);
			}
		});

		table.addGeneratedColumn("lessThan", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponentPenalty resourceComponentPenalty = (ResourceComponentPenalty) itemId;
				if (resourceComponentPenalty.getLessThan() == null) {
					return null;
				}
				HorizontalLayout layout = new HorizontalLayout();
				layout.addComponent(new Label(FormatUtil.formatBigDecimal(resourceComponentPenalty.getLessThan())));
				layout.addComponent(
						new Label(resourceComponentPenalty.getLessInclude() == true ? "(Include)" : "(Not Include)"));
				return layout;
			}
		});

		table.addGeneratedColumn("adjustUnit", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponentPenalty resourceComponentPenalty = (ResourceComponentPenalty) itemId;
				return new Label(FormatUtil.formatBigDecimal(resourceComponentPenalty.getAdjustUnit()));
			}
		});

		table.addGeneratedColumn("adjustFactor", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponentPenalty resourceComponentPenalty = (ResourceComponentPenalty) itemId;
				HorizontalLayout layout = new HorizontalLayout();
				layout.addComponent(
						new Label(FormatUtil.formatBigDecimal(resourceComponentPenalty.getAdjustFactorPrice())));
				layout.addComponent(new Label("(" + resourceComponentPenalty.getAdjustFactorUnit().getName() + ")"));
				return layout;
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponentPenalty resourceComponentPenalty = (ResourceComponentPenalty) itemId;

				HorizontalLayout btnLayout = new HorizontalLayout();
				btnLayout.setSpacing(true);
				// 编辑
				Button editbtn = new Button(StringConstants.EDIT);
				editbtn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(editbtn);
				editbtn.addClickListener(e -> {
					AddResourceComponentPenaltyWindow window = context.getBean(AddResourceComponentPenaltyWindow.class);
					window.initData(resourceComponentPenalty);
					window.addCloseListener(new CloseListener() {

						@Override
						public void windowClose(CloseEvent e) {
							initData(resourceComponent);
						}
					});
					UI.getCurrent().addWindow(window);
				});
				// 删除
				ConfirmButton deletebtn = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				deletebtn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(deletebtn);
				deletebtn.addClickListener(e -> {
					resourceComponentPenaltyService.delete(resourceComponentPenalty);
					initData(resourceComponent);
				});

				return btnLayout;
			}
		});
		table.setVisibleColumns("greaterThan", "lessThan", "adjustUnit", "adjustFactor", "action");
		table.setPageLength(5);

		return table;
	}

}
