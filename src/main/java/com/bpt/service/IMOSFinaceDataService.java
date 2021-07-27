package com.bpt.service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.IMOSFinaceData;
import com.bpt.entity.InvPostingEntry;

@Service
public class IMOSFinaceDataService {

	public void exportIMOSData(Date startDate, Date endDate) {
		
		Date da = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String subDateFolder = sdf.format(startDate);
		
		SimpleDateFormat sdfMSDate = new SimpleDateFormat("mm/dd/yyyy");
//		String startDateString = sdfMSDate.format(startDate);
//		String endDateString = sdfMSDate.format(endDate);
		
		String startDateString = "07/01/2021";
		String endDateString = "07/31/2021";
		
        String connectionUrl =
                "jdbc:sqlserver://172.16.128.25:1433;database=PSUPROD;";
        
        String queryAPSql = "SELECT cabv.full_name,cabv.address1,cabv.address2,cabv.address3,cabv.country,invoice.vtype,convert(varchar, invoice.vDate, 103) vDate,invoice.amount,invoice.curr,invoice.xcRate,invoice.status,invoice.trans_no,invoice.credit_acct,invoice.entry_date,bill.companyCode,bill.blank0,frtinv.refName " + 
        		"  FROM dbo.invoice " + 
        		"  left join bill on invoice.trans_no = bill.inv_trans " + 
        		"  left join dbo.cabv on cabv.company_no = invoice.vendor_no " + 
        		"  left join dbo.frtinv on frtinv.transNo = bill.transNo " + 
        		"  WHERE invoice.entry_date >= '"+startDateString+"' AND invoice.entry_date < '"+endDateString+"' AND invoice.status in ('1','0') AND invoice.vtype = 1;";
        
        String queryARSql = "SELECT cabv.full_name,cabv.address1,cabv.address2,cabv.address3,cabv.country,invoice.vtype,convert(varchar, invoice.vDate, 103) vDate,invoice.amount,invoice.curr,invoice.xcRate,invoice.status,invoice.trans_no,invoice.credit_acct,invoice.entry_date,bill.companyCode,bill.blank0,frtinv.refName " + 
        		"  FROM dbo.invoice " + 
        		"  left join bill on invoice.trans_no = bill.inv_trans " + 
        		"  left join dbo.cabv on cabv.company_no = invoice.vendor_no " + 
        		"  left join dbo.frtinv on frtinv.transNo = bill.transNo " + 
        		"  WHERE invoice.entry_date >= '"+startDateString+"' AND invoice.entry_date < '"+endDateString+"' AND invoice.status in ('1','0') AND invoice.vtype = 2;";

        ResultSet resultSet = null;

        List<IMOSFinaceData> imosARDataList = new Vector();
        
        List<IMOSFinaceData> imosAPDataList = new Vector();
        
        try (
        
        	Connection connection = DriverManager.getConnection(connectionUrl,"imos","imos3k");
            PreparedStatement prepsInsertProduct = connection.prepareStatement(queryAPSql, Statement.RETURN_GENERATED_KEYS);) {

            prepsInsertProduct.execute();
            // Retrieve the generated key from the insert.
            resultSet = prepsInsertProduct.getResultSet();
            
            // Print the ID of the inserted row.
            while (resultSet.next()) {
            	IMOSFinaceData data = new IMOSFinaceData();
            	data.setCoName(resultSet.getString("full_name"));
            	data.setAddrLine1(resultSet.getString("address1"));
            	data.setAddrLine2(resultSet.getString("address2"));
            	data.setAddrLine3(resultSet.getString("address3"));
            	data.setAmout(resultSet.getBigDecimal("amount"));
            	data.setBlank0(resultSet.getString("blank0"));
            	data.setCompanyCode(resultSet.getString("companyCode"));
            	data.setCountry(resultSet.getString("country"));
            	data.setCurrCode(resultSet.getString("curr"));
            	data.setReference(resultSet.getString("refName"));
            	data.setvDate(resultSet.getString("vDate"));
            	data.setvType(resultSet.getInt("vType"));
            	data.setxRate(resultSet.getBigDecimal("xcRate"));
            	data.setAccount(resultSet.getString("credit_acct"));
            	imosAPDataList.add(data);
            }
  
        }
        // Handle any errors that may have occurred.
        catch (Exception e) {
            e.printStackTrace();
        }
        
        try (
                
            	Connection connection = DriverManager.getConnection(connectionUrl,"imos","imos3k");
                PreparedStatement prepsInsertProduct = connection.prepareStatement(queryARSql, Statement.RETURN_GENERATED_KEYS);) {

                prepsInsertProduct.execute();
                // Retrieve the generated key from the insert.
                resultSet = prepsInsertProduct.getResultSet();
                
                // Print the ID of the inserted row.
                while (resultSet.next()) {
                	IMOSFinaceData data = new IMOSFinaceData();
                	data.setCoName(resultSet.getString("full_name"));
                	data.setAddrLine1(resultSet.getString("address1"));
                	data.setAddrLine2(resultSet.getString("address2"));
                	data.setAddrLine3(resultSet.getString("address3"));
                	data.setAmout(resultSet.getBigDecimal("amount"));
                	data.setBlank0(resultSet.getString("blank0"));
                	data.setCompanyCode(resultSet.getString("companyCode"));
                	data.setCountry(resultSet.getString("country"));
                	data.setCurrCode(resultSet.getString("curr"));
                	data.setReference(resultSet.getString("refName"));
                	data.setvDate(resultSet.getString("vDate"));
                	data.setvType(resultSet.getInt("vType"));
                	data.setxRate(resultSet.getBigDecimal("xcRate"));
                	data.setAccount(resultSet.getString("credit_acct"));
                	imosARDataList.add(data);
                }
            }
            // Handle any errors that may have occurred.
            catch (Exception e) {
                e.printStackTrace();
            }
        
        System.out.println("DataLines:"+imosAPDataList.size());
        
    	List<String> APCompCodeList = new Vector();
    	
    	for(IMOSFinaceData apdata:imosAPDataList) {
    		if(!APCompCodeList.contains(apdata.getCompanyCode())) {
    			APCompCodeList.add(apdata.getCompanyCode());
    		}
    	}
    	
    	 System.out.println("APCompCodeList:"+APCompCodeList.size());
    	
    	for(String apcompCode:APCompCodeList) {
    		List<IMOSFinaceData> apFileDates = new Vector();
        	for(IMOSFinaceData apdata:imosAPDataList) {
        		if(apdata.getCompanyCode().equalsIgnoreCase(apcompCode)) {
        			apFileDates.add(apdata);
        		}
        	}
        	
        	System.out.println("apFileDates:"+apFileDates.size());
        	
        	genernateAPInoivceFile(subDateFolder,apcompCode,apFileDates);
        	
        	genernatePayFile(subDateFolder,apcompCode,apFileDates);
    	}
    	
    	List<String> ARCompCodeList = new Vector();
    	
    	for(IMOSFinaceData ardata:imosARDataList) {
    		if(!ARCompCodeList.contains(ardata.getCompanyCode())) {
    			ARCompCodeList.add(ardata.getCompanyCode());
    		}
    	}
    	
    	
    	for(String arcompCode:ARCompCodeList) {
    		List<IMOSFinaceData> arFileDates = new Vector();
        	for(IMOSFinaceData ardata:imosARDataList) {
        		if(ardata.getCompanyCode().equalsIgnoreCase(arcompCode)) {
        			arFileDates.add(ardata);
        		}
        	}
        	
        	System.out.println("apFileDates:"+arFileDates.size());
        	
        	genernateARInoivceFile(subDateFolder,arcompCode,arFileDates);
        	
        	genernateReciveFile(subDateFolder,arcompCode,arFileDates);
    	}
	}
	
