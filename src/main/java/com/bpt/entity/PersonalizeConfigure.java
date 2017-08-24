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
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private String uuid;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "personalize_column_uuid")
	private PersonalizeColumn personalizeColumn;

	@Column(name = "is_visible")
	private Boolean isVisible;

	@Column(name = "size")
	private Integer size;

	@Column(name = "order")
	private Integer order;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "user_id")
	private User user;

	public String getUuid() {
		return uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

	public PersonalizeColumn getPersonalizeColumn() {
		return personalizeColumn;
	}

	public void setPersonalizeColumn(PersonalizeColumn personalizeColumn) {
		this.personalizeColumn = personalizeColumn;
	}

	public Boolean getIsVisible() {
		return isVisible;
	}

	public void setIsVisible(Boolean isVisible) {
		this.isVisible = isVisible;
	}

	public Integer getSize() {
		return size;
	}

	public void setSize(Integer size) {
		this.size = size;
	}

	public Integer getOrder() {
		return order;
	}

	public void setOrder(Integer order) {
		this.order = order;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

}
