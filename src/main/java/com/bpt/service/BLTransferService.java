package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BLPool;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.repository.BLTransferRepository;
import com.constant.ItemEnum;

@Service
public class BLTransferService {

	@Autowired
	private BLTransferRepository bLTransferRepository;
	@Autowired
	private BLTransferMappingService bLTransferMappingService;
	@Autowired
	private BLPoolService bLPoolService;

	public List<BLTransfer> findByContract(Contract contract) {
		return bLTransferRepository.findBLTransferByContract(contract);
	}

	public void save(BLTransfer bLTransfer) {
		bLTransferRepository.save(bLTransfer);
		updateBLPoolStatus(bLTransfer);
	}

	private void updateBLPoolStatus(BLTransfer bLTransfer) {
		if (bLTransfer.getStatus() == null) {
			return;
		}

		// 根据bLTransfer的状态，来调整相关的BL在BLPool中的状态
		Item bLPoolStatus = null;

		// 这里记得使用Id来比较哦，因为bLTransfer中的status可能是创建后设置id生成的，而非从数据库查询得到的
		if (bLTransfer.getStatus().getId() == ItemEnum.getInstance().BL_TRANSFER_STATUS_APPROVED.getId()) {
			bLPoolStatus = ItemEnum.getInstance().BL_IN_TRANSIT.getItem();
		} else if (bLTransfer.getStatus().getId() == ItemEnum.getInstance().BL_TRANSFER_STATUS_REJECTED.getId()) {
			bLPoolStatus = ItemEnum.getInstance().BL_USABLE.getItem();
		} else if (bLTransfer.getStatus().getId() == ItemEnum.getInstance().BL_TRANSFER_STATUS_PENDING_APPROVE
				.getId()) {
			bLPoolStatus = ItemEnum.getInstance().BL_PENDING_APPROVAL.getItem();
		} else if (bLTransfer.getStatus().getId() == ItemEnum.getInstance().BL_TRANSFER_STATUS_COSTOMER_RECIVED
				.getId()) {
			bLPoolStatus = ItemEnum.getInstance().BL_COMPLETED.getItem();
		}

		if (bLPoolStatus == null) {
			return;
		}

		List<BLTransferMapping> bLTransferMappings = bLTransferMappingService.findByBLTransferMapping(bLTransfer);
		for (BLTransferMapping bLTransferMapping : bLTransferMappings) {
			BLPool bLPool = bLPoolService.findByLadingbill(bLTransferMapping.getLadingBillId());
			bLPool.setStatus(bLPoolStatus);
			bLPoolService.save(bLPool);
		}
	}

	public void delete(BLTransfer bLTransfer) {
		bLTransferRepository.delete(bLTransfer);
	}

	public BLTransfer findById(Integer id) {
		return bLTransferRepository.findOne(id);
	}

	List<Contractresource> findContractresourceByBLTransfer(BLTransfer blTransfer) {
		return bLTransferRepository.findContractresourceByBLTransfer(blTransfer);
	}
}
