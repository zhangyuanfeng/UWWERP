package com.bpt.activiti.view;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.view.physical.Contract.LC.LCCardWraper;
import com.bpt.ui.view.physical.Contract.LC.template.ImportApproval;
import com.bpt.ui.view.physical.Contract.LC.template.LCApplication;
import com.bpt.ui.view.physical.Contract.LC.template.LCExcelTemplate;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class LCApproveView extends CustomComponent {

	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CommodityService commodityService;
	private VerticalLayout mainLayout;

	private Label resourceRefVal;
	private Label vesselVal;
	private Label commidityVal;
	private Button btnChain;
	private Button importApprovalDownload;

	@PostConstruct
	private void initUI() {
		Panel panel = new Panel();
		setCompositionRoot(panel);

		VerticalLayout layout = new VerticalLayout();
		layout.setSpacing(true);
		layout.setMargin(true);
		panel.setContent(layout);

		HorizontalLayout horizontalLayout = buildDownloadLayout();
		layout.addComponent(horizontalLayout);

		GridLayout headerLayout = buildHeaderInfo();
		layout.addComponent(headerLayout);

		mainLayout = new VerticalLayout();
		layout.addComponent(mainLayout);
	}

	private HorizontalLayout buildDownloadLayout() {
		// LC浏览的布局
		HorizontalLayout headerLayout = new HorizontalLayout();
		headerLayout.setWidth("100%");

		Label PriceDetailLayer = new Label("Detail");

		// LC浏览按钮
		btnChain = new Button("LC_Application.xlsx");
		btnChain.addStyleName("erp-btn erp-primary");
		btnChain.setIcon(FontAwesome.DOWNLOAD);
		headerLayout.addComponents(PriceDetailLayer, btnChain);
		headerLayout.setComponentAlignment(PriceDetailLayer, Alignment.MIDDLE_LEFT);
		headerLayout.setComponentAlignment(btnChain, Alignment.MIDDLE_RIGHT);

		importApprovalDownload = new Button("Download : Import Approval");
		headerLayout.addComponent(importApprovalDownload);
		headerLayout.setComponentAlignment(importApprovalDownload, Alignment.MIDDLE_RIGHT);
		importApprovalDownload.addStyleName("erp-btn erp-primary");
		importApprovalDownload.setIcon(FontAwesome.DOWNLOAD);
		
		return headerLayout;
	}

	private GridLayout buildHeaderInfo() {
		/**
		 * 显示资源号，船名，货物的布局
		 */
		GridLayout headgridLayout = new GridLayout(6, 1);
		headgridLayout.addStyleName("erp-form-view");
		headgridLayout.setWidth("100%");

		Label resourceRef = new Label(StringConstants.RESOURCE_REF + ":");
		resourceRef.addStyleName("erp-control-label erp-txt-orange erp-fb");
		resourceRefVal = new Label();
		resourceRefVal.addStyleName("erp-form-control");

		Label vessel = new Label(StringConstants.Vessel + ":");
		vessel.addStyleName("erp-control-label erp-txt-orange erp-fb");
		vesselVal = new Label();
		vesselVal.addStyleName("erp-form-control");

		Label commidity = new Label(StringConstants.COMMODITY + ":");
		commidity.addStyleName("erp-control-label erp-txt-orange erp-fb");
		commidityVal = new Label();
		commidityVal.addStyleName("erp-form-control");

		headgridLayout.addComponent(resourceRef, 0, 0);
		headgridLayout.addComponent(resourceRefVal, 1, 0);
		headgridLayout.addComponent(vessel, 2, 0);
		headgridLayout.addComponent(vesselVal, 3, 0);
		headgridLayout.addComponent(commidity, 4, 0);
		headgridLayout.addComponent(commidityVal, 5, 0);

		return headgridLayout;
	}

	public void initBrowseData(Letterofcredit letterofcredit) {
		initDownloadInfo(letterofcredit);
		initHeaderInfo(letterofcredit);
		initMainInfo(letterofcredit);
	}

	private void initDownloadInfo(Letterofcredit letterofcredit) {
		// 下载LC
		LCApplication lcApplication = context.getBean(LCApplication.class);

		LCExcelTemplate lcApplicationTemplate = context.getBean(LCExcelTemplate.class);
		// 根据合同数据以及模板文件，进行初始化
		lcApplicationTemplate.initData(lcApplication.getConfig(letterofcredit), "LC_Application.xlsx");

		StreamResource lcApplicationResource = new StreamResource(lcApplicationTemplate, "LC_Application.xlsx");
		FileDownloader lcApplicationDownloader = new FileDownloader(lcApplicationResource);
		lcApplicationDownloader.extend(btnChain);
		
		StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
		ImportApproval importApproval = context.getBean(ImportApproval.class);

		// 根据合同数据以及模板文件，进行初始化
		wordTemplate.initData(importApproval.getConfig(letterofcredit), StringConstants.ImportApprovalWordTemplateName);

		DownloaderUtil importApprovalDownloader2 = new DownloaderUtil(wordTemplate, "Import_Approval.docx");
		importApprovalDownloader2.extend(importApprovalDownload);
	}

	private void initMainInfo(Letterofcredit letterofcredit) {
		mainLayout.removeAllComponents();

		LetterofcreditHist current = new LetterofcreditHist();
		current.paste(letterofcredit);

		LCCardWraper lcCardWraper = context.getBean(LCCardWraper.class);
		lcCardWraper.initData(current, current, false, false, false);
		lcCardWraper.setWidth("100%");
		mainLayout.addComponent(lcCardWraper);
	}

	private void initHeaderInfo(Letterofcredit letterofcredit) {
		// 资源编号
		String resourceRefNo = "";
		// 船名
		String vesselName = "";
		// 货种
		String commidityName = "";
		// 资源编号-LC
		List<LcResourceMapping> lcresourceMappings = lcResourceService.findByLetterofcredit(letterofcredit);
		Set<String> resourceNoSet = new HashSet<String>();
		Set<String> vesselSet = new HashSet<String>();
		Set<String> resourceNameSet = new HashSet<String>();
		StringBuffer resourceNo = new StringBuffer();
		StringBuffer vessel = new StringBuffer();
		StringBuffer commidity = new StringBuffer();
		for (LcResourceMapping LcResourceMapping : lcresourceMappings) {
			if (LcResourceMapping.getResource() != null) {
				Contractresource tmp = LcResourceMapping.getResource();
				if (!resourceNoSet.contains(tmp.getResourceRef())) {
					resourceNo.append(resourceNoSet.size() > 0 ? "/" : "").append(tmp.getResourceRef());

					resourceNoSet.add(tmp.getResourceRef());
				}

				// 货种-LC
				// 货种-LC
				Commodity commodity = commodityService.findById(tmp.getCommodityId());
				if (!resourceNameSet.contains(commodity.getShortName())) {
					commidity.append(resourceNameSet.size() > 0 ? "/" : "").append(commodity.getShortName());
					resourceNameSet.add(commodity.getShortName());
				}
				// 船名-LC
				ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
						.findByContractresourceAndEventName(tmp, "Vessel Nomination");
				if (contractShipmentEvent != null && contractShipmentEvent.getVessel() != null) {
					if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
						vessel.append(vesselSet.size() > 0 ? "/" : "")
								.append(contractShipmentEvent.getVessel().getName());

						vesselSet.add(contractShipmentEvent.getVessel().getName());
					}
				}
			}
		}
		if (resourceNo.length() > 0)
			resourceRefNo = resourceNo.toString();
		if (vessel.length() > 0)
			vesselName = vessel.toString();
		if (commidity.length() > 0)
			commidityName = commidity.toString();
		resourceRefVal.setValue(resourceRefNo);
		vesselVal.setValue(vesselName);
		commidityVal.setValue(commidityName);
	}
}
