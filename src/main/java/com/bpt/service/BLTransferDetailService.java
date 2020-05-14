package com.bpt.service;

import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferDetail;
import com.bpt.repository.BLTransferDetailRepository;

@Service
public class BLTransferDetailService {

	@Autowired
	private BLTransferDetailRepository bLTransferDetailRepository;

	public List<BLTransferDetail> findByBLTransfer(BLTransfer bLTransfer) {
		return bLTransferDetailRepository.findByBLTransfer(bLTransfer);
	}

	public void save(BLTransferDetail bLTransferDetail) {
		bLTransferDetailRepository.save(bLTransferDetail);
	}

	public void delete(BLTransferDetail bLTransferDetail) {
		bLTransferDetailRepository.delete(bLTransferDetail);
	}
}
