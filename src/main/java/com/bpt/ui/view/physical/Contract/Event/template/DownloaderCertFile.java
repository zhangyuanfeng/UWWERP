package com.bpt.ui.view.physical.Contract.Event.template;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.util.FileUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.downloader.StreamSourceAsExcelTemplate;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ItemEnum;
import com.vaadin.server.VaadinSession;

@Component
@Scope("prototype")
public class DownloaderCertFile {
	private ApplicationContext context;

	private ContractShipmentEventService contractShipmentEventService;
	private BLResourceMappingService blResourceMappingService;
	private FtpService ftpService;

	public DownloaderCertFile(@Autowired ApplicationContext context) {
		this.context = context;
		ftpService = context.getBean(FtpService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
	}

	public List<ContractEventFile> downloaderCertFile(Contractresource resource, FileTemplate template) {
		List<ContractEventFile> contractEventFileList = new ArrayList<>();

		// 获取模版文件名称
		String filename = template.getPath();

		// 模版
		CertOfAnalysis certOfAnalysis = null;
		CertOfOrigin certOfOrigin = null;
		CertOfWeight certOfWeight = null;

		if (filename.equals("Cert_Of_Analysis.xlsx")) {
			certOfAnalysis = context.getBean(CertOfAnalysis.class);
		} else if (filename.equals("Cert_Of_Origin.xlsx")) {
			certOfOrigin = context.getBean(CertOfOrigin.class);
		} else if (filename.equals("Cert_Of_Weight.xlsx")) {
			certOfWeight = context.getBean(CertOfWeight.class);
		} else {
			NotificationUtil.error("Template not found!");
			return contractEventFileList;
		}

		List<BLResourceMapping> list = blResourceMappingService.findByContractResource(resource);
		if (ObjectUtils.isEmpty(list)) {
			NotificationUtil.error("The Invoice has not any one bill of lading.");
			return contractEventFileList;
		}

		// 设置船信息
		Item eventType = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

		StreamSourceAsExcelTemplate excelTemplate = context.getBean(StreamSourceAsExcelTemplate.class);

		for (BLResourceMapping blResourceMapping : list) {
			Ship ship = null;

			List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
					eventType);
			for (ContractShipmentEvent event : events) {
				if (event.getVessel() != null) {
					ship = event.getVessel();
					break;
				}
			}

			Map<String, Object> map = new HashMap<String, Object>();

			if (filename.equals("Cert_Of_Analysis.xlsx")) {
				map = certOfAnalysis.getConfig(blResourceMapping.getBl(), resource, ship);
			} else if (filename.equals("Cert_Of_Origin.xlsx")) {
				map = certOfOrigin.getConfig(blResourceMapping.getBl(), resource, ship);
			} else if (filename.equals("Cert_Of_Weight.xlsx")) {
				map = certOfWeight.getConfig(blResourceMapping.getBl(), resource, ship);
			}

			// 根据合同数据以及模板文件，进行初始化
			String name = template.getName();
			String waterRemark = "";// WaterRemarkContract.OrginalWaterRemark;
			if (name != null && name.startsWith(WaterRemarkContract.CopyWaterRemark))
				waterRemark = WaterRemarkContract.CopyWaterRemark;

			excelTemplate.initData(map, filename, waterRemark);

			// 生成处理后的数据
			ByteArrayInputStream inputStream = (ByteArrayInputStream) excelTemplate.getStream();
			// 生成新文件名，保存到FTP中的文件名
			String newFilename = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(filename);
			// FTP文件处理器
			try {
				ftpService.storeFile("EventFile", newFilename, inputStream);
				

				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile
						.setFileName("BL_" + blResourceMapping.getBl().getBlRef() + "_" + waterRemark + "_" + filename);
				contractEventFile.setFileLocation(newFilename);
				contractEventFile.setFileDescription("模版生成" + waterRemark + "版本文件" + filename);
				contractEventFile.setEventLinkId(resource.getContract().getId());
				contractEventFile.setEventLinkType("Contract");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setUploadTime(new Date());

				contractEventFileList.add(contractEventFile);
			} catch (Exception e) {
				NotificationUtil.error(e.getMessage());
				return contractEventFileList;
			}

		}

		return contractEventFileList;
	}

