package com.bpt.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Set;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;

import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.FinAuditFile;
import com.bpt.entity.InvPostingEntry;
import com.bpt.repository.ActivityControlRepository;
import com.bpt.repository.FinAuditFileRepository;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.PostFlagConst;
import com.vaadin.server.StreamResource.StreamSource;

@Service
public class FinAuditFileService {

	@Autowired
	private FinAuditFileRepository finAuditFileRepository;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private FtpService ftpService;

	public void downLoadFile(){
		List<FinAuditFile> itemList = (List<FinAuditFile>) finAuditFileRepository.findAll();
		
		for(FinAuditFile item:itemList){
			if(item.getResourceRef()==null){
				continue;
			}
			String resourceRef = item.getResourceRef();
			item.setBlFile(0);
			item.setExportContractFile(0);
			item.setExportInvFile(0);
			item.setImportContractFile(0);
			item.setImportInvFile(0);
			
			Contractresource importResource = contractresourceService.findByResourceRef(resourceRef);
			if(importResource!=null){
				Contract importContract = importResource.getContract();
				
				ContractShipmentEvent createContractEvent = 
						contractShipmentEventService.findByContractAndEventId(importContract, ItemEnum.getInstance().CONTRACT_CREATE.getItem());
				List<ContractEventFile> contractSignFileList =
						contractEventFileService.findByContractShipmentEventAndAttachmentType(createContractEvent, ItemEnum.getInstance().ATTACHMENT_TYPE_CONTRACT_SIGNED.getItem());
				for(ContractEventFile contractSignFile:contractSignFileList){
					String newName = contractSignFile.getFileLocation();
					String filePath = getFilePath(resourceRef,contractSignFile.getFileName());
					saveFile(newName,filePath);
					item.setImportContractFile(1);
				}
				
				List<ContractPayment> paymentList = contractPaymentService.findByContract(importContract);
				for(ContractPayment payment:paymentList){
					if(payment.getPaymentStatus().getId().intValue() == ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getId()||
							payment.getPaymentStatus().getId().intValue() == ItemEnum.getInstance().PAYMENT_STATUS_APPROVED.getId()	){
						List<ContractEventFile> importPaymentFileList = contractEventFileService.findByEventLinkTypeAndEventLinkId("Payment", payment.getId());
						for(ContractEventFile importPaymentFile:importPaymentFileList){
							String newName = importPaymentFile.getFileLocation();
							String filePath = getFilePath(resourceRef,importPaymentFile.getFileName());
							saveFile(newName,filePath);
							item.setImportInvFile(1);
						}
					}
				}
				ContractShipmentEvent BLEvent = 
						contractShipmentEventService.findByContractresourceAndEventName(importResource,ItemEnum.getInstance().CONTRACT_EVENT_LOADING_QUANTITY.getName());
				Set<ContractEventFile> BLFileList = 
						contractEventFileService.findByContractShipmentEvent(BLEvent);
				for(ContractEventFile blFile:BLFileList){
					String newName = blFile.getFileLocation();
					String filePath = getFilePath(resourceRef,blFile.getFileName());
					saveFile(newName,filePath);
					item.setBlFile(1);;
				}
				
				List<Contractresource> exportResourceList = contractresourceService.findByCounterpartyResource(importResource);
				for(Contractresource exportResource:exportResourceList){
					Contract exportContract = exportResource.getContract();
					
					ContractShipmentEvent exportContractEvent = 
							contractShipmentEventService.findByContractAndEventId(exportContract, ItemEnum.getInstance().CONTRACT_CREATE.getItem());
					List<ContractEventFile> exportcontractSignFileList =
							contractEventFileService.findByContractShipmentEventAndAttachmentType(exportContractEvent, ItemEnum.getInstance().ATTACHMENT_TYPE_CONTRACT_SIGNED.getItem());
					for(ContractEventFile contractSignFile:exportcontractSignFileList){
						String newName = contractSignFile.getFileLocation();
						String filePath = getFilePath(resourceRef,contractSignFile.getFileName());
						saveFile(newName,filePath);
						item.setExportContractFile(1);
					}
					
					List<ContractEventFile> exportInvFileList =
							contractEventFileService.findByContractShipmentEventAndAttachmentType(exportContractEvent, ItemEnum.getInstance().ATTACHMENT_TYPE_PRESENTED_DOCS.getItem());
					for(ContractEventFile contractSignFile:exportInvFileList){
						String newName = contractSignFile.getFileLocation();
						String filePath = getFilePath(resourceRef,contractSignFile.getFileName());
						saveFile(newName,filePath);
						item.setExportInvFile(1);
					}
				}
			}
			
			finAuditFileRepository.save(item);
			
		}
		
	}
	
	private void saveFile(String fileName,String filePath){
		StreamSource streamSource = new StreamSource() {
			@Override
			public InputStream getStream() {
				ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
				try {
					ftpService.retrieveFile("EventFile", fileName, outputStream);

					return new ByteArrayInputStream(outputStream.toByteArray());
				} catch (Exception e) {
					NotificationUtil.error(e.getMessage());
					return null;
				}
			}
		};
		
		File f = new File(filePath);
		File dir = new File(f.getParent());
		if(!dir.exists()){
			dir.mkdirs();
		}
		
		try{
			InputStream initialStream = streamSource.getStream();					
			OutputStream outStream = new FileOutputStream(f);
			byte[] buffer = new byte[8 * 1024];
		    int bytesRead;
		    while ((bytesRead = initialStream.read(buffer)) != -1) {
		        outStream.write(buffer, 0, bytesRead);
		    }
		    IOUtils.closeQuietly(initialStream);
		    IOUtils.closeQuietly(outStream);
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	private String getFilePath(String subDateFolder, String fileName){
		return "d:/Finace_Aduit_File/"+subDateFolder+"/"+fileName;
	}

}
