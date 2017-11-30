package com.bpt.fin.integration;

import java.lang.reflect.InvocationTargetException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.activiti.engine.delegate.DelegateExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import com.bpt.entity.PayRecIntegrationData;
import com.bpt.service.FinPostingLogService;
import com.bpt.service.PayRecPostingEntryService;
import com.constant.FinIntegrationPayRecConst;
import com.constant.FinPostingTypeConst;
import com.constant.PostFlagConst;

@Configuration
public class PayRecGenerator implements FinGenerator {
	@Autowired
	private PayRecPostingEntryService svc;
	@Autowired
	private FinPostingLogService finPostingLogSvc;
	
	private final Logger logger = LoggerFactory.getLogger(PayRecGenerator.class);

	public void process(Date startDate, Date endDate) {
		Date da = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("YYYYMMddHHmmss");
		String subDateFolder = sdf.format(da);
		
		List<PayRecIntegrationData>list = svc.findByInvDate(startDate,endDate);
		
		List<String> paymentIds = list.stream().map(x->x.getPayRecNo()).distinct().collect(Collectors.toList());
		
		//retry failed generation
		for(String id : paymentIds){
			
			List<PayRecIntegrationData> listData = list.stream().filter(x->x.getPayRecNo().equalsIgnoreCase(id)).collect(Collectors.toList());
			
			//check if all data in listdata is ready for generation
			boolean isReady = true;
			for(PayRecIntegrationData d : listData){
				isReady = isReady && (d.getPostFlag() == PostFlagConst.Pending_File_Gen);
			}
			
			//only process the rows that is ready for xml generation
			if(isReady){
				try{
					generateFile(getFilePath(subDateFolder,id),new FinIntegrationPayRecConst(),"Pay_RecList","Pay_Rec",listData.toArray());
					
					for (PayRecIntegrationData d : listData){
						d.setPostFlag(PostFlagConst.File_Gen_Success);
						d.setPostTime(new Date());
					}
				}catch (ParserConfigurationException|NoSuchMethodException
						|SecurityException|IllegalAccessException
						|IllegalArgumentException|InvocationTargetException
						|TransformerException|NullPointerException pce) {
					pce.printStackTrace();
					for(PayRecIntegrationData d:listData){
						d.setPostFlag(PostFlagConst.File_Gen_Failed);
					}
				} 
				svc.save(listData);
			}
		}
	}

	private String getFilePath(String subDateFolder, String data){
//		Date d = new Date();
//		SimpleDateFormat sdf = new SimpleDateFormat("YYYYMMddHHmmss");
		return "d:/ARAP_Inoivce/Payrec/"+subDateFolder+"/"+data.replaceAll("/", "-")+".xml";
//		return "d:/ARAP_Inoivce/"+data.replaceAll("/", "-")+".xml";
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