	public List<ContractEventFile> downloaderCertFile(Contract contract, FileTemplate template) {
		List<ContractEventFile> contractEventFileList = new ArrayList<>();

		// 获取模版文件名称
		String filename = template.getPath();

		// 模版
		CertOfAnalysis certOfAnalysis = null;
		CertOfOrigin certOfOrigin = null;
		CertOfWeight certOfWeight = null;

		if (filename.equals("Cert_Of_Analysis.xlsx")) {
			certOfAnalysis = context.getBean(CertOfAnalysis.class);
		} else if (filename.equals("Cert_Of_Origin.xlsx")) {
			certOfOrigin = context.getBean(CertOfOrigin.class);
		} else if (filename.equals("Cert_Of_Weight.xlsx")) {
			certOfWeight = context.getBean(CertOfWeight.class);
		} else {
			NotificationUtil.error("Template not found!");
			return contractEventFileList;
		}

		List<BLResourceMapping> list = blResourceMappingService.findByContract(contract);
		if (ObjectUtils.isEmpty(list)) {
			NotificationUtil.error("The Invoice has not any one bill of lading.");
			return contractEventFileList;
		}

		// 设置船信息
		Item eventType = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

		StreamSourceAsExcelTemplate excelTemplate = context.getBean(StreamSourceAsExcelTemplate.class);

		Set<Integer> resourceSet = new HashSet<>();
		for (BLResourceMapping blResourceMapping : list) {
			Ship ship = null;

			Contractresource contractresource = blResourceMapping.getContractResource();
			if (!resourceSet.contains(contractresource.getId())) {
				List<ContractShipmentEvent> events = contractShipmentEventService
						.findByContractresourceAndEventId(contractresource, eventType);

				for (ContractShipmentEvent event : events) {
					if (event.getVessel() != null) {
						ship = event.getVessel();
						break;
					}
				}
			}

			Map<String, Object> map = new HashMap<String, Object>();

			if (filename.equals("Cert_Of_Analysis.xlsx")) {
				map = certOfAnalysis.getConfig(blResourceMapping.getBl(), contractresource, ship);
			} else if (filename.equals("Cert_Of_Origin.xlsx")) {
				map = certOfOrigin.getConfig(blResourceMapping.getBl(), contractresource, ship);
			} else if (filename.equals("Cert_Of_Weight.xlsx")) {
				map = certOfWeight.getConfig(blResourceMapping.getBl(), contractresource, ship);
			}

			// 根据合同数据以及模板文件，进行初始化
			String name = template.getName();
			String waterRemark = "";// WaterRemarkContract.OrginalWaterRemark;
			if (name != null && name.startsWith(WaterRemarkContract.CopyWaterRemark))
				waterRemark = WaterRemarkContract.CopyWaterRemark;

			excelTemplate.initData(map, filename, waterRemark);

			// 生成处理后的数据
			ByteArrayInputStream inputStream = (ByteArrayInputStream) excelTemplate.getStream();
			// 生成新文件名，保存到FTP中的文件名
			String newFilename = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(filename);
			// FTP文件处理器

			try {
				ftpService.storeFile("EventFile", newFilename, inputStream);
				
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile
						.setFileName("BL_" + blResourceMapping.getBl().getBlRef() + "_" + waterRemark + "_" + filename);
				contractEventFile.setFileLocation(newFilename);
				contractEventFile.setFileDescription("模版生成" + waterRemark + "版本文件" + filename);
				contractEventFile.setEventLinkId(contract.getId());
				contractEventFile.setEventLinkType("Contract");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setUploadTime(new Date());

				contractEventFileList.add(contractEventFile);
			} catch (Exception e) {
				NotificationUtil.error(e.getMessage());
				return contractEventFileList;
			}
			
		}

		return contractEventFileList;
	}

	public List<DownloadFile> downloadCertFile(Contract contract, FileTemplate template) {
		List<DownloadFile> downloadFiles = new ArrayList<>();

		// 获取模版文件名称
		String filename = template.getPath();

		// 模版
		CertOfAnalysis certOfAnalysis = null;
		CertOfOrigin certOfOrigin = null;
		CertOfWeight certOfWeight = null;

		if (filename.equals("Cert_Of_Analysis.xlsx")) {
			certOfAnalysis = context.getBean(CertOfAnalysis.class);
		} else if (filename.equals("Cert_Of_Origin.xlsx")) {
			certOfOrigin = context.getBean(CertOfOrigin.class);
		} else if (filename.equals("Cert_Of_Weight.xlsx")) {
			certOfWeight = context.getBean(CertOfWeight.class);
		} else {
			NotificationUtil.error("Template not found!");
			return downloadFiles;
		}

		List<BLResourceMapping> list = blResourceMappingService.findByContract(contract);
		if (ObjectUtils.isEmpty(list)) {
			NotificationUtil.error("The Invoice has not any one bill of lading.");
			return downloadFiles;
		}

		// 设置船信息
		Item eventType = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

		StreamSourceAsExcelTemplate excelTemplate = context.getBean(StreamSourceAsExcelTemplate.class);

		Set<Integer> resourceSet = new HashSet<>();
		for (BLResourceMapping blResourceMapping : list) {
			Ship ship = null;

			Contractresource contractresource = blResourceMapping.getContractResource();
			if (!resourceSet.contains(contractresource.getId())) {
				List<ContractShipmentEvent> events = contractShipmentEventService
						.findByContractresourceAndEventId(contractresource, eventType);

				for (ContractShipmentEvent event : events) {
					if (event.getVessel() != null) {
						ship = event.getVessel();
						break;
					}
				}
			}

			Map<String, Object> map = new HashMap<String, Object>();

			if (filename.equals("Cert_Of_Analysis.xlsx")) {
				map = certOfAnalysis.getConfig(blResourceMapping.getBl(), contractresource, ship);
			} else if (filename.equals("Cert_Of_Origin.xlsx")) {
				map = certOfOrigin.getConfig(blResourceMapping.getBl(), contractresource, ship);
			} else if (filename.equals("Cert_Of_Weight.xlsx")) {
				map = certOfWeight.getConfig(blResourceMapping.getBl(), contractresource, ship);
			}

			// 根据合同数据以及模板文件，进行初始化
			String name = template.getName();
			String waterRemark = "";// WaterRemarkContract.OrginalWaterRemark;
			if (name != null && name.startsWith(WaterRemarkContract.CopyWaterRemark))
				waterRemark = WaterRemarkContract.CopyWaterRemark;
			excelTemplate.initData(map, filename, waterRemark);

			// 生成处理后的数据
			ByteArrayInputStream inputStream = (ByteArrayInputStream) excelTemplate.getStream();

			DownloadFile downloadFile = new DownloadFile();
			downloadFile.setFilename("BL_" + blResourceMapping.getBl().getBlRef() + "_" + waterRemark + "_" + filename);
			downloadFile.setInputStream(inputStream);
			downloadFiles.add(downloadFile);			
		}

		return downloadFiles;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
