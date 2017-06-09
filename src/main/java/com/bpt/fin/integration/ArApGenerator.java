package com.bpt.fin.integration;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.constant.FinIntegrationConst;
public class ArApGenerator {
//	private DatetimeFormatter 
	public void generateArAp(ArApIntegrationData data){
		try{
			SimpleDateFormat sdf = new SimpleDateFormat("YYYY-MM-DD");
			DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
			
			Document doc = docBuilder.newDocument();
			Element invoiceListElement = doc.createElement("InvoiceList");
			doc.appendChild(invoiceListElement);
			
			Element invoiceElement = doc.createElement("Invoice");
			invoiceListElement.appendChild(invoiceElement);
			
			

			Field[] fields = FinIntegrationConst.class.getDeclaredFields();
			for(Field field:fields){
				String fieldName = field.getName();
				// get+First capitalised letter + field
				String methodname = "get"+fieldName.substring(0,1).toUpperCase()+fieldName.substring(1);
				Method getMethod =  data.getClass().getMethod(methodname);
				Object valObj = getMethod.invoke(data);
				
				String attrName = (String)field.get(new FinIntegrationConst());
				Element element = doc.createElement(attrName);
//				Attr attr = doc.createAttribute(attrName);
//				System.out.println(attrName);
//				System.out.println(valObj);
//				attr.setValue(valObj.toString()); 
				if(valObj == null){
					
				}else if(valObj instanceof String){
					element.appendChild(doc.createCDATASection(valObj.toString()));
				}else{
					element.appendChild(doc.createTextNode(valObj.toString()));
				}
				invoiceElement.appendChild(element);
			}
			
			
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			DOMSource source = new DOMSource(doc);
			StreamResult result = new StreamResult(new File("d:\\file.xml"));

			// Output to console for testing
			// StreamResult result = new StreamResult(System.out);

			transformer.transform(source, result);

			
			
			
			
		}catch (ParserConfigurationException pce) {
			pce.printStackTrace();
//		} catch (TransformerException tfe) {
//			tfe.printStackTrace();
		} catch (NoSuchMethodException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SecurityException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InvocationTargetException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (TransformerConfigurationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (TransformerException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
