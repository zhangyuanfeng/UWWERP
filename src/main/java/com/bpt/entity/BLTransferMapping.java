package com.bpt.entity;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;


@Entity
@Table(name = "bl_transfer_mapping")
public class BLTransferMapping {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id; 
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bl_transfer_id")
	private BLTransfer blTransferId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lading_bill_id")
	private Ladingbill ladingBillId;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BLTransfer getBlTransferId() {
		return blTransferId;
	}

	public void setBlTransferId(BLTransfer blTransferId) {
		this.blTransferId = blTransferId;
	}

	public Ladingbill getLadingBillId() {
		return ladingBillId;
	}

	public void setLadingBillId(Ladingbill ladingBillId) {
		this.ladingBillId = ladingBillId;
	}

}
