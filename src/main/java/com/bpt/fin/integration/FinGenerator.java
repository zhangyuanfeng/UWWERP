package com.bpt.fin.integration;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;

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
import org.w3c.dom.Text;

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
		
		DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
		
		Document doc = docBuilder.newDocument();
		
		Element parent = doc.createElement(fileElementName);
		doc.appendChild(parent);
		Element baseElement2 = null;
		Element baseElement3 = null;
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
			
			if(isGenPayRec){
				PayRecPostingEntry d = (PayRecPostingEntry)data;
				
				if(!d.getCcy().equalsIgnoreCase("USD")) {
	
					Element elOA = ((Element)baseElement.getElementsByTagName("OriginalAMT").item(0));
					Text oldOANode = (Text)elOA.getFirstChild();
					oldOANode.setNodeValue(d.getLocalAMT().toString());
					
					Element elCcy = ((Element)baseElement.getElementsByTagName("Currency").item(0));
					Text oldCcyNode = (Text)elCcy.getFirstChild();
					oldCcyNode.setNodeValue("USD");
					
					Element elxRate = ((Element)baseElement.getElementsByTagName("ExchangeRate").item(0));
					Text oldxRateNode = (Text)elxRate.getFirstChild();
					oldxRateNode.setNodeValue("1.0");
				}
			}
			
			parent.appendChild(baseElement);
			
			
			// for pay rec , generate a duplicate record, without oppsite account field, but replace account value with oppsiteaccount
			if(isGenPayRec){
				baseElement2 = (Element) baseElement.cloneNode(true);
				
				baseElement3 = (Element) baseElement.cloneNode(true);
			}
			
			
		}
		
		if(isGenPayRec){
			Object data = datas[0];
			
			Element el = ((Element)baseElement2.getElementsByTagName("Account").item(0));
			CDATASection oldNode = (CDATASection)el.getFirstChild();
			PayRecPostingEntry da = (PayRecPostingEntry)data;
			oldNode.setNodeValue(((PayRecPostingEntry)data).getOppositeAccount());
			
				BigDecimal totalOAmt = new BigDecimal("0");
				BigDecimal totalLAmt = new BigDecimal("0");
				for(int i = 0; i<datas.length;i++) {
					PayRecPostingEntry d = (PayRecPostingEntry)datas[i];
					
					BigDecimal oAmt = d.getOriginalAMT()== null?new BigDecimal("0"):d.getOriginalAMT();
					BigDecimal lAmt = d.getLocalAMT()== null?new BigDecimal("0"):d.getLocalAMT();
					if(d.getDc().equalsIgnoreCase("C")){
						//do nothing
					}else { // "D" sign oppostie
						oAmt = oAmt.multiply(new BigDecimal("-1"));
						lAmt = lAmt.multiply(new BigDecimal("-1"));
					}
					
					totalOAmt = totalOAmt.add(oAmt);					
					totalLAmt = totalLAmt.add(lAmt);
					
				}
				
				String oppositeDC = "";
				if(totalLAmt.compareTo(new BigDecimal("0"))<=0){
					oppositeDC = "C";
				}else {
					oppositeDC = "D";
				}
				Element elDC = ((Element)baseElement2.getElementsByTagName("DC").item(0));
				CDATASection oldDCNode = (CDATASection)elDC.getFirstChild();
				oldDCNode.setNodeValue(oppositeDC);	
				
			if(da.getTrAmount()!=null && da.getTtAmount()!=null && da.getTtAmount().compareTo(new BigDecimal(0))>0 && da.getTrAmount().compareTo(new BigDecimal(0))>0){
				Element elOA = ((Element)baseElement2.getElementsByTagName("OriginalAMT").item(0));
				Text oldOANode = (Text)elOA.getFirstChild();
				oldOANode.setNodeValue(da.getTrAmount().toString());
				
				Element elLA = ((Element)baseElement2.getElementsByTagName("LocalAMT").item(0));
				Text oldLANode = (Text)elLA.getFirstChild();
				oldLANode.setNodeValue(da.getTrAmount().toString());
				
				Element elCcy = ((Element)baseElement2.getElementsByTagName("Currency").item(0));
				Text oldCcyNode = (Text)elCcy.getFirstChild();
				oldCcyNode.setNodeValue(da.getCcy());
				
				Element elxRate = ((Element)baseElement2.getElementsByTagName("ExchangeRate").item(0));
				Text oldxRateNode = (Text)elxRate.getFirstChild();
				oldxRateNode.setNodeValue(da.getXRate().toString());
				
				Element elAc = ((Element)baseElement2.getElementsByTagName("Account").item(0));
				Text oldAcNode = (Text)elAc.getFirstChild();
				oldAcNode.setNodeValue(da.getAccount());
				
				Element eldesc = ((Element)baseElement2.getElementsByTagName("Description").item(0));
				Text oldDesc = (Text)eldesc.getFirstChild();
				
				String desc = oldDesc.getNodeValue();
				if(desc.indexOf(":")>0) {
					desc = desc.substring(0,desc.indexOf(":")+1);
					desc = desc + "TR";
				}
				oldDesc.setNodeValue(desc);
				
				parent.appendChild(baseElement2);
				
				Element elDC2 = ((Element)baseElement3.getElementsByTagName("DC").item(0));
				CDATASection oldDCNode2 = (CDATASection)elDC2.getFirstChild();
				oldDCNode2.setNodeValue(oppositeDC);
				
				Element elOA2 = ((Element)baseElement3.getElementsByTagName("OriginalAMT").item(0));
				Text oldOANode2 = (Text)elOA2.getFirstChild();
				oldOANode2.setNodeValue(da.getTtAmount().toString());
				
				Element elLA2 = ((Element)baseElement3.getElementsByTagName("LocalAMT").item(0));
				Text oldLANode2 = (Text)elLA2.getFirstChild();
				oldLANode2.setNodeValue(da.getTtAmount().toString());
				
				Element elAc2 = ((Element)baseElement3.getElementsByTagName("Account").item(0));
				Text oldAcNode2 = (Text)elAc2.getFirstChild();
				oldAcNode2.setNodeValue(da.getTtAccount());
				
				Element elCcy2 = ((Element)baseElement3.getElementsByTagName("Currency").item(0));
				Text oldCcyNode2 = (Text)elCcy2.getFirstChild();
				oldCcyNode2.setNodeValue(da.getCcy());
				
				Element elxRate2 = ((Element)baseElement2.getElementsByTagName("ExchangeRate").item(0));
				Text oldxRateNode2 = (Text)elxRate2.getFirstChild();
				oldxRateNode2.setNodeValue(da.getXRate().toString());
				
				Element eldesc2 = ((Element)baseElement3.getElementsByTagName("Description").item(0));
				Text oldDesc2 = (Text)eldesc2.getFirstChild();
				
				String desc2 = oldDesc2.getNodeValue();
				if(desc2.indexOf(":")>0) {
					desc2 = desc2.substring(0,desc2.indexOf(":")+1);
					desc2 = desc2 + "TT Pymt";
					oldDesc.setNodeValue(desc2);
				}
				parent.appendChild(baseElement3);
				
				
			} else if(da.getTrAmount() ==null || da.getTrAmount().compareTo(new BigDecimal(0))>0){		
			
				Element elOA = ((Element)baseElement2.getElementsByTagName("OriginalAMT").item(0));
				Text oldOANode = (Text)elOA.getFirstChild();
				if(oldOANode!=null)
					oldOANode.setNodeValue(totalOAmt==null||totalOAmt.abs()==null?"":totalOAmt.abs().toString());
				
				Element elLA = ((Element)baseElement2.getElementsByTagName("LocalAMT").item(0));
				Text oldLANode = (Text)elLA.getFirstChild();
				if(oldLANode!=null)
					oldLANode.setNodeValue(totalLAmt==null||totalLAmt.abs()==null?"":totalLAmt.abs().toString());
				
				Element elCcy = ((Element)baseElement2.getElementsByTagName("Currency").item(0));
				Text oldCcyNode = (Text)elCcy.getFirstChild();
				oldCcyNode.setNodeValue(da.getCcy());
				
				Element elxRate = ((Element)baseElement2.getElementsByTagName("ExchangeRate").item(0));
				Text oldxRateNode = (Text)elxRate.getFirstChild();
				oldxRateNode.setNodeValue(da.getXRate().toString());
				
				parent.appendChild(baseElement2);
			}else {
					
				Element elOA = ((Element)baseElement2.getElementsByTagName("OriginalAMT").item(0));
				Text oldOANode = (Text)elOA.getFirstChild();
				oldOANode.setNodeValue(da.getTrAmount().toString());
				
				Element elLA = ((Element)baseElement2.getElementsByTagName("LocalAMT").item(0));
				Text oldLANode = (Text)elLA.getFirstChild();
				oldLANode.setNodeValue(da.getTrAmount().toString());
				
				Element elCcy = ((Element)baseElement2.getElementsByTagName("Currency").item(0));
				Text oldCcyNode = (Text)elCcy.getFirstChild();
				oldCcyNode.setNodeValue(da.getCcy());
				
				Element elxRate = ((Element)baseElement2.getElementsByTagName("ExchangeRate").item(0));
				Text oldxRateNode = (Text)elxRate.getFirstChild();
				oldxRateNode.setNodeValue(da.getXRate().toString());
				
				parent.appendChild(baseElement2);
				
				Element elDC2 = ((Element)baseElement3.getElementsByTagName("DC").item(0));
				CDATASection oldDCNode2 = (CDATASection)elDC2.getFirstChild();
				oldDCNode2.setNodeValue(oppositeDC);
				
				Element elOA2 = ((Element)baseElement3.getElementsByTagName("OriginalAMT").item(0));
				Text oldOANode2 = (Text)elOA2.getFirstChild();
				oldOANode2.setNodeValue(da.getTtAmount().toString());
				
				Element elLA2 = ((Element)baseElement3.getElementsByTagName("LocalAMT").item(0));
				Text oldLANode2 = (Text)elLA2.getFirstChild();
				oldLANode2.setNodeValue(da.getTtAmount().toString());
				
				Element elAc2 = ((Element)baseElement3.getElementsByTagName("Account").item(0));
				Text oldAcNode2 = (Text)elAc2.getFirstChild();
				oldAcNode2.setNodeValue(da.getTtAccount());
				
				Element elCcy2 = ((Element)baseElement3.getElementsByTagName("Currency").item(0));
				Text oldCcyNode2 = (Text)elCcy2.getFirstChild();
				oldCcyNode2.setNodeValue(da.getCcy());
				
				Element elxRate2 = ((Element)baseElement2.getElementsByTagName("ExchangeRate").item(0));
				Text oldxRateNode2 = (Text)elxRate2.getFirstChild();
				oldxRateNode2.setNodeValue(da.getXRate().toString());
				
				parent.appendChild(baseElement3);
				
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
