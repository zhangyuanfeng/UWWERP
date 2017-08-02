package com.bpt.fin.integration;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.activiti.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.bpt.entity.ArApIntegrationData;
import com.bpt.service.FinPostingLogService;
import com.bpt.service.InvPostingEntryService;
import com.constant.FinIntegrationConst;
import com.constant.FinPostingTypeConst;
import com.constant.PostFlagConst;
@Configuration
public class ArApGenerator implements FinGenerator{// implements JavaDelegate {
	
	@Autowired
	private InvPostingEntryService svc;
	@Autowired
	private FinPostingLogService finPostingLogSvc;
	
	public void process(Date startDate, Date endDate){
//		Date date = new Date(System.currentTimeMillis());
//		Calendar cal = Calendar.getInstance();
//		cal.setTime(date);
//		cal.set(Calendar.MONTH, Calendar.MAY);
//		cal.set(Calendar.DAY_OF_MONTH, 31);
//		Date endDate = cal.getTime();
////		cal.roll(Calendar.MONTH,-1);
//		
//		Date startDate = cal.getTime();
		
		List<ArApIntegrationData>list = svc.findByInvDate(startDate,endDate);
		//retry failed generation
		for(ArApIntegrationData d: list){
			//only process the rows that is ready for xml generation
			if(d.getPostFlag() == PostFlagConst.Pending_File_Gen){
				try{
					generateFile(d,getFilePath(d),new FinIntegrationConst(),"InvoiceList","Invoice");
					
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
//		//retry failed
//		List<ArApIntegrationData>failedList = svc.findByPostFlag(PostFlagConst.File_Gen_Failed);
//		for(ArApIntegrationData d: failedList){
//			try{
//				generateFile(d,getFilePath(d),new FinIntegrationConst(),"InvoiceList","Invoice");
//				d.setPostFlag(PostFlagConst.File_Gen_Success);
//				d.setPostTime(new Date());
//			}catch (ParserConfigurationException|NoSuchMethodException
//					|SecurityException|IllegalAccessException
//					|IllegalArgumentException|InvocationTargetException
//					|TransformerException|NullPointerException pce) {
//				pce.printStackTrace();
//				d.setPostFlag(PostFlagConst.File_Gen_Failed);
//			} 
//			
//			svc.save(d);
//		}
//		
//		//update error and retry
//		List<ArApIntegrationData> updateList = svc.findByPostFlag(PostFlagConst.Missing_Doc_Type_Def,PostFlagConst.Missing_Inv_Type_Def,PostFlagConst.Missing_Resource_Ref,PostFlagConst.Missing_Vessel);
//		for(ArApIntegrationData d:svc.updateInfo(updateList)){
//			try{
//				generateFile(d,getFilePath(d),new FinIntegrationConst(),"InvoiceList","Invoice");
//				d.setPostFlag(PostFlagConst.File_Gen_Success);
//				d.setPostTime(new Date());
//			}catch (ParserConfigurationException|NoSuchMethodException
//					|SecurityException|IllegalAccessException
//					|IllegalArgumentException|InvocationTargetException
//					|TransformerException|NullPointerException pce) {
//				pce.printStackTrace();
//				d.setPostFlag(PostFlagConst.File_Gen_Failed);
//			} 
//			svc.save(d);
//		}
	}
	

	private String getFilePath(ArApIntegrationData data){
		return "d:/ARAP_Inoivce/"+data.getInvNo().replaceAll("/", "-")+".xml";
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
			System.out.println("------------------ Activit Timer Task Called ------------------------");
			int logId = finPostingLogSvc.createLog(FinPostingTypeConst.PayRec_Posting, startDate);
			process(startDate,endDate);
			finPostingLogSvc.updateEndTime(logId);
			System.out.println("------------------ Activit Timer Task Succeed ------------------------");
		}catch(Exception e){
			e.printStackTrace();
			System.out.println("------------------ Activit Timer Task Failed ------------------------");
		}
		
	}
}
