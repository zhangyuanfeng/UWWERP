package com.bpt.entity;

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

import com.bpt.aop.history.BaseEntity;

@Entity
@Table(name = "loi")
public class Loi implements BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "agent_id")
	private Company agent;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "loi_status")
	private Item status;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "loi_deliver_to")
	private Company deliver;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createUser;

	@Column(name = "create_date")
	private Date createDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_by")
	private User updateUser;

	@Column(name = "update_date")
	private Date updateDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource resource;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "loi_issued_by")
	private Company issuer;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "import_deliver_to")
	private Company importDeliver;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "import_issued_by")
	private Company importIssuer;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "disport")
	private Port disport;
	
	private String remark;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public Company getAgent() {
		return agent;
	}

	public void setAgent(Company agent) {
		this.agent = agent;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Company getDeliver() {
		return deliver;
	}

	public void setDeliver(Company deliver) {
		this.deliver = deliver;
	}

	public User getCreateUser() {
		return createUser;
	}

	public void setCreateUser(User createUser) {
		this.createUser = createUser;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public User getUpdateUser() {
		return updateUser;
	}

	public void setUpdateUser(User updateUser) {
		this.updateUser = updateUser;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	

	public Contractresource getResource() {
		return resource;
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
	}

	public Company getIssuer() {
		return issuer;
	}

	public void setIssuer(Company issuer) {
		this.issuer = issuer;
	}

	public Company getImportDeliver() {
		return importDeliver;
	}

	public void setImportDeliver(Company importDeliver) {
		this.importDeliver = importDeliver;
	}

	public Company getImportIssuer() {
		return importIssuer;
	}

	public void setImportIssuer(Company importIssuer) {
		this.importIssuer = importIssuer;
	}

	
	public Port getDisport() {
		return disport;
	}

	public void setDisport(Port disport) {
		this.disport = disport;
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
		Loi other = (Loi) obj;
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
		Loi other = (Loi) obj;
		if (agent == null) {
			if (other.agent != null)
				return false;
		} else if (!agent.equals(other.agent))
			return false;
		if (contract == null) {
			if (other.contract != null)
				return false;
		} else if (!contract.equals(other.contract))
			return false;
		if (createDate == null) {
			if (other.createDate != null)
				return false;
		} else if (!createDate.equals(other.createDate))
			return false;
		if (createUser == null) {
			if (other.createUser != null)
				return false;
		} else if (!createUser.equals(other.createUser))
			return false;
		if (deliver == null) {
			if (other.deliver != null)
				return false;
		} else if (!deliver.equals(other.deliver))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (remark == null) {
			if (other.remark != null)
				return false;
		} else if (!remark.equals(other.remark))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (updateDate == null) {
			if (other.updateDate != null)
				return false;
		} else if (!updateDate.equals(other.updateDate))
			return false;
		if (updateUser == null) {
			if (other.updateUser != null)
				return false;
		} else if (!updateUser.equals(other.updateUser))
			return false;
		return true;
	}

}
