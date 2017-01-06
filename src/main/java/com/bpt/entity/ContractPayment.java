package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the contract_cost database table.
 * 
 */
@Entity
@Table(name="contract_payment")
@NamedQuery(name="ContractPayment.findAll", query="SELECT c FROM ContractPayment c")
public class ContractPayment implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double amount;
	
	private String detail;
	
	@Column(name="payment_ref")
	private String paymentRef;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="payment_term")
	private Item paymentTerm;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="request_user")
	private User requester;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="payment_status")
	private Item paymentStatus;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="currency_id")
	private Item currency;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="bank_account")
	private BankAccount bankAccount;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="lc")
	private Letterofcredit lc;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="contract_id")
	private Contract contract;

	@Temporal(TemporalType.DATE)
	@Column(name="estimate_payment_date")
	private Date estPaymentDate;
	
	@Temporal(TemporalType.DATE)
	@Column(name="request_payment_date")
	private Date requestPaymentDate;

	@Temporal(TemporalType.DATE)
	@Column(name="payment_date")
	private Date paymentDate;

	//bi-directional many-to-one association to Company
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="counterparty")
	private Company Counterparty;

	public ContractPayment() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public String getPaymentRef() {
		return paymentRef;
	}

	public void setPaymentRef(String paymentRef) {
		this.paymentRef = paymentRef;
	}

	public Item getPaymentTerm() {
		return paymentTerm;
	}

	public void setPaymentTerm(Item paymentTerm) {
		this.paymentTerm = paymentTerm;
	}

	public User getRequester() {
		return requester;
	}

	public void setRequester(User requester) {
		this.requester = requester;
	}

	public Item getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(Item paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}

	public BankAccount getBankAccount() {
		return bankAccount;
	}

	public void setBankAccount(BankAccount bankAccount) {
		this.bankAccount = bankAccount;
	}

	public Letterofcredit getLc() {
		return lc;
	}

	public void setLc(Letterofcredit lc) {
		this.lc = lc;
	}

	public Date getRequestPaymentDate() {
		return requestPaymentDate;
	}

	public void setRequestPaymentDate(Date requestPaymentDate) {
		this.requestPaymentDate = requestPaymentDate;
	}

	public Date getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Date paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Company getCounterparty() {
		return Counterparty;
	}

	public void setCounterparty(Company counterparty) {
		Counterparty = counterparty;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public Date getEstPaymentDate() {
		return estPaymentDate;
	}

	public void setEstPaymentDate(Date estPaymentDate) {
		this.estPaymentDate = estPaymentDate;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}



}