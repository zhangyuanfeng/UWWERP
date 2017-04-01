package com.bpt.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "bl_transfer_detail")
public class BLTransferDetail {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "bl_transfer_id")
	private BLTransfer bLTransfer;

	@ManyToOne
	@JoinColumn(name = "file_id")
	private ContractEventFile contractEventFile;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BLTransfer getbLTransfer() {
		return bLTransfer;
	}

	public void setbLTransfer(BLTransfer bLTransfer) {
		this.bLTransfer = bLTransfer;
	}

	public ContractEventFile getContractEventFile() {
		return contractEventFile;
	}

	public void setContractEventFile(ContractEventFile contractEventFile) {
		this.contractEventFile = contractEventFile;
	}

}
