package com.bpt.ui.view.physical.Contract.Event;

import com.bpt.entity.ContractEventFile;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class FileNameCard extends CustomComponent {

	private Button closeButton;

	private ContractEventFile contractEventFile;

	public FileNameCard(ContractEventFile contractEventFile) {
		this.contractEventFile=contractEventFile;

		Panel panel = new Panel();
		panel.setWidth("290px");
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");
		panel.setContent(mainLayout);
		
		Label iocnLabel = new Label();
		iocnLabel.setWidth("30px");
		iocnLabel.setIcon(FontAwesome.FILE_TEXT);
		mainLayout.addComponent(iocnLabel);

		// 标签名称
		Label nameLabel = new Label(contractEventFile.getFileName());
		mainLayout.addComponent(nameLabel);
		nameLabel.setWidth("100%");
		mainLayout.setExpandRatio(nameLabel, 1.0f);

		// 删除按钮
		closeButton = new Button(FontAwesome.CLOSE);
		closeButton.setWidth("30px");
		closeButton.setHeight("30px");
		closeButton.addStyleName(ValoTheme.BUTTON_BORDERLESS);
		closeButton.addStyleName("button-borderless-extend");
		mainLayout.addComponent(closeButton);
		mainLayout.setComponentAlignment(closeButton, Alignment.MIDDLE_CENTER);

		setCompositionRoot(panel);
	}

	public void addClickListener(ClickListener listener) {
		closeButton.addClickListener(listener);
	}

	public ContractEventFile getContractEventFile() {
		return contractEventFile;
	}


}
