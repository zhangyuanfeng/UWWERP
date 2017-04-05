package com.bpt.entity;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.bpt.aop.history.BaseEntity;

@SuppressWarnings("serial")
@Entity
public class NoticeDebetDetail implements Serializable, BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dn_id")
	private NoticeDebet noticeDebet;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoice_id")
	private ContractInvoice contractInvoice;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public NoticeDebet getNoticeDebet() {
		return noticeDebet;
	}

	public void setNoticeDebet(NoticeDebet noticeDebet) {
		this.noticeDebet = noticeDebet;
	}

	public ContractInvoice getContractInvoice() {
		return contractInvoice;
	}

	public void setContractInvoice(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		NoticeDebetDetail other = (NoticeDebetDetail) obj;
		if (other.getContractInvoice().getId() == this.getContractInvoice().getId()) {
			return true;
		} else
			return false;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		NoticeDebetDetail other = (NoticeDebetDetail) obj;
		if (contractInvoice == null) {
			if (other.contractInvoice != null)
				return false;
		} else if (!contractInvoice.equals(other.contractInvoice))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (noticeDebet == null) {
			if (other.noticeDebet != null)
				return false;
		} else if (!noticeDebet.equals(other.noticeDebet))
			return false;
		return true;
	}

}