	private void genernateAPInoivceFile(String subDateFolder,String apcompCode,List<IMOSFinaceData> apFileDates) {
		String filePath = "c:/IMOS_MYOB_DATA/"+subDateFolder+"/"+apcompCode+"/APInvoice.txt";
		
        try{
        	
        	File file =new File(filePath);
        	
    		File dir = new File(file.getParent());
    		if(!dir.exists()){
    			dir.mkdirs();
    		}
    		
        	if(!file.exists()){
        	       file.createNewFile();
        	}
        	
        	PrintWriter writer = new PrintWriter(file);
        	
        		//header line
                writer.printf("Co Last Name\t");
                writer.printf("First Name\t");    
                writer.printf("Line 1\t"); 
                writer.printf("Line 2\t"); 
                writer.printf("Line 3\t"); 
                writer.printf("Line 4\t"); 
                writer.printf("Inclusive\t");
                writer.printf("Purchase\t");
                writer.printf("Date\t");
                writer.printf("Supplier Inovice\t");
                writer.printf("Ship Via\t");
                writer.printf("Delivery Status\t");
                writer.printf("Description\t");
                writer.printf("Account\t");
                writer.printf("Amount\t");
                writer.printf("Inc-Tax Amount\t");
                writer.printf("Job\t");
                writer.printf("Comment\t");
                writer.printf("Journal Memo\t");
                writer.printf("Shipping Date\t");
                writer.printf("Tax Code\t");
                writer.printf("Non-GST Amount\t");
                writer.printf("GST Amount\t");
                writer.printf("Import Duty Amount\t");
                writer.printf("Freight Amount\t");
                writer.printf("Inc-Tax Freight Amount\t");
                writer.printf("Freight Tax Code\t");
                writer.printf("Freight Non-GST Amount\t");
                writer.printf("Freight GST Amount\t");
                writer.printf("Freight Import Duty Amount\t");
                writer.printf("Purchase Status\t");
                writer.printf("Currency Code\t");
                writer.printf("Exchange Rate\t");
                writer.println();
                
                //Data
                for(IMOSFinaceData apData:apFileDates) {
                	 writer.printf(apData.getCoName()+"\t"+"\t");
                	 writer.printf(apData.getAddrLine1()+"\t");
                	 writer.printf(apData.getAddrLine2()+"\t");
                	 writer.printf(apData.getAddrLine3()+"\t"+"\t"+"\t");
                	 if(apData.getReference()!=null) {
                		 writer.printf(apData.getReference()+"\t");
                	 }else if(apData.getBlank0()!=null){
                		 writer.printf(apData.getBlank0()+"\t");
                	 }else {
                		 writer.printf("NULL"+"\t");
                	 }
                	 writer.printf(apData.getvDate()+"\t"+"\t"+"\t"+"\t"+"\t");

                	 writer.printf(apData.getAccount()+"\t");
                	 writer.printf(apData.getAmout()+"\t");
                	 writer.printf(apData.getAmout()+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t");
                	 writer.printf(apData.getCurrCode()+"\t");
                	 writer.printf(apData.getxRate()+"\t");
                	 writer.println();
                }
                
                writer.flush(); // 把缓存区内容压入文件
                writer.close(); // 最后记得关闭文件
    			
            }catch(IOException e){ System.out.println(e); }
	}
	
	private void genernateARInoivceFile(String subDateFolder,String apcompCode,List<IMOSFinaceData> apFileDates) {
		String filePath = "c:/IMOS_MYOB_DATA/"+subDateFolder+"/"+apcompCode+"/APInvoice.txt";
		
        try{
        	
        	File file =new File(filePath);
        	
    		File dir = new File(file.getParent());
    		if(!dir.exists()){
    			dir.mkdirs();
    		}
    		
        	if(!file.exists()){
        	       file.createNewFile();
        	}
        	
        	PrintWriter writer = new PrintWriter(file);
        	
        		//header line
                writer.printf("Co Last Name\t");
                writer.printf("First Name\t");    
                writer.printf("Line 1\t"); 
                writer.printf("Line 2\t"); 
                writer.printf("Line 3\t"); 
                writer.printf("Line 4\t"); 
                writer.printf("Destination Country\t"); 
                writer.printf("Permit\t");
                writer.printf("Inclusive\t");
                writer.printf("Invoice\t");
                writer.printf("Date\t");
                writer.printf("Customer PO\t");
                writer.printf("Ship Via\t");
                writer.printf("Delivery Status\t");
                writer.printf("Description\t");
                writer.printf("Account\t");
                writer.printf("Amount\t");
                writer.printf("Inc-Tax Amount\t");
                writer.printf("Job\t");
                writer.printf("Comment\t");
                writer.printf("Journal Memo\t");
                writer.printf("Salesperson Last Name\t");
                writer.printf("Salesperson First Name\t");
                writer.printf("Shipping Date\t");
                writer.printf("Referral Source\t");
                writer.printf("Tax Code\t");
                writer.printf("Non-GST Amount\t");
                writer.printf("GST Amount\t");
                writer.printf("Freight Amount\t");
                writer.printf("Inc-Tax Freight Amount\t");
                writer.printf("Freight Tax Code\t");
                writer.printf("Freight Non-GST Amount\t");
                writer.printf("Freight GST Amount\t");
                writer.printf("Sale Status\t");
                writer.printf("Currency Code\t");
                writer.printf("Exchange Rate\t");
                writer.println();
                
                //Data
                for(IMOSFinaceData apData:apFileDates) {
                	 writer.printf(apData.getCoName()+"\t"+"\t");
                	 writer.printf(apData.getAddrLine1()+"\t");
                	 writer.printf(apData.getAddrLine2()+"\t");
                	 writer.printf(apData.getAddrLine3()+"\t"+"\t");
                	 writer.printf(apData.getCountry()+"\t"+"\t"+"\t"+"\t");
                	 writer.printf(apData.getvDate()+"\t");
                	 if(apData.getReference()!=null) {
                		 writer.printf(apData.getReference()+"\t"+"\t"+"\t"+"\t");
                	 }else if(apData.getBlank0()!=null){
                		 writer.printf(apData.getBlank0()+"\t"+"\t"+"\t"+"\t");
                	 }else {
                		 writer.printf("NULL"+"\t"+"\t"+"\t"+"\t");
                	 }
                	 writer.printf(apData.getAccount()+"\t");
                	 writer.printf(apData.getAmout()+"\t");
                	 writer.printf(apData.getAmout()+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t");
                	 writer.printf(apData.getCurrCode()+"\t");
                	 writer.printf(apData.getxRate()+"\t");
                	 writer.println();
                }
                
                writer.flush(); // 把缓存区内容压入文件
                writer.close(); // 最后记得关闭文件
    			
            }catch(IOException e){ System.out.println(e); }
	}
	
	private void genernatePayFile(String subDateFolder,String apcompCode,List<IMOSFinaceData> apFileDates) {
		String filePath = "c:/IMOS_MYOB_DATA/"+subDateFolder+"/"+apcompCode+"/Payment.txt";
		
        try{
        	
        	File file =new File(filePath);
        	
    		File dir = new File(file.getParent());
    		if(!dir.exists()){
    			dir.mkdirs();
    		}
    		
        	if(!file.exists()){
        	       file.createNewFile();
        	}
        	
        	PrintWriter writer = new PrintWriter(file);
        	
        		//header line
                writer.printf("Co Last Name\t");
                writer.printf("First Name\t");    
                writer.printf("Line 1\t"); 
                writer.printf("Line 2\t"); 
                writer.printf("Line 3\t"); 
                writer.printf("Line 4\t"); 
                writer.printf("Payment Account\t");
                writer.printf("Cheque Number\t");
                writer.printf("Payment Date\t");
                writer.printf("Purchase\t");
                writer.printf("Supplier\t");
                writer.printf("Bill Date\t");
                writer.printf("Amount\t");
                writer.printf("memo\t");
                writer.printf("already printed\t");
                writer.printf("Currency Code\t");
                writer.printf("Exchange Rate\t");
                writer.println();
                
                //Data
                for(IMOSFinaceData apData:apFileDates) {
                	 writer.printf(apData.getCoName()+"\t"+"\t");
                	 writer.printf(apData.getAddrLine1()+"\t");
                	 writer.printf(apData.getAddrLine2()+"\t");
                	 writer.printf(apData.getAddrLine3()+"\t"+"\t");
                	 writer.printf(apData.getAccount()+"\t"+"\t");
                	 writer.printf(apData.getvDate()+"\t");
                	 if(apData.getReference()!=null) {
                		 writer.printf(apData.getReference()+"\t"+"\t"+"\t");
                	 }else if(apData.getBlank0()!=null){
                		 writer.printf(apData.getBlank0()+"\t"+"\t"+"\t");
                	 }else {
                		 writer.printf("NULL"+"\t"+"\t"+"\t");
                	 }

                	 writer.printf(apData.getAmout()+"\t"+"\t"+"\t");
                	 writer.printf(apData.getCurrCode()+"\t");
                	 writer.printf(apData.getxRate()+"\t");
                	 writer.println();
                }
                
                writer.flush(); // 把缓存区内容压入文件
                writer.close(); // 最后记得关闭文件
    			
            }catch(IOException e){ System.out.println(e); }
	}
	
	private void genernateReciveFile(String subDateFolder,String apcompCode,List<IMOSFinaceData> apFileDates) {
		String filePath = "c:/IMOS_MYOB_DATA/"+subDateFolder+"/"+apcompCode+"/Recive.txt";
		
        try{
        	
        	File file =new File(filePath);
        	
    		File dir = new File(file.getParent());
    		if(!dir.exists()){
    			dir.mkdirs();
    		}
    		
        	if(!file.exists()){
        	       file.createNewFile();
        	}
        	
        	PrintWriter writer = new PrintWriter(file);
        	
        		//header line
                writer.printf("Co Last Name\t");
                writer.printf("First Name\t");
                writer.printf("Deposit Account\t");
                writer.printf("ID\t");
                writer.printf("Receipt Date\t");
                writer.printf("Invoice\t");
                writer.printf("Customer PO\t");
                writer.printf("Invoice Date\t");
                writer.printf("Amount\t");
                writer.printf("memo\t");
                writer.printf("Currency Code\t");
                writer.printf("Exchange Rate\t");
                writer.println();
                
                //Data
                for(IMOSFinaceData apData:apFileDates) {
                	 writer.printf(apData.getCoName()+"\t"+"\t");
                	 writer.printf(apData.getAccount()+"\t"+"\t");
                	 writer.printf(apData.getvDate()+"\t"+"\t");
                	 if(apData.getReference()!=null) {
                		 writer.printf(apData.getReference()+"\t"+"\t");
                	 }else if(apData.getBlank0()!=null){
                		 writer.printf(apData.getBlank0()+"\t"+"\t");
                	 }else {
                		 writer.printf("NULL"+"\t"+"\t");
                	 }

                	 writer.printf(apData.getAmout()+"\t"+"\t");
                	 writer.printf(apData.getCurrCode()+"\t");
                	 writer.printf(apData.getxRate()+"\t");
                	 writer.println();
                }
                
                writer.flush(); // 把缓存区内容压入文件
                writer.close(); // 最后记得关闭文件
    			
            }catch(IOException e){ System.out.println(e); }
	}
}
