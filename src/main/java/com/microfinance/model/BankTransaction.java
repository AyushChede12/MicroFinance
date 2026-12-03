package com.microfinance.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
public class BankTransaction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String accountNumber;
	private String date;
	private String narration;
	private Double credit;
	private Double debit;
	private Double balance;
	private String transactionType; // DEPOSIT / WITHDRAW
	private String referenceNo;

	@ManyToOne
	@JoinColumn(name = "bank_id", nullable = false)
	@JsonIgnoreProperties({ "branches" })
	private BankModule bank;

	@ManyToOne
	@JoinColumn(name = "branch_id")
	@JsonIgnoreProperties({ "bank" })
	private BranchModule branch;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getNarration() {
		return narration;
	}

	public void setNarration(String narration) {
		this.narration = narration;
	}

	public Double getCredit() {
		return credit;
	}

	public void setCredit(Double credit) {
		this.credit = credit;
	}

	public Double getDebit() {
		return debit;
	}

	public void setDebit(Double debit) {
		this.debit = debit;
	}

	public Double getBalance() {
		return balance;
	}

	public void setBalance(Double balance) {
		this.balance = balance;
	}

	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

	public String getReferenceNo() {
		return referenceNo;
	}

	public void setReferenceNo(String referenceNo) {
		this.referenceNo = referenceNo;
	}

	public BankModule getBank() {
		return bank;
	}

	public void setBank(BankModule bank) {
		this.bank = bank;
	}

	public BranchModule getBranch() {
		return branch;
	}

	public void setBranch(BranchModule branch) {
		this.branch = branch;
	}

}
