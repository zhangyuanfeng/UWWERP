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

import com.bpt.entity.FinPostingLog;
import com.bpt.entity.PayRecPostingEntry;
import com.bpt.service.FinPostingLogService;
import com.bpt.service.PayRecPostingEntryService;
import com.constant.FinIntegrationPayRecConst;
import com.constant.PostFlagConst;

@Configuration
public class PayRecPostingGenerator implements FinGenerator {
	@Autowired
	private PayRecPostingEntryService svc;
	@Autowired
	private FinPostingLogService finPostingLogSvc;
	
	private final Logger logger = LoggerFactory.getLogger(PayRecPostingGenerator.class);

	public void process(Date startDate, Date endDate) {
		//Starting Posting Log
		FinPostingLog log = finPostingLogSvc.startNewLog("PAY_REC", startDate, endDate);
		
		Date da = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String subDateFolder = sdf.format(startDate);
		
		List<PayRecPostingEntry>list = svc.findByInvDate(log, startDate,endDate);
		
		List<String> paymentIds = list.stream().map(x->x.getPayRecNo()).distinct().collect(Collectors.toList());
		
		logger.info("PaymentListSize:"+list.size());
		
		//retry failed generation
		for(String id : paymentIds){
			
			List<PayRecPostingEntry> listData = list.stream().filter(x->x.getPayRecNo().equalsIgnoreCase(id)).collect(Collectors.toList());
			
			//check if all data in listdata is ready for generation
			boolean isReady = true;
			for(PayRecPostingEntry d : listData){
				isReady = isReady && (d.getPostFlag() == PostFlagConst.Pending_File_Gen);
			}
			
			//only process the rows that is ready for xml generation
			if(isReady){
				try{
					generateFile(getFilePath(subDateFolder,id),new FinIntegrationPayRecConst(),"Pay_RecList","Pay_Rec",listData.toArray());
					
					for (PayRecPostingEntry d : listData){
						d.setPostFlag(PostFlagConst.File_Gen_Success);
						d.setPostTime(new Date());
					}
				}catch (ParserConfigurationException|NoSuchMethodException
						|SecurityException|IllegalAccessException
						|IllegalArgumentException|InvocationTargetException
						|TransformerException|NullPointerException pce) {
					pce.printStackTrace();
					for(PayRecPostingEntry d:listData){
						d.setPostFlag(PostFlagConst.File_Gen_Failed);
					}
				} 
				svc.save(listData);
			}
		}
		
		//End Posting Log
		finPostingLogSvc.updateEndTime(log);
	}

	private String getFilePath(String subDateFolder, String data){
		return "c:/ARAP_Inoivce/Payrec/"+subDateFolder+"/"+data.replaceAll("/", "-")+".xml";
	}
	
	public void execute(DelegateExecution execution) throws Exception {
		Date date = new Date(System.currentTimeMillis());
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		Date endDate = cal.getTime();
		cal.add(Calendar.DATE, -1);
		Date startDate = cal.getTime();
		
		try{
			logger.info("------------------ Activit Timer Task Called ------------------------");
			process(startDate,endDate);
			logger.info("------------------ Activit Timer Task Succeed ------------------------");
		}catch(Exception e){
			e.printStackTrace();
			logger.info("------------------ Activit Timer Task Failed ------------------------");
		}
		
	}
}
