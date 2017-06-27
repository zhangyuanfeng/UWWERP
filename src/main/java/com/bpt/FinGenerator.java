package com.bpt;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.bpt.entity.FinIntegrationBase;

public interface FinGenerator extends JavaDelegate {
	public default void generateFile(Object data, String filePath, Object constClass, String ... baseElementNames)throws ParserConfigurationException,
																	NoSuchMethodException,
																	SecurityException,
																	IllegalAccessException,
																	IllegalArgumentException,
																	InvocationTargetException,
																	TransformerException,
																	NullPointerException{
		SimpleDateFormat sdf = new SimpleDateFormat("YYYY-MM-DD");
		DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
		
		Document doc = docBuilder.newDocument();
		Element parent = null;
		for(String baseElementName : baseElementNames){
			Element element = doc.createElement(baseElementName);
			if(parent!=null){
				parent.appendChild(element);
			}else{
				doc.appendChild(element);
			}
			//assigning parent element to the current. Next loop would be parents.
			//if last, parent element will becoming the element for attributes loop
			parent = element;
		}
	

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
				
			}else if(valObj instanceof String){
				element.appendChild(doc.createCDATASection(valObj.toString()));
			}else{
				element.appendChild(doc.createTextNode(valObj.toString()));
			}
			parent.appendChild(element);
		}
		
		TransformerFactory transformerFactory = TransformerFactory.newInstance();
		Transformer transformer = transformerFactory.newTransformer();
		DOMSource source = new DOMSource(doc);
		StreamResult result = new StreamResult(new File(filePath));

		transformer.transform(source, result);			
		
	}
	
	public void process();
	
}
