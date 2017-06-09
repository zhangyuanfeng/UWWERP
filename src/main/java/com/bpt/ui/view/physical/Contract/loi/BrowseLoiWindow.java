package com.bpt.ui.view.physical.Contract.loi;

import javax.annotation.PostConstruct;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Loi;
import com.constant.StringConstants;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseLoiWindow extends Window {

	private Label idValue;
	private Label agentValue;
	private Label deliverValue;
	private Label statusValue;
	private Label remarkValue;

	@PostConstruct
	private void init() {
		initUI();
	}

	public void initData(Loi loi) {
		if (loi.getId() != null)
			idValue.setValue(loi.getId().toString());
		if (loi.getAgent() != null)
			agentValue.setValue(loi.getAgent().getCompanyCode());
		if (loi.getDeliver() != null)
			deliverValue.setValue(loi.getDeliver().getCompanyCode());
		if (loi.getStatus() != null)
			statusValue.setValue(loi.getStatus().getName());
		if (loi.getRemark() != null)
			remarkValue.setValue(loi.getRemark());
	}

	private void initUI() {
		setModal(true);
		center();

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("400px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 输入组件
		GridLayout gridLayout = buildGridLayout();
		mainLayout.addComponents(gridLayout);
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 5);
		gridLayout.setSizeFull();
		gridLayout.setSpacing(true);

		// 编号
		Label idLabel = new Label(StringConstants.Id);
		gridLayout.addComponent(idLabel, 0, 0);

		idValue = new Label();
		idValue.setEnabled(false);
		gridLayout.addComponent(idValue, 1, 0);

		// 代理
		Label agentLabel = new Label(StringConstants.Agent);
		gridLayout.addComponent(agentLabel, 0, 1);

		agentValue = new Label();
		gridLayout.addComponent(agentValue, 1, 1);

		// 代理
		Label deliverLabel = new Label(StringConstants.Import_Deliver);
		gridLayout.addComponent(deliverLabel, 0, 2);

		deliverValue = new Label();
		gridLayout.addComponent(deliverValue, 1, 2);

		// 状态
		Label statusLabel = new Label(StringConstants.STATUS);
		gridLayout.addComponent(statusLabel, 0, 3);

		statusValue = new Label();
		gridLayout.addComponent(statusValue, 1, 3);

		// 状态
		Label remarkLabel = new Label(StringConstants.Remark);
		gridLayout.addComponent(remarkLabel, 0, 4);

		remarkValue = new Label();
		gridLayout.addComponent(remarkValue, 1, 4);

		return gridLayout;
	}
}
