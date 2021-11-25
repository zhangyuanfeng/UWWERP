package com.bpt.service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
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

import org.jfree.util.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.IMOSAccCodeMap;
import com.bpt.entity.IMOSDataLog;
import com.bpt.entity.IMOSFinaceData;
import com.bpt.entity.InvPostingEntry;
import com.bpt.repository.IMOSAccCodeMapRepository;
import com.bpt.repository.IMOSDataLogRepository;

@Service
public class IMOSFinaceDataService {
	
	@Autowired
	private IMOSAccCodeMapRepository iMOSAccCodeMapRepository;
	
	@Autowired
	private IMOSDataLogRepository iMOSDataLogRepository;
	
	private static final Logger logger = LoggerFactory.getLogger(IMOSFinaceDataService.class);
	
	private String connectionUrl =
            "jdbc:sqlserver://172.16.128.25:1433;database=PSUPROD;";
			
	private String queryInoviceSql = "SELECT cabv.full_name,cabv.address1,cabv.address2,cabv.address3,cabv.country,invoice.vtype,convert(varchar, invoice.vDate, 103) vDate,invdet.dol_equ,invoice.curr,invoice.xcRate,invoice.status,invoice.trans_no,"
	        		+ "invdet.ledger,invoice.entry_date,invdet.comp,invoice.externalRef,"
	        		+ "invoice.no, invdet.vdesc,invdet.vessel,invdet.voyNo,billdet.rate, billdet.billcode "
	        		+ "FROM dbo.invoice "
	        		+ "left join invdet on invdet.trans_no = invoice.trans_no "
	        		+ "left join dbo.cabv on cabv.company_no = invoice.vendor_no  "
	        		+ "left join dbo.billdet on billdet.transNo = invoice.bill_trans and billdet.seq = invdet.billSeqNo "
	        		+ "where invoice.trans_no = '";

