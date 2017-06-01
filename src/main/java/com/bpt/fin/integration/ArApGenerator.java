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
public class ArApGenerator {
//	private DatetimeFormatter 
	public void generateArAp(){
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
			documentType.setValue();
			invoiceListElement.setAttributeNode(docType);

			
			
		}catch (ParserConfigurationException pce) {
			pce.printStackTrace();
//		} catch (TransformerException tfe) {
//			tfe.printStackTrace();
		}
	}

}
