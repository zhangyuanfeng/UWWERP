package com.bpt.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ReportComment;
import com.bpt.repository.ActivityControlRepository;
import com.bpt.repository.ReportCommentRepository;

@Service
public class ReportCommentService {

	@Autowired
	private ReportCommentRepository reportCommentRepository;

	public ReportComment findById(Integer id) {
		return reportCommentRepository.findById(id);

	}
	
	public List<ReportComment> findByReportNameAndKeyName(String reportName,String keyName){
		return reportCommentRepository.findByReportNameAndKeyName(reportName, keyName);
	}

	public ReportComment save(ReportComment reportComment) {
		return reportCommentRepository.save(reportComment);

	}
	
	public BigDecimal findSumKeyAmountByReportNameAndKeyName(String reportName,String keyName){
		return reportCommentRepository.findSumKeyAmountByReportNameAndKeyName(reportName, keyName);
	}
	
	public BigDecimal findAvgValueByReportNameAndKeyName(String reportName,String keyName){
		BigDecimal avg = new BigDecimal("0");
		BigDecimal totalPrice = new BigDecimal("0");
		BigDecimal totalAmount = new BigDecimal("0");
		List<ReportComment> list = reportCommentRepository.findByReportNameAndKeyName(reportName, keyName);
		
		for(ReportComment item:list){
			if(item.getKeyVaule()!=null&&item.getKeyAmount()!=null){
				totalPrice = totalPrice.add(item.getKeyVaule().multiply(item.getKeyAmount()));
				totalAmount = totalAmount.add(item.getKeyAmount());
			}
		}
		
		if(totalAmount.compareTo(new BigDecimal("0"))>0){
			avg = totalPrice.divide(totalAmount, 2, BigDecimal.ROUND_HALF_UP);
		}
		return avg;
	}
	
	public void delete(ReportComment reportComment){
		reportCommentRepository.delete(reportComment);
	}

}
