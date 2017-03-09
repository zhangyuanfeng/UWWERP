package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import com.bpt.entity.ContractEventFile;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;

@SuppressWarnings("serial")
public class AttachmentCard extends CustomComponent {

	private Button closeButton;

	private Button downloadBtn;


	public Button getCloseButton() {
		return closeButton;
	}

	public void setCloseButton(Button closeButton) {
		this.closeButton = closeButton;
	}

	public Button getDownloadBtn() {
		return downloadBtn;
	}

	public void setDownloadBtn(Button downloadBtn) {
		this.downloadBtn = downloadBtn;
	}

	private ContractEventFile contractEventFile;

	public AttachmentCard(ContractEventFile contractEventFile) {
		this.contractEventFile=contractEventFile;

		Panel panel = new Panel();
		panel.addStyleName("crm-transactionInfo-tagge");
		panel.setWidth("290px");
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");
		panel.setContent(mainLayout);

		Label iocnLabel = new Label();
		iocnLabel.setWidth("30px");
		iocnLabel.setIcon(FontAwesome.FILE_TEXT);
		mainLayout.addComponent(iocnLabel);
		mainLayout.setComponentAlignment(iocnLabel, Alignment.BOTTOM_LEFT);

		// 标签名称
		if(String.valueOf(contractEventFile.getFileName().charAt(0)).getBytes().length==1){//English

			if(contractEventFile.getFileName().length()<=18){
				Label nameLabel = new Label(contractEventFile.getFileName());
				mainLayout.addComponent(nameLabel);
				nameLabel.setWidth("100%");
				mainLayout.setExpandRatio(nameLabel, 1.0f);
				mainLayout.setComponentAlignment(nameLabel, Alignment.MIDDLE_CENTER);
			}else{
				String name = contractEventFile.getFileName();
				String splitName = name.substring(0, 18);
				Label nameLabel = new Label(splitName);
				mainLayout.addComponent(nameLabel);
				nameLabel.setWidth("100%");
				mainLayout.setExpandRatio(nameLabel, 1.0f);
				mainLayout.setComponentAlignment(nameLabel, Alignment.MIDDLE_CENTER);

				panel.setDescription(contractEventFile.getFileName());
			}
		}else{                                                                             //Chinese
			if(contractEventFile.getFileName().length()<=8){
				Label nameLabel = new Label(contractEventFile.getFileName());
				mainLayout.addComponent(nameLabel);
				nameLabel.setWidth("100%");
				mainLayout.setExpandRatio(nameLabel, 1.0f);
				mainLayout.setComponentAlignment(nameLabel, Alignment.MIDDLE_CENTER);
			}else{
				String name = contractEventFile.getFileName();
				String splitName = name.substring(0, 8);
				Label nameLabel = new Label(splitName);
				mainLayout.addComponent(nameLabel);
				nameLabel.setWidth("100%");
				mainLayout.setExpandRatio(nameLabel, 1.0f);
				mainLayout.setComponentAlignment(nameLabel, Alignment.MIDDLE_CENTER);

				panel.setDescription(contractEventFile.getFileName());
			}
		}
		// 下载按钮
		downloadBtn = new Button(FontAwesome.DOWNLOAD);
		mainLayout.addComponent(downloadBtn);

		// 删除按钮
		closeButton = new Button(FontAwesome.CLOSE);
		closeButton.addStyleName("button-borderless-extend");
		mainLayout.addComponent(closeButton);
		mainLayout.setComponentAlignment(closeButton, Alignment.MIDDLE_RIGHT);

		setCompositionRoot(panel);
	}

	public void addClickListener(ClickListener listener) {
		closeButton.addClickListener(listener);
	}

	public ContractEventFile getContractEventFile() {
		return contractEventFile;
	}


}
