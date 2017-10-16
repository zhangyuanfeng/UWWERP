package com.bpt.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "personalize_configure")
public class PersonalizeConfigure {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "personalize_column_id")
	private PersonalizeColumn personalizeColumn;

	@Column(name = "is_collapsed")
	private Boolean isCollapsed;

	@Column(name = "width")
	private Integer width;

	@Column(name = "order_no")
	private Integer orderNo;

	@Column(name = "pattern")
	private String pattern;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "user_id")
	private User user;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public PersonalizeColumn getPersonalizeColumn() {
		return personalizeColumn;
	}

	public void setPersonalizeColumn(PersonalizeColumn personalizeColumn) {
		this.personalizeColumn = personalizeColumn;
	}

	public Boolean getIsCollapsed() {
		return isCollapsed;
	}

	public void setIsCollapsed(Boolean isCollapsed) {
		this.isCollapsed = isCollapsed;
	}

	public Integer getWidth() {
		return width;
	}

	public void setWidth(Integer width) {
		this.width = width;
	}

	public Integer getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(Integer orderNo) {
		this.orderNo = orderNo;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getPattern() {
		return pattern;
	}

	public void setPattern(String pattern) {
		this.pattern = pattern;
	}

}
