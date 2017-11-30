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

import com.bpt.entity.ArApIntegrationData;
import com.bpt.service.FinPostingLogService;
import com.bpt.service.InvPostingEntryService;
import com.constant.FinIntegrationConst;
import com.constant.FinPostingTypeConst;
import com.constant.ItemEnum;
import com.constant.PostFlagConst;
@Configuration
public class ArApGenerator implements FinGenerator{// implements JavaDelegate {
	
	@Autowired
	private InvPostingEntryService svc;
	@Autowired
	private FinPostingLogService finPostingLogSvc;
	private final Logger logger = LoggerFactory.getLogger(ArApGenerator.class);
	
	// an invoice should only appear twice at most - confirmed and cancel (if there is any)
	
	public void process(Date startDate, Date endDate){
		//process the confirmed
		List<ArApIntegrationData>confirmedList = svc.findByInvDate(startDate,endDate,null,ItemEnum.getInstance().INV_STATUS_Approved.getId(),ItemEnum.getInstance().INV_STATUS_Completed.getId());
		svc.save(confirmedList);
		//process the failed
 		List<ArApIntegrationData>failedList = svc.findByPostFlagFailed();
 		//find latest info for failed list
 		List<ArApIntegrationData>updateFailedList = svc.findByInvDate(null,null,failedList,null);
		//update everything except id
 		for(ArApIntegrationData toSave : updateFailedList){
 			toSave.setId(failedList.stream().filter(x->x.getInvNo().equalsIgnoreCase(toSave.getInvNo())).findFirst().get().getId());
 			toSave.setAction(failedList.stream().filter(x->x.getInvNo().equalsIgnoreCase(toSave.getInvNo())).findFirst().get().getAction());
 			svc.save(toSave);
 		}
 		//generate file
 		generateFile(svc.findByPostFlag(PostFlagConst.Pending_File_Gen));
		
 		//process the cancel
		List<ArApIntegrationData>cancelList = svc.findByInvDate(startDate,endDate,null,ItemEnum.getInstance().INV_STATUS_Cancel.getId());
		cancelList = processCancel(cancelList);
		svc.save(cancelList);
		generateFile(svc.findByPostFlag(PostFlagConst.Pending_File_Gen));
		
		// generate file at last
 				
	}
	
	private void generateFile(List<ArApIntegrationData> list){
		Date da = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("YYYYMMddHHmmss");
		String subDateFolder = sdf.format(da);
		
		for(ArApIntegrationData d: list){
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
	private List<ArApIntegrationData> processCancel(List<ArApIntegrationData> list){
		List<ArApIntegrationData> result = new ArrayList<ArApIntegrationData>();
		
		for(ArApIntegrationData d:list){
			
			//for all cancellation the reversal should be filed
			ArApIntegrationData prevPost = svc.findByInvNoAndAction(d.getInvNo(),"M");
			
			if(prevPost == null){
				
			}else {
				result.add(d);
			}
		}
		
		return result;
	}
	
	private String getFilePath(String subDateFolder, ArApIntegrationData data){
//		Date d = new Date();
//		SimpleDateFormat sdf = new SimpleDateFormat("YYYYMMddHHmmss");
		return "d:/ARAP_Inoivce/Invoice/"+subDateFolder+"/"+data.getInvNo().replaceAll("/", "-")+".xml";
		//return "d:/ARAP_Inoivce/"+data.getInvNo().replaceAll("/", "-")+".xml";
		
	}
	
	public void execute(DelegateExecution execution) throws Exception {
		Date date = new Date(System.currentTimeMillis());
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);

		Date endDate = cal.getTime();
		
		cal.roll(Calendar.DATE, -1);
		Date startDate = cal.getTime();
		try{
			logger.info("------------------ Activit Timer Task Called ------------------------");
			int logId = finPostingLogSvc.createLog(FinPostingTypeConst.PayRec_Posting, startDate);
			process(startDate,endDate);
			finPostingLogSvc.updateEndTime(logId);
			logger.info("------------------ Activit Timer Task Succeed ------------------------");
		}catch(Exception e){
			e.printStackTrace();
			logger.info("------------------ Activit Timer Task Failed ------------------------");
		}
		
	}
}
