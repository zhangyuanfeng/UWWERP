package com.bpt;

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
import com.bpt.fin.integration.PostFlagConst;
import com.bpt.service.InvPostingEntryService;
import com.constant.FinIntegrationConst;
@Configuration
public class ArApGenerator implements FinGenerator{// implements JavaDelegate {
	
	@Autowired
	private InvPostingEntryService svc;

	@Override
	public void process(){
		Date date = new Date(System.currentTimeMillis());
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.MONTH, Calendar.MAY);
		cal.set(Calendar.DAY_OF_MONTH, 31);
		Date endDate = cal.getTime();
//		cal.roll(Calendar.MONTH,-1);
		
		Date startDate = cal.getTime();
		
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
		
		//retry failed
		List<ArApIntegrationData>failedList = svc.findByPostFlag(PostFlagConst.File_Gen_Failed);
		for(ArApIntegrationData d: failedList){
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
		
		//update error and retry
		List<ArApIntegrationData> updateList = svc.findByPostFlag(PostFlagConst.Missing_Doc_Type_Def,PostFlagConst.Missing_Inv_Type_Def,PostFlagConst.Missing_Resource_Ref,PostFlagConst.Missing_Vessel);
		for(ArApIntegrationData d:svc.updateInfo(updateList)){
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
	
////	private DatetimeFormatter 
//	public void generateArAp(ArApIntegrationData data) throws ParserConfigurationException,
//																NoSuchMethodException,
//																SecurityException,
//																IllegalAccessException,
//																IllegalArgumentException,
//																InvocationTargetException,
//																TransformerException,
//																NullPointerException{
//		
//		SimpleDateFormat sdf = new SimpleDateFormat("YYYY-MM-DD");
//		DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
//		DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
//		
//		Document doc = docBuilder.newDocument();
//		Element invoiceListElement = doc.createElement("InvoiceList");
//		doc.appendChild(invoiceListElement);
//		
//		Element invoiceElement = doc.createElement("Invoice");
//		invoiceListElement.appendChild(invoiceElement);
//
//		Field[] fields = FinIntegrationConst.class.getDeclaredFields();
//		for(Field field:fields){
//			String fieldName = field.getName();
//			// get+First capitalised letter + field
//			String methodname = "get"+fieldName.substring(0,1).toUpperCase()+fieldName.substring(1);
//			Method getMethod =  data.getClass().getMethod(methodname);
//			Object valObj = getMethod.invoke(data);
//			
//			String attrName = (String)field.get(new FinIntegrationConst());
//			Element element = doc.createElement(attrName);
//
//			if(valObj == null){
//				
//			}else if(valObj instanceof String){
//				element.appendChild(doc.createCDATASection(valObj.toString()));
//			}else{
//				element.appendChild(doc.createTextNode(valObj.toString()));
//			}
//			invoiceElement.appendChild(element);
//		}
//		
//		TransformerFactory transformerFactory = TransformerFactory.newInstance();
//		Transformer transformer = transformerFactory.newTransformer();
//		DOMSource source = new DOMSource(doc);
//		StreamResult result = new StreamResult(new File("d:/ARAP_Inoivce/"+data.getInvNo().replaceAll("/", "-")+".xml"));
//
//		transformer.transform(source, result);			
////		data.setPostFlag(PostFlagConst.File_Gen_Success);
//	}

//	@Override
//	public void execute(DelegateExecution execution) throws Exception {
//		try{
//			System.out.println("------------------ Activit Timer Task Called ------------------------");
//			process();
//		}catch(Exception e){
//			e.printStackTrace();
//			System.out.println("------------------ Activit Timer Task Failed ------------------------");
//		}
//	}

	private String getFilePath(ArApIntegrationData data){
		return "d:/ARAP_Inoivce/"+data.getInvNo().replaceAll("/", "-")+".xml";
	}
	
	public void execute(DelegateExecution execution) throws Exception {
		try{
			System.out.println("------------------ Activit Timer Task Called ------------------------");
			process();
		}catch(Exception e){
			e.printStackTrace();
			System.out.println("------------------ Activit Timer Task Failed ------------------------");
		}
	}
}