	public void exportIMOSData(Date startDate, Date endDate) {
		
		Date da = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String subDateFolder = sdf.format(da);
		
		SimpleDateFormat sdfMSDate = new SimpleDateFormat("MM/dd/yyyy");
		String startDateString = sdfMSDate.format(startDate);
		String endDateString = sdfMSDate.format(endDate);
		  
        String queryAPSql = "SELECT invoice.no,cabv.full_name,cabv.address1,cabv.address2,cabv.address3,cabv.country,invoice.vtype,convert(varchar, invoice.vDate, 103) vDate,invoice.dol_equ,invoice.curr,invoice.xcRate,invoice.status,invoice.trans_no,invdet.ledger as credit_acct,invoice.entry_date,bill.companyCode,bill.blank0,invdet.vessel,invdet.voyNo,invoice.externalRef " + 
        		"  FROM dbo.invoice " + 
        		"  left join (select trans_no,MIN(ledger) ledger,MIN(vessel) vessel,MIN(voyNo) voyNo from invdet group by trans_no ) invdet on invdet.trans_no = invoice.trans_no " +
        		"  left join bill on invoice.trans_no = bill.inv_trans " + 
        		"  left join dbo.cabv on cabv.company_no = invoice.vendor_no " + 
        		"  WHERE invoice.entry_date >= '"+startDateString+"' AND invoice.entry_date < '"+endDateString+"' AND invoice.status in ('1','0') AND invoice.vtype = 1;";
        
        String queryARSql = "SELECT invoice.no,cabv.full_name,cabv.address1,cabv.address2,cabv.address3,cabv.country,invoice.vtype,convert(varchar, invoice.vDate, 103) vDate,invoice.dol_equ,invoice.curr,invoice.xcRate,invoice.status,invoice.trans_no,invdet.ledger as credit_acct,invoice.entry_date,bill.companyCode,bill.blank0,invdet.vessel,invdet.voyNo,invoice.externalRef " + 
        		"  FROM dbo.invoice " + 
        		"  left join (select trans_no,MIN(ledger) ledger,MIN(vessel) vessel,MIN(voyNo) voyNo from invdet group by trans_no ) invdet on invdet.trans_no = invoice.trans_no " +
        		"  left join bill on invoice.trans_no = bill.inv_trans " + 
        		"  left join dbo.cabv on cabv.company_no = invoice.vendor_no " + 
        		"  WHERE invoice.entry_date >= '"+startDateString+"' AND invoice.entry_date < '"+endDateString+"' AND invoice.status in ('1','0') AND invoice.vtype = 2;";
        
        String queryPaymentSql = "SELECT paydet.bank_code payaccount,SUM(paydet.dol_equ) amount, paydet.trans_no ,invoice.no,cabv.full_name,cabv.address1,cabv.address2,cabv.address3,paydet.entry_date,invoice.curr,invoice.xcRate,bill.companyCode "
        		+ "  FROM paydet "
        		+ "  LEFT JOIN invoice ON invoice.trans_no = paydet.trans_no "
        		+ "  left join dbo.cabv on cabv.company_no = invoice.vendor_no "
        		+ "  left join bill on invoice.trans_no = bill.inv_trans " 
        		+ " WHERE paydet.entry_date  >= '"+startDateString+"' AND invoice.entry_date < '"+endDateString+"' AND paydet.vtype = 1"
        		+ " GROUP BY paydet.trans_no,paydet.bank_code,invoice.no,cabv.full_name,cabv.address1,cabv.address2,cabv.address3,paydet.entry_date,invoice.curr,invoice.xcRate,bill.companyCode";
        
        String queryReciveSql = "SELECT paydet.bank_code payaccount,SUM(paydet.dol_equ) amount, paydet.trans_no ,invoice.no,cabv.full_name,cabv.address1,cabv.address2,cabv.address3,paydet.entry_date,invoice.curr,invoice.xcRate,bill.companyCode "
        		+ "  FROM paydet "
        		+ "  LEFT JOIN invoice ON invoice.trans_no = paydet.trans_no "
        		+ "  left join dbo.cabv on cabv.company_no = invoice.vendor_no "
        		+ "  left join bill on invoice.trans_no = bill.inv_trans "  
        		+ " WHERE paydet.entry_date  >= '"+startDateString+"' AND invoice.entry_date < '"+endDateString+"' AND paydet.vtype = 2"
        		+ " GROUP BY paydet.trans_no,paydet.bank_code,invoice.no,cabv.full_name,cabv.address1,cabv.address2,cabv.address3,paydet.entry_date,invoice.curr,invoice.xcRate,bill.companyCode";
        
    	logger.info("queryAPSqlSQL:"+queryAPSql);
    	
        ResultSet resultSet = null;

        List<IMOSFinaceData> imosARDataList = new Vector();
        
        List<IMOSFinaceData> imosReciveDataList = new Vector();
        
        List<IMOSFinaceData> imosAPDataList = new Vector();
        
        List<IMOSFinaceData> imosPaymentDataList = new Vector();
        
        List<IMOSDataLog> logList = new Vector();
        
        try(Connection connection = DriverManager.getConnection(connectionUrl,"imos","imos3k");
            	
                PreparedStatement prepsInsertProduct = connection.prepareStatement(queryPaymentSql, Statement.RETURN_GENERATED_KEYS);){
            prepsInsertProduct.execute();
            // Retrieve the generated key from the insert.
            resultSet = prepsInsertProduct.getResultSet();
            while (resultSet.next()) {
            	IMOSFinaceData data = new IMOSFinaceData();
            	data.setCoName(resultSet.getString("full_name"));
            	data.setAddrLine1(resultSet.getString("address1"));
            	data.setAddrLine2(resultSet.getString("address2"));
            	data.setAddrLine3(resultSet.getString("address3"));
            	data.setAmout(resultSet.getBigDecimal("amount"));
            	data.setCompanyCode(resultSet.getString("companyCode"));
            	data.setCurrCode("USD");
            	data.setvDate(resultSet.getString("entry_date"));
            	data.setxRate(new BigDecimal(1));
            	data.setPayaccount(resultSet.getString("payaccount"));
            	data.setTranNo(resultSet.getString("trans_no"));
            	data.setInvNo(resultSet.getString("no"));
            	
            	IMOSDataLog log = new IMOSDataLog();
            	log.setAmount(data.getAmout().toString());
            	log.setCompanyCode(data.getCompanyCode());
            	log.setInvoiceDate(data.getvDate());
            	log.setPostDate(new Date());
            	log.setTransNo(data.getTranNo());
            	log.setVendorName(data.getCoName());
            	log.setAccountAode(data.getAccount());
            	
            	if(data.getCompanyCode()!=null&&data.getPayaccount()!=null) {
            		IMOSAccCodeMap payaccMap = iMOSAccCodeMapRepository.findByCompanyCodeAndImosAcc(data.getCompanyCode(), data.getPayaccount());
            		if(payaccMap!=null) {
            			data.setPayaccount(payaccMap.getMyobAcc());
            			log.setPostStatus("Y");

            			imosPaymentDataList.add(data);
            			logList.add(log);
            		}else {
            			log.setPostStatus("N");
            			log.setMsg("Myob Acc Not found");
            			logList.add(log);
            		}
            	}else {
            		log.setPostStatus("N");
        			log.setMsg("CompanyCode or Account Missing");
        			logList.add(log);
            	}
            }
            
            connection.close();
         }
         // Handle any errors that may have occurred.
         catch (Exception e) {
             e.printStackTrace();
             logger.info("Excpetion:"+e.getMessage());
         }
        
        try(Connection connection = DriverManager.getConnection(connectionUrl,"imos","imos3k");
            	
                PreparedStatement prepsInsertProduct = connection.prepareStatement(queryReciveSql, Statement.RETURN_GENERATED_KEYS);){
            prepsInsertProduct.execute();
            // Retrieve the generated key from the insert.
            resultSet = prepsInsertProduct.getResultSet();
            while (resultSet.next()) {
            	IMOSFinaceData data = new IMOSFinaceData();
            	data.setCoName(resultSet.getString("full_name"));
            	data.setAddrLine1(resultSet.getString("address1"));
            	data.setAddrLine2(resultSet.getString("address2"));
            	data.setAddrLine3(resultSet.getString("address3"));
            	data.setAmout(resultSet.getBigDecimal("amount"));
            	data.setCompanyCode(resultSet.getString("companyCode"));
            	data.setCurrCode("USD");
            	data.setvDate(resultSet.getString("entry_date"));
            	data.setxRate(new BigDecimal(1));
            	data.setPayaccount(resultSet.getString("payaccount"));
            	data.setTranNo(resultSet.getString("trans_no"));
            	data.setInvNo(resultSet.getString("no"));
            	
            	IMOSDataLog log = new IMOSDataLog();
            	log.setAmount(data.getAmout().toString());
            	log.setCompanyCode(data.getCompanyCode());
            	log.setInvoiceDate(data.getvDate());
            	log.setPostDate(new Date());
            	log.setTransNo(data.getTranNo());
            	log.setVendorName(data.getCoName());
            	log.setAccountAode(data.getAccount());
            	
            	if(data.getCompanyCode()!=null&&data.getPayaccount()!=null) {
            		IMOSAccCodeMap payaccMap = iMOSAccCodeMapRepository.findByCompanyCodeAndImosAcc(data.getCompanyCode(), data.getPayaccount());
            		if(payaccMap!=null) {
            			data.setPayaccount(payaccMap.getMyobAcc());
            			log.setPostStatus("Y");

            			imosReciveDataList.add(data);
            			logList.add(log);
            		}else {
            			log.setPostStatus("N");
            			log.setMsg("Myob Acc Not found");
            			logList.add(log);
            		}
            	}else {
            		log.setPostStatus("N");
        			log.setMsg("CompanyCode or Account Missing");
        			logList.add(log);
            	}
            }
            
            connection.close();
         }
         // Handle any errors that may have occurred.
         catch (Exception e) {
             e.printStackTrace();
             logger.info("Excpetion:"+e.getMessage());
         }
        
        try (
        
        	Connection connection = DriverManager.getConnection(connectionUrl,"imos","imos3k");
        	
            PreparedStatement prepsInsertProduct = connection.prepareStatement(queryAPSql, Statement.RETURN_GENERATED_KEYS);) {

            prepsInsertProduct.execute();
            // Retrieve the generated key from the insert.
            resultSet = prepsInsertProduct.getResultSet();
            
            logger.info("ResultSetSize:"+resultSet.toString());
            
            // Print the ID of the inserted row.
            while (resultSet.next()) {
            	IMOSFinaceData data = new IMOSFinaceData();
            	data.setCoName(resultSet.getString("full_name"));
            	data.setAddrLine1(resultSet.getString("address1"));
            	data.setAddrLine2(resultSet.getString("address2"));
            	data.setAddrLine3(resultSet.getString("address3"));
            	data.setAmout(resultSet.getBigDecimal("dol_equ"));
            	data.setCompanyCode(resultSet.getString("companyCode"));
            	data.setCountry(resultSet.getString("country"));
            	data.setCurrCode("USD");
            	data.setvDate(resultSet.getString("vDate"));
            	data.setvType(resultSet.getInt("vType"));
            	data.setxRate(new BigDecimal(1));
            	data.setAccount(resultSet.getString("credit_acct"));
            	data.setTranNo(resultSet.getString("trans_no"));
            	data.setInvNo(resultSet.getString("no"));
				data.setVessel(resultSet.getString("vessel"));
            	data.setVoyNo(resultSet.getString("voyNo"));
            	data.setReference(resultSet.getString("externalRef"));
            	
            	IMOSDataLog log = new IMOSDataLog();
            	log.setAmount(data.getAmout().toString());
            	log.setCompanyCode(data.getCompanyCode());
            	log.setInvoiceDate(data.getvDate());
            	log.setInvoiceReference(data.getReference());
            	log.setInvoiceType(data.getvType().toString());
            	log.setPostDate(new Date());
            	log.setTransNo(data.getTranNo());
            	log.setVendorName(data.getCoName());
            	log.setAccountAode(data.getAccount());
            	
            	if(data.getCompanyCode()!=null&&data.getAccount()!=null&&(data.getCompanyCode().equalsIgnoreCase("PSUG")||data.getReference().length()>9)) {
            		IMOSAccCodeMap accMap = iMOSAccCodeMapRepository.findByCompanyCodeAndImosAcc(data.getCompanyCode(), data.getAccount());
            		if(accMap!=null) {
            			data.setAccount(accMap.getMyobAcc());
            			log.setAccountAode(accMap.getMyobAcc());
            			log.setPostStatus("Y");
            			imosAPDataList.add(data);
            			
            			logList.add(log);
            		}else {
            			log.setPostStatus("N");
            			log.setMsg("Myob Acc Not found");
            			logList.add(log);
            		}
            	}else {
            		log.setPostStatus("N");
        			log.setMsg("CompanyCode or Account Missing");
        			logList.add(log);
            	}
            }
            
            connection.close();
        }
        // Handle any errors that may have occurred.
        catch (Exception e) {
            e.printStackTrace();
            logger.info("Excpetion:"+e.getMessage());
        }
        
        try (
                
            	Connection connection = DriverManager.getConnection(connectionUrl,"imos","imos3k");
                PreparedStatement prepsInsertProduct = connection.prepareStatement(queryARSql, Statement.RETURN_GENERATED_KEYS);) {

                prepsInsertProduct.execute();
                // Retrieve the generated key from the insert.
                resultSet = prepsInsertProduct.getResultSet();
            	logger.info("ResultSetSize2:"+resultSet.toString());
            	
                // Print the ID of the inserted row.
                while (resultSet.next()) {
                	IMOSFinaceData data = new IMOSFinaceData();
                	data.setCoName(resultSet.getString("full_name"));
                	data.setAddrLine1(resultSet.getString("address1"));
                	data.setAddrLine2(resultSet.getString("address2"));
                	data.setAddrLine3(resultSet.getString("address3"));
                	data.setAmout(resultSet.getBigDecimal("dol_equ"));
                	data.setCompanyCode(resultSet.getString("companyCode"));
                	data.setCountry(resultSet.getString("country"));
                	data.setCurrCode("USD");
                	data.setvDate(resultSet.getString("vDate"));
                	data.setvType(resultSet.getInt("vType"));
                	data.setxRate(resultSet.getBigDecimal("xcRate"));
                	data.setAccount(resultSet.getString("credit_acct"));
                	data.setTranNo(resultSet.getString("trans_no"));
                	data.setInvNo(resultSet.getString("no"));
    				data.setVessel(resultSet.getString("vessel"));
                	data.setVoyNo(resultSet.getString("voyNo"));
                	data.setReference(resultSet.getString("externalRef"));
                	
                	IMOSDataLog log = new IMOSDataLog();
                	log.setAmount(data.getAmout().toString());
                	log.setCompanyCode(data.getCompanyCode());
                	log.setInvoiceDate(data.getvDate());
                	log.setInvoiceReference(data.getReference());
                	log.setInvoiceType(data.getvType().toString());
                	log.setPostDate(new Date());
                	log.setTransNo(data.getTranNo());
                	log.setVendorName(data.getCoName());
                	log.setAccountAode(data.getAccount());

                	
                	if(data.getCompanyCode()!=null&&data.getAccount()!=null&&(data.getCompanyCode().equalsIgnoreCase("PSUG")||data.getReference().length()>9)) {
                		IMOSAccCodeMap accMap = iMOSAccCodeMapRepository.findByCompanyCodeAndImosAcc(data.getCompanyCode(), data.getAccount());
                		if(accMap!=null) {
                			data.setAccount(accMap.getMyobAcc());
                			log.setPostStatus("Y");
                			log.setAccountAode(accMap.getMyobAcc());                 	
                			imosARDataList.add(data);

                			logList.add(log);
                		}else {
                			log.setPostStatus("N");
                			log.setMsg("Myob Acc Not found");
                			logList.add(log);
                		}
                	}else {
                		log.setPostStatus("N");
            			log.setMsg("CompanyCode or Account Missing");
            			logList.add(log);
                	}
                }
                
                connection.close();
            }
            // Handle any errors that may have occurred.
            catch (Exception e) {

            	logger.info("Excpetion:"+e.getMessage());
                e.printStackTrace();
            }
        
    	List<String> APCompCodeList = new Vector();
    	
    	for(IMOSFinaceData apdata:imosAPDataList) {
    		if(!APCompCodeList.contains(apdata.getCompanyCode())) {
    			APCompCodeList.add(apdata.getCompanyCode());
    		}
    	}
    	
    	for(IMOSFinaceData apdata:imosARDataList) {
    		if(!APCompCodeList.contains(apdata.getCompanyCode())) {
    			APCompCodeList.add(apdata.getCompanyCode());
    		}
    	}
    	
    	for(IMOSFinaceData apdata:imosPaymentDataList) {
    		if(!APCompCodeList.contains(apdata.getCompanyCode())) {
    			APCompCodeList.add(apdata.getCompanyCode());
    		}
    	}
    	
    	for(IMOSFinaceData apdata:imosReciveDataList) {
    		if(!APCompCodeList.contains(apdata.getCompanyCode())) {
    			APCompCodeList.add(apdata.getCompanyCode());
    		}
    	}
	
    	for(String apcompCode:APCompCodeList) {
    		List<IMOSFinaceData> apFileDates = new Vector();
    		
    		List<IMOSFinaceData> paymentFileDates = new Vector();
    		
        	for(IMOSFinaceData apdata:imosAPDataList) {
        		if(apdata.getCompanyCode().equalsIgnoreCase(apcompCode)) {
        			apFileDates.add(apdata);
        		}
        	}
        	   
        	for(IMOSFinaceData apdata:imosPaymentDataList) {
        		if(apdata.getCompanyCode().equalsIgnoreCase(apcompCode)) {
        			paymentFileDates.add(apdata);
        		}
        	}
        	
        	genernateAPInoivceFile(subDateFolder,apcompCode,apFileDates);
        	
        	genernatePayFile(subDateFolder,apcompCode,paymentFileDates);
    	}
    	
    
    	for(String arcompCode:APCompCodeList) {
    		List<IMOSFinaceData> arFileDates = new Vector();
    		
    		List<IMOSFinaceData> reciveFileDates = new Vector();
    		
        	for(IMOSFinaceData ardata:imosARDataList) {
        		if(ardata.getCompanyCode().equalsIgnoreCase(arcompCode)) {
        			arFileDates.add(ardata);
        		}
        	}
        	
        	for(IMOSFinaceData ardata:imosReciveDataList) {
        		if(ardata.getCompanyCode().equalsIgnoreCase(arcompCode)) {
        			reciveFileDates.add(ardata);
        		}
        	}
              	
        	genernateARInoivceFile(subDateFolder,arcompCode,arFileDates);
        	
        	genernateReciveFile(subDateFolder,arcompCode,reciveFileDates);
    	}
    	
    	iMOSDataLogRepository.save(logList);
	}
	
