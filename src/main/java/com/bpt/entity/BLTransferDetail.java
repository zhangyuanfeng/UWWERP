package com.bpt.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;

@Entity
@Table(name = "bl_transfer_detail")
public class BLTransferDetail implements BaseEntity {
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

	/*此段影响文件显示，注释*/
	/*@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}*/

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BLTransferDetail other = (BLTransferDetail) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	} 

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BLTransferDetail other = (BLTransferDetail) obj;
		if (bLTransfer == null) {
			if (other.bLTransfer != null)
				return false;
		} else if (!bLTransfer.equals(other.bLTransfer))
			return false;
		if (contractEventFile == null) {
			if (other.contractEventFile != null)
				return false;
		} else if (!contractEventFile.equals(other.contractEventFile))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}
