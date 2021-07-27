package com.bpt.service;

import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferDetail;
import com.bpt.repository.BLTransferDetailRepository;
import com.bpt.ui.view.physical.Contract.returnbl.ConfirmBLTransferResponse;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnBLResponse;

@Service
public class BLTransferDetailService {

	@Autowired
	private BLTransferDetailRepository bLTransferDetailRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	public List<BLTransferDetail> findByBLTransfer(BLTransfer bLTransfer) {
		return bLTransferDetailRepository.findByBLTransfer(bLTransfer);
	}

	public void save(BLTransferDetail bLTransferDetail) {
		bLTransferDetailRepository.save(bLTransferDetail);
	}

	public void delete(BLTransferDetail bLTransferDetail) {
		bLTransferDetailRepository.delete(bLTransferDetail);
	}
	
	public List<ConfirmBLTransferResponse> getConfirmBLTransfer(){
		String sql = "select DISTINCT brm.bl_id blId, cr.resource_ref as resourceRef,cr.ship as vesslName,cef.file_name as fileName,IFNULL(bt.send_date,bt.create_time) sendTime, ur.userid submitBy, cef.upload_time as uploadTime,bt.dhl_no as dhl from bl_transfer bt "
				+ "LEFT JOIN bl_transfer_detail btd on btd.bl_transfer_id = bt.id "
				+ "LEFT JOIN contract_event_file cef on btd.file_id = cef.id "
				+ "LEFT JOIN bl_transfer_mapping btm on btm.bl_transfer_id = bt.id "
				+ "LEFT JOIN bl_resource_mapping brm on brm.bl_id = btm.lading_bill_id "
				+ "LEFT JOIN contractresource cr on cr.id = brm.resource_id "
				+ "LEFT JOIN contract c on c.id = cr.contract_id "
				+ "LEFT JOIN `user` ur on ur.id = bt.create_by "
				+ "where bt.create_time > STR_TO_DATE('01/05/21','%d/%m/%y') and c.profit_center_id = 14 and bt.status IN (267,268)" ;
		
		RowMapper<ConfirmBLTransferResponse> rowMapper = new BeanPropertyRowMapper<>(ConfirmBLTransferResponse.class);

		return jdbcTemplate.query(sql, rowMapper);
	}
}
