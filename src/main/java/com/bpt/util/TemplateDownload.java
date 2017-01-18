package com.bpt.util;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;

@SuppressWarnings("serial")
public class TemplateDownload extends CustomComponent {
private Button xlsxButton;
private Button xlsButton;
	public Button getXlsxButton() {
	return xlsxButton;
}
public Button getXlsButton() {
	return xlsButton;
}
	public TemplateDownload() {
		// 主布局(水平布局)
		CssLayout TemplateDownload =new CssLayout();
		
		// xlsx文件
		xlsxButton =new Button("xlsx下载",FontAwesome.DOWNLOAD);
		xlsxButton.addStyleName("crm-btn crm-primary");
		xlsxButton.setDescription("xlsx模板下载");
		// xls文件
		xlsButton =new Button("xls下载",FontAwesome.DOWNLOAD);
		xlsButton.addStyleName("crm-btn crm-primary");
		xlsButton.setDescription("xls模板下载");
		
		TemplateDownload.addComponents(xlsxButton,xlsButton);
		
		setCompositionRoot(TemplateDownload);
	}

}
