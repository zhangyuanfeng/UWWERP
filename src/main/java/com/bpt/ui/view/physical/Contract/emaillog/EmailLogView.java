package com.bpt.ui.view.physical.Contract.emaillog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.EmailLog;
import com.bpt.service.ContractresourceService;
import com.bpt.service.EmailLogService;
import com.bpt.ui.view.message.SendEmailWindow;
import com.bpt.ui.view.message.SendEmailWindow.EmailDataSource;
import com.bpt.util.ERPPanel;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class EmailLogView extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private EmailLogService emailLogService;
	@Autowired
	private ContractresourceService contractresourceService;

	private BeanItemContainer<EmailLog> container;
	private Map<Integer, Contractresource> resourceMap = new HashMap<>();
	private Contract contract;

	@PostConstruct
	private void init() {
		setCaption("Email Log");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		ERPPanel panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeader("Email Log");

		Table table = buildTable();
		panel.addBodyContent(table);
	}

	private Table buildTable() {
		// 表格
		Table table = new Table();
		table.setWidth("100%");
		table.setHeight("500px");
		table.addStyleName("erp-table erp-table-striped erp-mb-10");

		container = new BeanItemContainer<>(EmailLog.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("linkId", StringConstants.REF);
		table.setColumnHeader("linkType", StringConstants.TYPE);
		table.setColumnHeader("sendUser", StringConstants.SEND_USER);
		table.setColumnHeader("sendTime", StringConstants.SEND_TIME);
		table.setColumnHeader("action", StringConstants.ACTION);
		table.addGeneratedColumn("sendUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				EmailLog emailLog = (EmailLog) itemId;
				return emailLog.getSendUser().getUserid();
			}
		});
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("sendTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				EmailLog emailLog = (EmailLog) itemId;
				return dateFormat.format(emailLog.getSendTime());
			}
		});
		table.addGeneratedColumn("linkId", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				EmailLog emailLog = (EmailLog) itemId;
				Contractresource resource = resourceMap.get(emailLog.getLinkId());
				if (resource != null)
					return resource.getResourceRef();
				return null;
			}
		});
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				EmailLog emailLog = (EmailLog) itemId;
				Button browseBtn = new Button(StringConstants.Browse);
				browseBtn.setStyleName("link");
				browseBtn.addClickListener(e -> {
					SendEmailWindow window = context.getBean(SendEmailWindow.class, buildEmailDataSource(emailLog));
					window.setReadOnly(true);
					UI.getCurrent().addWindow(window);
				});
				return browseBtn;
			}
		});

		table.setVisibleColumns("sendUser", "sendTime", "linkId", "linkType", "action");
		return table;
	}

	private EmailDataSource buildEmailDataSource(EmailLog emailLog) {
		return new EmailDataSource() {

			@Override
			public String getSubjetct() {
				return emailLog.getSubject();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();
				content.add(emailLog.getContent());
				return content;
			}

		};
	}

	public void initData(Contract contract) {
		this.contract = contract;
		refresh();
	}

	private void refresh() {
		resourceMap.clear();
		container.removeAllItems();
		List<Contractresource> resources = contractresourceService.findByContract(contract);
		for (Contractresource resource : resources) {
			if (contract.getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem())) {
				resourceMap.put(resource.getCounterpartyResource().getId(), resource.getCounterpartyResource());
				resourceMap.put(resource.getId(), resource.getCounterpartyResource());
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "Resource"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "Nomination"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "Movement"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "LoadParameter"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "CIQParameter"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "DisportDeclaration"));

			} else {
				resourceMap.put(resource.getId(), resource);
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "Resource"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "Nomination"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "Movement"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "LoadParameter"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "CIQParameter"));
				container.addAll(emailLogService.findByLinkIdAndLinkType(resource.getId(), "DisportDeclaration"));
			}
		}
	}
}
