package com.bpt.ui.view.filecenter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.manage.item.item.ItemRefresh;
import com.bpt.ui.view.manage.item.item.create.CreateItemByGroupWindowImpl;
import com.bpt.ui.view.manage.item.item.edit.EditItemByGroupView;
import com.bpt.ui.view.manage.item.item.edit.EditItemByGroupViewImpl;
import com.bpt.ui.view.physical.Contract.blpool.ApplyBLTransferWindow;
import com.bpt.util.NotificationUtil;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.v7.event.FieldEvents.TextChangeListener;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@Component
@UIScope
public class FileSheet extends CustomComponent {

	private Table table;
	private BeanItemContainer<ContractEventFile> container;
	private ApplicationContext context;
	private TextField searchText;
	private Button searchBtn;
	private Button add;
	
	private ItemService itemService;
	private ContractEventFileService contractEventFileService;
	private FtpService ftpService;
	private CompanyTeamService companyTeamService;
	private UserMemeberRepository userMemberRepository;
	
	private Integer itemId;
	
	private List<ContractEventFile> fileList;
	
	public FileSheet(@Autowired ApplicationContext context) {
		this.context = context;
		itemService = context.getBean(ItemService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		ftpService = context.getBean(FtpService.class);
		companyTeamService = context.getBean(CompanyTeamService.class);
		userMemberRepository = context.getBean(UserMemeberRepository.class);
		init();
	}

	private void init() {
		setSizeFull();
		setCaption("Templates List");
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		// 查询布局
		CssLayout operationLayout = buildOptionLayout();
		mainLayout.addComponent(operationLayout);

		//表格
		Table table = buildTable();
		table.setSizeFull();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
		
		setCompositionRoot(mainLayout);
		initEvent();
	}
	
	private CssLayout buildOptionLayout(){
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 添加
		add = new Button(StringConstants.UPLAOD);
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("erp-btn erp-primary erp-pull-right");
		
		if(checkEditRight()){	
			headerLayout.addComponent(add);
		}
		return headerLayout;
	}
	
	private Table buildTable() {

				// 表格
				table = new Table();
				table.setSizeFull();
				table.addStyleName("erp-table erp-table-striped");

				// table.setPageLength(7);
				container = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
				table.setContainerDataSource(container);
				table.setColumnHeader("fileName", StringConstants.FILE_NAME);
				table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
				table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
				table.setColumnHeader("fileDescription", StringConstants.DESCRIPTION);
				table.setColumnHeader("action", StringConstants.ACTION);
				table.setWidth("100%");

				table.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
					@Override
					public Object generateCell(Table source, Object itemId, Object columnId) {
						ContractEventFile contractEventFile = (ContractEventFile) itemId;
						if (contractEventFile.getUpLoadUser() == null)
							return null;
						else
							return new Label(contractEventFile.getUpLoadUser().getUserid());
					}
				});

				table.addGeneratedColumn("action", new ColumnGenerator() { 
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractEventFile contractEventFile = (ContractEventFile) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();
						// Download Button
						Button downloadButton = new Button(FontAwesome.DOWNLOAD);
						downloadButton.addClickListener(e -> {
							String oldname = contractEventFile.getFileName();
							String newName = contractEventFile.getFileLocation();
							StreamSource streamSource = new StreamSource() {

								@Override
								public InputStream getStream() {
									ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
									try {
										ftpService.retrieveFile("EventFile", newName, outputStream);

										return new ByteArrayInputStream(outputStream.toByteArray());
									} catch (Exception e) {
										NotificationUtil.error(e.getMessage());
										return null;
									}
								}
							};
							FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
							fileDownloader.extend(downloadButton);
						});
						operationLayout.addComponents(downloadButton);

						if(checkEditRight()){
							// Delete Button
							ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
							deleteBtn.addClickListener(e -> {
								deleteFile(contractEventFile);
							});
							operationLayout.addComponents(deleteBtn);
						}
						return operationLayout;
					}
				});
				table.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "fileDescription", "action");
		
		return table;
	}
	
	private void deleteFile(ContractEventFile contractEventFile) {
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
			return;
		}
		if (contractEventFile.getId() != null) {
			contractEventFileService.delete(contractEventFile);
		}
		fileList.remove(contractEventFile);
		container.removeAllItems();
		container.addAll(fileList);
	}

	public void initEvent() {
		// 添加
		add.addClickListener(e -> {
			AddFileWindow window = new AddFileWindow(context);
			window.setCaption("Upload New Template");
			window.initData(itemId,this);
			window.setWidth("1200");
			UI.getCurrent().addWindow(window);
		});

	}
	
	public void refresh(){
		List<ContractEventFile> fileList = contractEventFileService.findByEventLinkTypeAndEventLinkId(StringConstants.FILE_TEMPLATE_TYPE, itemId);
		container.removeAllItems();
		container.addAll(fileList);

	}

	public void initItem(int itemId) {
		// TODO Auto-generated method stub
		this.itemId = itemId;
		fileList = new Vector();
		fileList = contractEventFileService.findByEventLinkTypeAndEventLinkId(StringConstants.FILE_TEMPLATE_TYPE, itemId);
		container.removeAllItems();
		container.addAll(fileList);
		Item item = itemService.findById(itemId);
		if(item!=null){
			this.setCaption(item.getName());
		}
	}
	
	private Boolean checkEditRight(){
		Boolean editable = false;
		User user = getCurrentUser();
		CompanyTeam team = companyTeamService.findByTeamName("模板管理");
		UserMemeber editMember = userMemberRepository.findByUserAndTeam(user, team);

		if (editMember != null) {
			editable = true;
		}
		
		return editable;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
