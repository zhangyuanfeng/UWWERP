package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Item;
import com.bpt.entity.NoticeDebet;

@Entity
@Table(name = "notice_debet_history")
public class NoticeDebetHistory implements BaseEntityHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "notice_type")
	private Integer noticeTypeId;

	@Column(name = "counter_party")
	private Integer counterPartyId;

	private BigDecimal amount;

	@Column(name = "notice_date")
	private Date noticeDate;

	@Column(name = "create_by")
	private Integer createBy;

	@Column(name = "create_time")
	private Date createTime;

	@Column(name = "debet_notice_ref")
	private String debetNoticeRef;

	@Column(name = "notice_debet_id")
	private Integer noticeDebetId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id")
	private Item status;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getNoticeTypeId() {
		return noticeTypeId;
	}

	public void setNoticeTypeId(Integer noticeTypeId) {
		this.noticeTypeId = noticeTypeId;
	}

	public Integer getCounterPartyId() {
		return counterPartyId;
	}

	public void setCounterPartyId(Integer counterPartyId) {
		this.counterPartyId = counterPartyId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Date getNoticeDate() {
		return noticeDate;
	}

	public void setNoticeDate(Date noticeDate) {
		this.noticeDate = noticeDate;
	}

	public Integer getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Integer createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getDebetNoticeRef() {
		return debetNoticeRef;
	}

	public void setDebetNoticeRef(String debetNoticeRef) {
		this.debetNoticeRef = debetNoticeRef;
	}

	public Integer getNoticeDebetId() {
		return noticeDebetId;
	}

	public void setNoticeDebetId(Integer noticeDebetId) {
		this.noticeDebetId = noticeDebetId;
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

	
	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	@Override
	public void paste(Object obj) {
		NoticeDebet noticeDebet = (NoticeDebet) obj;
		if (noticeDebet.getNoticeType() != null) {
			this.noticeTypeId = noticeDebet.getNoticeType().getId();
		}
		if (noticeDebet.getCounterParty() != null) {
			this.counterPartyId = noticeDebet.getCounterParty().getId();
		}
		this.amount = noticeDebet.getAmount();
		this.noticeDate = noticeDebet.getNoticeDate();
		if (noticeDebet.getCreateBy() != null) {
			this.createBy = noticeDebet.getCreateBy().getId();
		}
		this.createTime = noticeDebet.getCreateTime();
		this.debetNoticeRef = noticeDebet.getDebetNoticeRef();
		this.noticeDebetId = noticeDebet.getId();
		this.status = noticeDebet.getStatus();
	}

}
