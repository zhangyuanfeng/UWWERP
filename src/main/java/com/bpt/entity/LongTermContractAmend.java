package com.bpt.entity;

import java.io.Serializable;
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
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import com.bpt.entity.Item;

@Entity
@Table(name = "long_term_contract_amend")
@NamedQuery(name = "LongTermContractAmend.findAll", query = "SELECT l FROM LongTermContractAmend l")
public class LongTermContractAmend implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "long_term_contract_amend_id")
	private LongTermContract longTermContract;

	@Column(name = "lt_contract_ref")
	private String ltContractRef;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "int_bu")
	private CompanyTeam intBu;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counterparty")
	private Company counterparty;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id")
	private ContractStatus status;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "trader_id")
	private User trader;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "operator_id")
	private User operator;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "broker_id")
	private Company broker;

	@Column(name = "contract_create_date")
	private Date contractCreateDate;

	@Column(name = "contract_date")
	private Date contractDate;

	@Column(name = "contract_expired_date")
	private Date contractExpiredDate;

	private BigDecimal quantity;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "quantity_unit")
	private Item quantityUnit;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "regard_as_id")
	private Company regardAs;

	@Column(name = "counterparty_ref")
	private String counterpartyRef;

	@Column(name = "additional_remarks")
	private String additionalRemarks;
	
	@Column(name = "version")
	private Integer version;
	@ManyToOne(fetch = FetchType.EAGER)
	
	@JoinColumn(name = "role_id")
	private Item role;
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public LongTermContract getLongTermContract() {
		return longTermContract;
	}

	public void setLongTermContract(LongTermContract longTermContract) {
		this.longTermContract = longTermContract;
	}

	public String getLtContractRef() {
		return ltContractRef;
	}

	public void setLtContractRef(String ltContractRef) {
		this.ltContractRef = ltContractRef;
	}

	public CompanyTeam getIntBu() {
		return intBu;
	}

	public void setIntBu(CompanyTeam intBu) {
		this.intBu = intBu;
	}

	public Company getCounterparty() {
		return counterparty;
	}

	public void setCounterparty(Company counterparty) {
		this.counterparty = counterparty;
	}

	public ContractStatus getStatus() {
		return status;
	}

	public void setStatus(ContractStatus status) {
		this.status = status;
	}

	public User getTrader() {
		return trader;
	}

	public void setTrader(User trader) {
		this.trader = trader;
	}

	public User getOperator() {
		return operator;
	}

	public void setOperator(User operator) {
		this.operator = operator;
	}

	public Company getBroker() {
		return broker;
	}

	public void setBroker(Company broker) {
		this.broker = broker;
	}

	public Date getContractCreateDate() {
		return contractCreateDate;
	}

	public void setContractCreateDate(Date contractCreateDate) {
		this.contractCreateDate = contractCreateDate;
	}

	public Date getContractDate() {
		return contractDate;
	}

	public void setContractDate(Date contractDate) {
		this.contractDate = contractDate;
	}

	public Date getContractExpiredDate() {
		return contractExpiredDate;
	}

	public void setContractExpiredDate(Date contractExpiredDate) {
		this.contractExpiredDate = contractExpiredDate;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public Item getQuantityUnit() {
		return quantityUnit;
	}

	public void setQuantityUnit(Item quantityUnit) {
		this.quantityUnit = quantityUnit;
	}

	public Company getRegardAs() {
		return regardAs;
	}

	public void setRegardAs(Company regardAs) {
		this.regardAs = regardAs;
	}

	public String getCounterpartyRef() {
		return counterpartyRef;
	}

	public void setCounterpartyRef(String counterpartyRef) {
		this.counterpartyRef = counterpartyRef;
	}

	public String getAdditionalRemarks() {
		return additionalRemarks;
	}

	public void setAdditionalRemarks(String additionalRemarks) {
		this.additionalRemarks = additionalRemarks;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}
	
	
	
	public Item getRole() {
		return role;
	}

	public void setRole(Item role) {
		this.role = role;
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
		LongTermContractAmend other = (LongTermContractAmend) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		LongTermContractAmend other = (LongTermContractAmend) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (ltContractRef == null) {
			if (other.ltContractRef != null)
				return false;
		} else if (!ltContractRef.equals(other.ltContractRef))
			return false;
		if (intBu == null) {
			if (other.intBu != null)
				return false;
		} else if (!intBu.equals(other.intBu))
			return false;
		if (counterparty == null) {
			if (other.counterparty != null)
				return false;
		} else if (!counterparty.equals(other.counterparty))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (trader == null) {
			if (other.trader != null)
				return false;
		} else if (!trader.equals(other.trader))
			return false;
		if (operator == null) {
			if (other.operator != null)
				return false;
		} else if (!operator.equals(other.operator))
			return false;
		if (broker == null) {
			if (other.broker != null)
				return false;
		} else if (!broker.equals(other.broker))
			return false;
		if (broker == null) {
			if (other.broker != null)
				return false;
		} else if (!broker.equals(other.broker))
			return false;
		if (contractCreateDate == null) {
			if (other.contractCreateDate != null)
				return false;
		} else if (!contractCreateDate.equals(other.contractCreateDate))
			return false;
		if (contractDate == null) {
			if (other.contractDate != null)
				return false;
		} else if (!contractDate.equals(other.contractDate))
			return false;
		if (contractExpiredDate == null) {
			if (other.contractExpiredDate != null)
				return false;
		} else if (!contractExpiredDate.equals(other.contractExpiredDate))
			return false;
		if (quantity == null) {
			if (other.quantity != null)
				return false;
		} else if (!quantity.equals(other.quantity))
			return false;
		if (quantityUnit == null) {
			if (other.quantityUnit != null)
				return false;
		} else if (!quantityUnit.equals(other.quantityUnit))
			return false;
		if (regardAs == null) {
			if (other.regardAs != null)
				return false;
		} else if (!regardAs.equals(other.regardAs))
			return false;
		if (counterpartyRef == null) {
			if (other.counterpartyRef != null)
				return false;
		} else if (!counterpartyRef.equals(other.counterpartyRef))
			return false;
		if (additionalRemarks == null) {
			if (other.additionalRemarks != null)
				return false;
		} else if (!additionalRemarks.equals(other.additionalRemarks))
			return false;
		return true;
	}
}
