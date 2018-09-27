package com.bpt.ui.view.report;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contractresource;
import com.bpt.entity.ReportComment;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportCommentService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.ui.Button;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.TextField;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class UpdateReportCommentWindow extends Window {

	@Autowired
	private ApplicationContext context;
	
	@Autowired
	private ReportCommentService reportCommentService;
	
	private ReportComment reportComment;

	public void initDate(String reportName,String keyName) {
		setCaption("Update "+reportName+" Reprot Comment");
		center();
		setWidth("350px");

		reportCommentService = context.getBean(ReportCommentService.class);
		
		
		VerticalLayout layout = new VerticalLayout();
		setContent(layout);
		
		List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, keyName);
		
		TextField rmbSalesValue = new TextField();
		rmbSalesValue.setCaption("Comment");
		if(reportComments.size()>0){
			reportComment = reportComments.get(0);
			rmbSalesValue.setValue(reportComment.getKeyComment());
		}
		rmbSalesValue.setWidth("100%");
		layout.addComponent(rmbSalesValue);

		Button sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		sumbit.setWidth("100%");
		layout.addComponent(sumbit);
		sumbit.addClickListener((e) -> {
			if(reportComment ==null){
				reportComment = new ReportComment(); 
				reportComment.setKeyName(keyName);
				reportComment.setReportName(reportName);
			}
			reportComment.setKeyComment(rmbSalesValue.getValue());
			reportComment.setKeyDate(new Date());
			
			reportCommentService.save(reportComment);
			close();
			NotificationUtil.success("Report Comment Update Success.");
		});
	}
}
