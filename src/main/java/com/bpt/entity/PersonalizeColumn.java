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
@Table(name = "personalize_column")
public class PersonalizeColumn {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private String uuid;

	@Column(name = "name")
	private String name;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "personalize_table_uuid")
	private PersonalizeTable personalizeTable;

	public String getUuid() {
		return uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public PersonalizeTable getPersonalizeTable() {
		return personalizeTable;
	}

	public void setPersonalizeTable(PersonalizeTable personalizeTable) {
		this.personalizeTable = personalizeTable;
	}

}
