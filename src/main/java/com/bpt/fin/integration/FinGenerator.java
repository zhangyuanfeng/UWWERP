package com.bpt.fin.integration;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.activiti.engine.delegate.JavaDelegate;
import org.w3c.dom.CDATASection;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.bpt.entity.PayRecPostingEntry;
import com.constant.FinIntegrationPayRecConst;

public interface FinGenerator extends JavaDelegate {
	
	//base element is mapped with each data entry
	
	public default void generateFile(String filePath, Object constClass,String fileElementName,String baseElementName, Object ... datas)throws ParserConfigurationException,
																	NoSuchMethodException,
																	SecurityException,
																	IllegalAccessException,
																	IllegalArgumentException,
																	InvocationTargetException,
																	TransformerException,
																	NullPointerException{
		boolean isGenPayRec = false;
		if(constClass.getClass().getName().equals(FinIntegrationPayRecConst.class.getName())){
			isGenPayRec = true;
		}
		
		SimpleDateFormat sdf = new SimpleDateFormat("YYYY-MM-DD");
		DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
		
		Document doc = docBuilder.newDocument();
		
		Element parent = doc.createElement(fileElementName);
		doc.appendChild(parent);
		
		for(Object data:datas){
		
			Element baseElement = doc.createElement(baseElementName);
			
			Field[] fields = constClass.getClass().getDeclaredFields();
			for(Field field:fields){
				String fieldName = field.getName();
				// get+First capitalised letter + field
				String methodname = "get"+fieldName.substring(0,1).toUpperCase()+fieldName.substring(1);
				Method getMethod =  data.getClass().getMethod(methodname);
				Object valObj = getMethod.invoke(data);
				
				String attrName = (String)field.get(constClass);
				Element element = doc.createElement(attrName);
	
				if(valObj == null){
					
				}else if(valObj instanceof String && !methodname.equals("getExInvAmt")){
					element.appendChild(doc.createCDATASection(valObj.toString()));
				}else{
					element.appendChild(doc.createTextNode(valObj.toString()));
				}
				baseElement.appendChild(element);
			}
			parent.appendChild(baseElement);
			
			
			// for pay rec , generate a duplicate record, without oppsite account field, but replace account value with oppsiteaccount
			if(isGenPayRec){
				Element baseElement2 = (Element) baseElement.cloneNode(true);
				Element el = ((Element)baseElement2.getElementsByTagName("Account").item(0));
				CDATASection oldNode = (CDATASection)el.getFirstChild();
				oldNode.setNodeValue(((PayRecPostingEntry)data).getOppositeAccount());
//				oldNode.setNodeValue("![CDATA["+((PayRecPostingEntry)data).getOppositeAccount()+"]]");
				
				parent.appendChild(baseElement2);
			}
			
			
		}
		
		TransformerFactory transformerFactory = TransformerFactory.newInstance();
		Transformer transformer = transformerFactory.newTransformer();
		DOMSource source = new DOMSource(doc);
		
		File f = new File(filePath);
		File dir = new File(f.getParent());
		if(!dir.exists()){
			dir.mkdirs();
		}
		
		StreamResult result = new StreamResult(f); 
		
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");
		transformer.transform(source, result);
		
	}
	
	
}