	private void genernateAPInoivceFile(String subDateFolder,String apcompCode,List<IMOSFinaceData> apFileDates) {
		String filePath = "c:/IMOS_MYOB_DATA/"+subDateFolder+"/"+apcompCode+"/APInvoice.txt";
		
		if(apFileDates==null || apFileDates.size() == 0) {
			return;
		}
		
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
                
               for(IMOSFinaceData apData: apFileDates) 	{
           			String sqlStatement = queryInoviceSql +apData.getTranNo()+"'";
                    try (Connection connection = DriverManager.getConnection(connectionUrl,"imos","imos3k");
                            PreparedStatement prepsInsertProduct = connection.prepareStatement(sqlStatement, Statement.RETURN_GENERATED_KEYS);) {
                    prepsInsertProduct.execute();
                    	
                    ResultSet resultSet3 = prepsInsertProduct.getResultSet();
                	
                    // Print the ID of the inserted row.
                    while (resultSet3.next()) {   
	                   	 writer.printf(apData.getCoName()+"\t"+"\t");
	                   	 writer.printf(apData.getAddrLine1()+"\t");
	                   	 writer.printf(apData.getAddrLine2()+"\t");
	                   	 writer.printf(apData.getAddrLine3()+"\t"+"\t"+"\t");
	                   	 	                   	 
	                   	 if(!apData.getCompanyCode().equalsIgnoreCase("PSUG")) {
	                   		 writer.printf(apData.getInvNo()+"\t");
	                   	 }else {
	                   		 writer.printf(apData.getInvNo()+"\t");
	                   	 }
	                   	 
	                   	 writer.printf(apData.getvDate()+"\t");
	                   	 writer.printf(apData.getInvNo()+"\t"+"\t"+"\t");
	                   	 
	                   	 if(resultSet3.getString("vdesc")!=null) {
		                   	 String desc = resultSet3.getString("vdesc");
		                   	 desc = desc.replaceAll("  ", "");
		                   	 desc = desc.replaceAll("[^\\.A-Za-z0-9_\\* @]","");
	                   		 writer.printf(desc+"\t");
	                   	 }else {
	                   		writer.printf("\t");
	                   	 }
	                   	 
	                   	 writer.printf(apData.getAccount()+"\t");
	                   	 
	                   	 int rate = resultSet3.getInt("rate");
	                   	 String billCode = resultSet3.getString("billcode");
	                   	 BigDecimal amount = resultSet3.getBigDecimal("dol_equ");
	                   	 
	                   	 if(rate> 70 && rate < 100) {
	                   		amount = amount.multiply(new BigDecimal("100")).divide(new BigDecimal(rate), 2 ,BigDecimal.ROUND_HALF_UP);
	                   	 }
	                   	 	                   		 
	                   	 writer.printf(amount+"\t");
	                   	 writer.printf(amount+"\t");
	                   	 
	                   	 if(!apData.getCompanyCode().equalsIgnoreCase("PSUG")) {
	                   		 writer.printf(apData.getVessel()+apData.getVoyNo()+"\t"+"\t");
	                   	 }else {
	                   		 writer.printf(apData.getReference().substring(0,9)+"\t"+"\t");
	                   	 }

	                     writer.printf("\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t");
	                   	 writer.printf(apData.getCurrCode()+"\t");
	                   	 writer.printf(apData.getxRate()+"\t");
	                   	 writer.println();
                    }
                     connection.close();
                    	
                    }        // Handle any errors that may have occurred.
                    catch (Exception e) {
                        e.printStackTrace();
                        logger.info("Exception:"+e.getMessage());
                    }
                	 writer.println();
                }
                
                writer.flush(); // 把缓存区内容压入文件
                writer.close(); // 最后记得关闭文件
    			
            }catch(IOException e){ System.out.println(e); }
	}
	
	private void genernateARInoivceFile(String subDateFolder,String apcompCode,List<IMOSFinaceData> apFileDates) {
		String filePath = "c:/IMOS_MYOB_DATA/"+subDateFolder+"/"+apcompCode+"/ARInvoice.txt";
		
		if(apFileDates==null || apFileDates.size() == 0) {
			return;
		}
		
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
           			String sqlStatement = queryInoviceSql +apData.getTranNo()+"'";
                    try (Connection connection = DriverManager.getConnection(connectionUrl,"imos","imos3k");
                            PreparedStatement prepsInsertProduct = connection.prepareStatement(sqlStatement, Statement.RETURN_GENERATED_KEYS);) {
                    prepsInsertProduct.execute();
                    	
                    ResultSet resultSet3 = prepsInsertProduct.getResultSet();
                	
                    // Print the ID of the inserted row.
                    while (resultSet3.next()) {   
                	
	                	 writer.printf(apData.getCoName()+"\t"+"\t");
	                	 writer.printf(apData.getAddrLine1()+"\t");
	                	 writer.printf(apData.getAddrLine2()+"\t");
	                	 writer.printf(apData.getAddrLine3()+"\t"+"\t");
	                	 writer.printf(apData.getCountry()+"\t"+"\t"+"\t"+"\t");
	                	 writer.printf(apData.getvDate()+"\t");
	                	 
	                   	 if(!apData.getCompanyCode().equalsIgnoreCase("PSUG")) {
	                   		 writer.printf(apData.getInvNo()+"\t"+"\t"+"\t");
	                   	 }else {
	                   		 writer.printf(apData.getInvNo()+"\t"+"\t"+"\t");
	                   	 }

	                   	 if(resultSet3.getString("vdesc")!=null) {
		                   	 String desc = resultSet3.getString("vdesc");
		                   	 desc = desc.replaceAll("  ", "");
		                   	 desc = desc.replaceAll("[^\\.A-Za-z0-9_\\* @]","");
	                   		 writer.printf(desc+"\t");
	                   	 }else {
	                   		writer.printf("\t");
	                   	 }
	                   	 
	                   	writer.printf(apData.getAccount()+"\t");

	                   	 int rate = resultSet3.getInt("rate");
	                   	 BigDecimal amount = resultSet3.getBigDecimal("dol_equ");
	                   	 String billCode = resultSet3.getString("billcode");
	                   	 
	                   	 if(rate> 70 && rate < 100) {
	                   		amount = amount.multiply(new BigDecimal("100")).divide(new BigDecimal(rate), 2 ,BigDecimal.ROUND_HALF_UP);
	                   	 }
	                   	 
	                   	 writer.printf(amount+"\t");
	                   	 writer.printf(amount+"\t");
	                   	 
	                   	 
	                   	 if(!apData.getCompanyCode().equalsIgnoreCase("PSUG")) {
	                   		 writer.printf(apData.getVessel()+apData.getVoyNo()+"\t"+"\t");
	                   	 }else {
	                   		 writer.printf(apData.getReference().substring(0,9)+"\t"+"\t");
	                   	 }

	                     writer.printf("\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t");
	                     
	                	 writer.printf(apData.getCurrCode()+"\t");
	                	 writer.printf(apData.getxRate()+"\t");
	                	 writer.println();
                    }
                     connection.close();
                    }   // Handle any errors that may have occurred.
                    catch (Exception e) {
                        e.printStackTrace();
                        logger.info("Exception:"+e.getMessage());
                    }
                	 writer.println();
                }
                
                writer.flush(); // 把缓存区内容压入文件
                writer.close(); // 最后记得关闭文件
    			
            }catch(IOException e){ System.out.println(e); }
	}
	
	private void genernatePayFile(String subDateFolder,String apcompCode,List<IMOSFinaceData> apFileDates) {
		String filePath = "c:/IMOS_MYOB_DATA/"+subDateFolder+"/"+apcompCode+"/Payment.txt";
		
		if(apFileDates==null || apFileDates.size() == 0) {
			return;
		}
		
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
                	 writer.printf(apData.getPayaccount()+"\t"+"\t");
                	 writer.printf(apData.getvDate()+"\t");
                   	 writer.printf(apData.getInvNo()+"\t"+"\t"+"\t");
                   	 
                   	 

                	 writer.printf(apData.getAmout()+"\t"+"\t"+"\t");
                	 writer.printf(apData.getCurrCode()+"\t");
                	 writer.printf(apData.getxRate()+"\t");
                	 writer.println();
                	 writer.println();
                }
                
                writer.flush(); // 把缓存区内容压入文件
                writer.close(); // 最后记得关闭文件
    			
            }catch(Exception e){ System.out.println(e); }
	}
	
	private void genernateReciveFile(String subDateFolder,String apcompCode,List<IMOSFinaceData> apFileDates) {
		String filePath = "c:/IMOS_MYOB_DATA/"+subDateFolder+"/"+apcompCode+"/Recive.txt";
		
		if(apFileDates==null || apFileDates.size() == 0) {
			return;
		}
			
			 
		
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
                	 writer.printf(apData.getPayaccount()+"\t"+"\t");
                	 writer.printf(apData.getvDate()+"\t"+"\t");
                   	 writer.printf(apData.getInvNo()+"\t"+"\t");
                   	 

                	 writer.printf(apData.getAmout()+"\t"+"\t");
                	 writer.printf(apData.getCurrCode()+"\t");
                	 writer.printf(apData.getxRate()+"\t");
                	 writer.println();
                	 writer.println();
                }
                
                writer.flush(); // 把缓存区内容压入文件
                writer.close(); // 最后记得关闭文件
    			
            }catch(Exception e){ System.out.println(e); }
	}
}
