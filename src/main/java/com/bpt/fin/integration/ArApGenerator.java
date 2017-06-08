package com.bpt.fin.integration;

import java.text.SimpleDateFormat;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.constant.FinIntegrationConst;
import java.lang.reflect.*;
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
			
			Attr documentType = doc.createAttribute(FinIntegrationConst.docType);
			documentType.setValue(data.getDocType());
			invoiceElement.setAttributeNode(documentType);

			String methodname = "";
			Method getMethod =  data.getClass().getMethod(methodname);
			
			getMethod.invoke(data);
			
			
			
			
			
			
			
			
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
		}
	}

}
