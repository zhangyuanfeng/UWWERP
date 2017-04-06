package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.NoticeDebetDetail;

@Entity
@Table(name = "notice_debet_detail_history")
public class NoticeDebetDetailHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "dn_id")
	private Integer noticeDebetId;

	@Column(name = "invoice_id")
	private Integer contractInvoiceId;

	@Column(name = "notice_debet_detail_id")
	private Integer noticeDebetDetailId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getNoticeDebetId() {
		return noticeDebetId;
	}

	public void setNoticeDebetId(Integer noticeDebetId) {
		this.noticeDebetId = noticeDebetId;
	}

	public Integer getContractInvoiceId() {
		return contractInvoiceId;
	}

	public void setContractInvoiceId(Integer contractInvoiceId) {
		this.contractInvoiceId = contractInvoiceId;
	}

	public Integer getNoticeDebetDetailId() {
		return noticeDebetDetailId;
	}

	public void setNoticeDebetDetailId(Integer noticeDebetDetailId) {
		this.noticeDebetDetailId = noticeDebetDetailId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	@Override
	public void paste(Object obj) {
		NoticeDebetDetail noticeDebetDetail = (NoticeDebetDetail) obj;
		this.noticeDebetDetailId = noticeDebetDetail.getId();
		if (noticeDebetDetail.getNoticeDebet() != null) {
			this.noticeDebetId = noticeDebetDetail.getNoticeDebet().getId();
		}
		if (noticeDebetDetail.getContractInvoice() != null) {
			this.contractInvoiceId = noticeDebetDetail.getContractInvoice().getId();
		}
	}

}
