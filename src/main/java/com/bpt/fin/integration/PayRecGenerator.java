package com.bpt.fin.integration;

import java.lang.reflect.InvocationTargetException;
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
		
		
		List<PayRecIntegrationData>list = svc.findByInvDate(startDate,endDate);
		//retry failed generation
		for(PayRecIntegrationData d: list){
			//only process the rows that is ready for xml generation
			if(d.getPostFlag() == PostFlagConst.Pending_File_Gen){
				try{
					generateFile(d,getFilePath(d),new FinIntegrationPayRecConst(),"Pay_RecList","Pay_Rec");
					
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

	private String getFilePath(PayRecIntegrationData data){
		return "d:/ARAP_Inoivce/"+data.getPayRecNo().replaceAll("/", "-")+".xml";
	}
	
	public void execute(DelegateExecution execution) throws Exception {
		Date date = new Date(System.currentTimeMillis());
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
//		cal.set(Calendar.MONTH, Calendar.MAY);
//		cal.set(Calendar.DAY_OF_MONTH, 1);
//		cal.set(Calendar.HOUR_OF_DAY, 0);
//		cal.set(Calendar.MINUTE, 0);
//		cal.set(Calendar.SECOND, 0);
//		cal.set(Calendar.MILLISECOND, 0);
		Date endDate = cal.getTime();
		cal.roll(Calendar.DATE, -1);
		Date startDate = cal.getTime();
		
//		cal.set(Calendar.MONTH, Calendar.JUNE);
//		cal.set(Calendar.DAY_OF_MONTH, 28);
//		cal.set(Calendar.HOUR_OF_DAY, 23);
//		cal.set(Calendar.MINUTE, 59);
//		cal.set(Calendar.SECOND, 59);
//		cal.set(Calendar.MILLISECOND, 999);
		
		
		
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
