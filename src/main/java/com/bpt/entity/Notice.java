package com.bpt.entity;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Cacheable(true)
@Table(name = "notice")
public class Notice {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(name = "target_user_id")
	private Integer targetUserId;

	@Column(name = "create_time")
	private Date createTime;

	// 1正常显示，0撤销
	@Column(name = "status")
	private Integer status;

	@ManyToOne
	@JoinColumn(name = "notice_type_id")
	private NoticeType noticeType;

	@Column(name = "notice_data_id")
	private Integer noticeDataId;

	@Column(name = "notice_data_ref")
	private String noticeDataRef;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getTargetUserId() {
		return targetUserId;
	}

	public void setTargetUserId(Integer targetUserId) {
		this.targetUserId = targetUserId;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public NoticeType getNoticeType() {
		return noticeType;
	}

	public void setNoticeType(NoticeType noticeType) {
		this.noticeType = noticeType;
	}

	public Integer getNoticeDataId() {
		return noticeDataId;
	}

	public void setNoticeDataId(Integer noticeDataId) {
		this.noticeDataId = noticeDataId;
	}

	public String getNoticeDataRef() {
		return noticeDataRef;
	}

	public void setNoticeDataRef(String noticeDataRef) {
		this.noticeDataRef = noticeDataRef;
	}

}
