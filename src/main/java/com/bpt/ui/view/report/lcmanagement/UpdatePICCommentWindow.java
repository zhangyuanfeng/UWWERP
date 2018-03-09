package com.bpt.ui.view.report.lcmanagement;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.UUID;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;

import com.bpt.entity.Contractresource;
import com.bpt.entity.LCRequest;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.LCRequestService;
import com.bpt.ui.MainUI;
import com.bpt.ui.component.CustomTextField;
import com.bpt.ui.event.UpdateUserEvent;
import com.bpt.util.FileUtil;
import com.bpt.util.ImageReceiver;
import com.bpt.util.NotificationUtil;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.server.StreamResource;
import com.vaadin.server.ThemeResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Image;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

/**
 * @author 周昌旭 编辑个人资料
 * 
 */
@SuppressWarnings("serial")
@org.springframework.stereotype.Component
@Scope("prototype")
public class UpdatePICCommentWindow extends Window {

	public final static String EDITDATAWINDOW = "EditDataWindow";

	// Comment
	private TextArea picCommentField;
	// 提交
	private Button submit;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private LCRequestService lcRequestService;
	
	private LCRequest lcrequest;
	private LCManagementView lcview;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	public void initData(Contractresource resourceItem,LCManagementView lcView){
		this.lcview = lcView;
		LCRequest lcrequest = lcRequestService.findByResource(resourceItem);
		if(lcrequest!=null){
			this.lcrequest = lcrequest;
			picCommentField.setValue(lcrequest.getPicComment());
		}else{
			close();
		}
	}
	
	private void initEvent() {

		submit.addClickListener(e -> {
			if(lcrequest!=null){
				lcrequest.setPicComment(picCommentField.getValue());
				lcRequestService.save(lcrequest);
			}
			close();
			lcview.refresh();
		});

	}

	private void initUI() {
		addStyleName("profile-window");
		setModal(true);
		center();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);
		// 添加修改组件
		VerticalLayout contentLayout = buildContentLayout();
		mainLayout.addComponent(contentLayout);

		VerticalLayout btnLayout = buildBtnLayout();
		mainLayout.addComponent(btnLayout);
	}

	// 按钮
	private VerticalLayout buildBtnLayout() {
		VerticalLayout mainLayout = new VerticalLayout();

		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		// submit.addStyleName(ValoTheme.BUTTON_PRIMARY);
		submit.focus();
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		return mainLayout;
	}

	// 修改内容
	private VerticalLayout buildContentLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		
		Label picCommentLabel = new Label("PIC Comment");
		mainLayout.addComponent(picCommentLabel);


		picCommentField = new TextArea();
		mainLayout.addComponent(picCommentField);

		return mainLayout;
	}
}
