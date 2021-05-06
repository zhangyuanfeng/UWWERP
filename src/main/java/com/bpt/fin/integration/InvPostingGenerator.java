package com.bpt.fin.integration;

import java.lang.reflect.InvocationTargetException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.activiti.engine.delegate.DelegateExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import com.bpt.entity.InvPostingEntry;
import com.bpt.BPTSettings;
import com.bpt.entity.FinPostingLog;
import com.bpt.service.FinPostingLogService;
import com.bpt.service.InvPostingEntryService;
import com.constant.FinIntegrationConst;
import com.constant.ItemEnum;
import com.constant.PostFlagConst;
@Configuration
public class InvPostingGenerator implements FinGenerator{// implements JavaDelegate {
	
	@Autowired
	private InvPostingEntryService svc;
	@Autowired
	private FinPostingLogService finPostingLogSvc;
	@Autowired
	private BPTSettings bptSettings;
	private final Logger logger = LoggerFactory.getLogger(InvPostingGenerator.class);
	
	// an invoice should only appear twice at most - confirmed and cancel (if there is any)
	
	public void process(Date startDate, Date endDate){
		// starting a log
		FinPostingLog log = finPostingLogSvc.startNewLog("INVOICE", startDate, endDate);
		Date da = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String subDateFolder = sdf.format(startDate);
		
		//process the confirmed
		List<InvPostingEntry>confirmedList = svc.findByInvDate(log,startDate,endDate,null,ItemEnum.getInstance().INV_STATUS_Approved.getId(),ItemEnum.getInstance().INV_STATUS_Completed.getId());
		svc.save(confirmedList);
		//process the failed
 		List<InvPostingEntry>failedList = svc.findByPostFlagFailed();
 		//find latest info for failed list
 		List<InvPostingEntry>updateFailedList = svc.findByInvDate(log,null,null,failedList,null);
 		svc.save(updateFailedList);
 		//generate file
 		generateFile(subDateFolder,svc.findByPostFlag(PostFlagConst.Pending_File_Gen));
		
 		//process the cancel - if invoice is cancel in the system. 
		List<InvPostingEntry>cancelList = svc.findByInvDate(log,startDate,endDate,null,ItemEnum.getInstance().INV_STATUS_Cancel.getId());
		
		//CancelList - only generate the reverse xml is previously generated the invoice
		for(InvPostingEntry cancelEntry : cancelList) {
			//posted before including both invoice and reversed invoice
			List<InvPostingEntry> postedBefore = svc.findByInvNoAndPostFlag(cancelEntry.getInvNo(), PostFlagConst.File_Gen_Success);
			//Reverse posting must be in pair with posting - there is a change that one single invoice is being updated multiple times
			// posting -> cancel -> post agin -> cancel again , the second post of cancel should be paired with the second post
			// so if the list is odd, then post the cancel, otherwise don't post
			
			int size = 0;
			if(postedBefore == null) { // no previous record found
			}else {
				size = postedBefore.size();
			}
			
			if(size % 2 !=0) { //odd number
				
			}else { //event
				cancelEntry.setPostFlag(PostFlagConst.Cancel_But_Posting_Not_Generated_Before);
			}
		}
		svc.save(cancelList);
		
		cancelList = processCancel(cancelList);
		
		// generate file at last
		generateFile(subDateFolder,svc.findByPostFlag(PostFlagConst.Pending_File_Gen));
		
		finPostingLogSvc.updateEndTime(log);
	}
	
	private void generateFile(String subDateFolder, List<InvPostingEntry> list){
		
		for(InvPostingEntry d: list){
			//only process the rows that is ready for xml generation
			if(d.getPostFlag() == PostFlagConst.Pending_File_Gen){
				try{
					generateFile(getFilePath(subDateFolder,d),new FinIntegrationConst(),"InvoiceList","Invoice",d);
					
					d.setPostFlag(PostFlagConst.File_Gen_Success);
					d.setPostTime(new Date());
				}catch (ParserConfigurationException|NoSuchMethodException
						|SecurityException|IllegalAccessException
						|IllegalArgumentException|InvocationTargetException
						|TransformerException|NullPointerException pce) {
					pce.printStackTrace();
					d.setPostFlag(PostFlagConst.File_Gen_Failed);
				} 
				
				svc.save(d);
			}
		}
	}

	//for cancelled, if will needed to generate a reversal if the file if it is previously generated
	//if not posted before mark with 
	private List<InvPostingEntry> processCancel(List<InvPostingEntry> list){
		List<InvPostingEntry> result = new ArrayList<InvPostingEntry>();
		
		for(InvPostingEntry d:list){
			
			//for all cancellation the reversal should be filed
//			InvPostingEntry prevPost = svc.findByInvNoAndAction(d.getInvNo(),"M");
			
//			if(prevPost == null){
//				
//			}else {
			result.add(d);
//			}
		}
		
		return result;
	}
	
	private String getFilePath(String subDateFolder, InvPostingEntry data){
		return "d:/ARAP_Inoivce/Invoice/"+subDateFolder+"/"+data.getInvNo().replaceAll("/", "-")+".xml";
	}
	
	public void execute(DelegateExecution execution) throws Exception {
		Date date = new Date(System.currentTimeMillis());
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);

		Date endDate = cal.getTime();
		
		cal.add(Calendar.DATE, -1);
		Date startDate = cal.getTime();
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			try{
				logger.info("------------------ Activit Timer Task Called ------------------------");
				process(startDate,endDate);
				logger.info("------------------ Activit Timer Task Succeed ------------------------");
			}catch(Exception e){
				e.printStackTrace();
				logger.info("------------------ Activit Timer Task Failed ------------------------");
			}
		}else {
			logger.info("cronJob turnoff");
		}
		
	}
}
