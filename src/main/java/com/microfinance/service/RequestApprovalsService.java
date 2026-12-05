package com.microfinance.service;

import java.util.List;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.microfinance.model.AddnewinvestmentPM;
import com.microfinance.model.CreateSavingsAccount;
import com.microfinance.model.DailyPremiumRenewalPM;
import com.microfinance.model.FlexibleRenewal;
import com.microfinance.model.PolicyRenewal;
import com.microfinance.model.TransferShare;
import com.microfinance.model.addCustomer;
import com.microfinance.model.partialMaturityPayment;
import com.microfinance.model.savingAccountFundTransfer;
import com.microfinance.repository.AddCustomerRepo;
import com.microfinance.repository.AddInvestmentRepo;
import com.microfinance.repository.CreateSavingAccountRepo;
import com.microfinance.repository.DailyPremiumRenewalRepo;
import com.microfinance.repository.FlexibleRenewalRepo;
import com.microfinance.repository.PartialMaturitypaymentRepo;
import com.microfinance.repository.PolicyRenewalRepo;
import com.microfinance.repository.SavingAccountFundTransferRepo;
import com.microfinance.repository.TransferShareRepo;
import com.microfinance.model.AccountTransaction;
import com.microfinance.model.FullMaturity;
import com.microfinance.model.IncomingReceiptEntry;
import com.microfinance.model.LoanPayment;
import com.microfinance.model.OutgoingPaymentEntry;
import com.microfinance.repository.AccountTransactionRepo;
import com.microfinance.repository.FullMaturityRepo;
import com.microfinance.repository.IncomingReceiptRepo;
import com.microfinance.repository.LoanPaymentRepo;
import com.microfinance.repository.OutgoingPaymentRepo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;



@Service
public class RequestApprovalsService {
	
	@Autowired
	AddCustomerRepo addCustomerRepo;
	
	@Autowired
	CreateSavingAccountRepo createSavingAccountRepo;
	
	@Autowired
	AddInvestmentRepo addInvestmentRepo;
	
	@Autowired
	PolicyRenewalRepo policyRenewalRepo;
	
	@Autowired
	FlexibleRenewalRepo flexibleRenewalRepo;
	
	@Autowired
	DailyPremiumRenewalRepo dailyPremiumRenewalRepo;
	
	@Autowired
	SavingAccountFundTransferRepo savingAccountFundTransferRepo;
	
	@Autowired
	TransferShareRepo transferShareRepo;
	
	@Autowired
	PartialMaturitypaymentRepo partialMaturitypaymentRepo;

	@Autowired
	FullMaturityRepo fullMaturityRepo;

	@Autowired
	AccountTransactionRepo accountTransactionRepo;

	@Autowired
	LoanPaymentRepo loanPaymentRepo;

	@Autowired
	IncomingReceiptRepo incomingReceiptRepo;

	@Autowired
	OutgoingPaymentRepo outgoingPaymentRepo;
	
	public List<addCustomer> findAllMemberCode() {
		// TODO Auto-generated method stub
		List<addCustomer> list = addCustomerRepo.findAll();
		return list;

	}


	public Optional<addCustomer> findByIdShowStatus(Long id) {
		// TODO Auto-generated method stub
		return addCustomerRepo.findById(id);
	}

	public addCustomer save(addCustomer customer) {
		// TODO Auto-generated method stub
		return addCustomerRepo.save(customer);
	}

	public List<addCustomer> getUnapprovedCustomersByMemberCode(String branchName) {
		// TODO Auto-generated method stub
		return addCustomerRepo.findByIsApprovedFalseAndMemberCode(branchName);
	}

	public List<addCustomer> getUnapprovedCustomers() {
	    return addCustomerRepo.findByIsApprovedFalse();
	}

	public List<CreateSavingsAccount> getUnapprovedSavingTransaction() {
		// TODO Auto-generated method stub
		return createSavingAccountRepo.findByIsApprovedFalse();
	}

	public Optional<CreateSavingsAccount> SavingTransactionById(Long id) {
		// TODO Auto-generated method stub
		return createSavingAccountRepo.findById(id);
	}

	public CreateSavingsAccount save(CreateSavingsAccount customer) {
		// TODO Auto-generated method stub
		return createSavingAccountRepo.save(customer);
	}

	public List<AddnewinvestmentPM> getAllUnapprovedAddNewInvestment() {
		// TODO Auto-generated method stub
		return addInvestmentRepo.findByIsApprovedFalse();
	}

	public Optional<AddnewinvestmentPM> findByIdShowStatusInvestment(Long id) {
		// TODO Auto-generated method stub
		return addInvestmentRepo.findById(id);
	}


	public AddnewinvestmentPM save(AddnewinvestmentPM investment) {
		// TODO Auto-generated method stub
		return addInvestmentRepo.save(investment);
	}


	public List<PolicyRenewal> getAllUnapprovedPolicyRenewalData() {
		// TODO Auto-generated method stub
	 return policyRenewalRepo.findByIsApprovedFalse();
	}


	public PolicyRenewal saveRenewal(PolicyRenewal renewal) {
		// TODO Auto-generated method stub
		return policyRenewalRepo.save(renewal); 
	}


	public Optional<PolicyRenewal> approveRDFromPolicyRenewal(Long id) {
		// TODO Auto-generated method stub
		return policyRenewalRepo.findById(id);
	}


	public List<FlexibleRenewal> getUnapprovedFlexibleRenewalData() {
		// TODO Auto-generated method stub
		return flexibleRenewalRepo.findByIsApprovedFalse();
	}

	public Optional<FlexibleRenewal> findFlexibleRenewalById(Long id) {
		// TODO Auto-generated method stub
		return flexibleRenewalRepo.findById(id);
	}


	public Optional<FlexibleRenewal> approveFDFromFlexibleRenewalInApproval(Long id) {
		// TODO Auto-generated method stub
		return flexibleRenewalRepo.findById(id);
	}


	public FlexibleRenewal saveRenewal(FlexibleRenewal renewals) {
		// TODO Auto-generated method stub
		 return flexibleRenewalRepo.save(renewals);
	}


	public List<DailyPremiumRenewalPM> getUnapprovedDailyPremiumRenewalPMData() {
		// TODO Auto-generated method stub
		return dailyPremiumRenewalRepo.findByIsApprovedFalse();
	}


	public Optional<DailyPremiumRenewalPM> approveDDFromDailyPremiumRenewalPMData(Long id) {
		// TODO Auto-generated method stub
		return dailyPremiumRenewalRepo.findById(id);
	}


	public DailyPremiumRenewalPM saveRenewal(DailyPremiumRenewalPM dailyRenewal) {
		// TODO Auto-generated method stub
		return dailyPremiumRenewalRepo.save(dailyRenewal);
	}


	public List<savingAccountFundTransfer> getUnapprovedsavingAccountFundTransferData() {
		// TODO Auto-generated method stub
		return savingAccountFundTransferRepo.findByIsApprovedFalse();
	}

	public Optional<savingAccountFundTransfer> approvesavingAccountFundTransferData(Long id) {
		// TODO Auto-generated method stub
        return savingAccountFundTransferRepo.findById(id);
    }

    public savingAccountFundTransfer saveAccount(savingAccountFundTransfer transfer) {
    	// TODO Auto-generated method stub
        return savingAccountFundTransferRepo.save(transfer);
    }


	public List<TransferShare> getUnapprovedTransferShareData() {
		// TODO Auto-generated method stub
		return transferShareRepo.findByIsApprovedFalse();
	}


	public Optional<TransferShare> approveShareTransactionData(Long id) {
		// TODO Auto-generated method stub
		return transferShareRepo.findById(id);
	}


	public TransferShare saveTransferShare(TransferShare share) {
		// TODO Auto-generated method stub
		return transferShareRepo.save(share);
	}


	public List<partialMaturityPayment> getAllPolicyCodes() {
		// TODO Auto-generated method stub
		return partialMaturitypaymentRepo.findAll();
	}


	public partialMaturityPayment findByPolicyCode(String policyCode) {
		// TODO Auto-generated method stub
		return partialMaturitypaymentRepo.findByPolicyCode(policyCode);
	}


	public Optional<partialMaturityPayment> approveMaturityApplication(Long id) {
		// TODO Auto-generated method stub
		return partialMaturitypaymentRepo.findById(id);
	}


	public partialMaturityPayment saveMaturity(partialMaturityPayment maturity) {
		// TODO Auto-generated method stub
		return partialMaturitypaymentRepo.save(maturity);
	}


	public List<addCustomer> getApprovedCustomers() {
	    return addCustomerRepo.findByIsApprovedTrue();
	}



	public List<AccountTransaction> getInterBranchCashTransfers() {
		return accountTransactionRepo.findByTransactionTypeOrderByIdDesc("INTER_BRANCH_TRANSFER");
	}

	public Optional<AccountTransaction> approveInterBranchCashTransfer(Long id, boolean isApproved) {
		Optional<AccountTransaction> opt = accountTransactionRepo.findById(id);
		if (opt.isPresent()) {
			String newStatus = isApproved ? "APPROVED" : "REJECTED";
			AccountTransaction tx = opt.get();
			tx.setStatus(newStatus);
			accountTransactionRepo.save(tx);

			if (tx.getReferenceNo() != null && !tx.getReferenceNo().trim().isEmpty()) {
				List<AccountTransaction> paired = accountTransactionRepo.findByReferenceNo(tx.getReferenceNo().trim());
				for (AccountTransaction sibling : paired) {
					if (!sibling.getId().equals(tx.getId())) {
						sibling.setStatus(newStatus);
						accountTransactionRepo.save(sibling);
					}
				}
			}
		}
		return opt;
	}

	private boolean isIrregularPayment(LoanPayment p) {
		boolean typeMatch = p.getTypeOfLoan() != null && p.getTypeOfLoan().toUpperCase().contains("IRREGULAR");
		boolean remarksMatch = p.getRemarks() != null && p.getRemarks().toUpperCase().contains("IRREGULAR");
		return typeMatch || remarksMatch;
	}

	private boolean isDisbursementOnly(LoanPayment p) {
		return p.getRemarks() != null && "DISBURSEMENT".equalsIgnoreCase(p.getRemarks().trim())
				&& (p.getNoOfInst() == null || p.getNoOfInst().trim().isEmpty() || "0".equals(p.getNoOfInst().trim()));
	}

	public List<LoanPayment> getRegularEmiPayments() {
		return loanPaymentRepo.findAll().stream()
				.filter(p -> !isIrregularPayment(p) && !isDisbursementOnly(p))
				.sorted(Comparator.comparingLong(LoanPayment::getId).reversed())
				.collect(Collectors.toList());
	}

	public Optional<LoanPayment> approveRegularEmiPayment(Long id, boolean isApproved) {
		Optional<LoanPayment> opt = loanPaymentRepo.findById(id);
		if (opt.isPresent()) {
			LoanPayment p = opt.get();
			p.setPaymentStatus(isApproved ? "APPROVED" : "REJECTED");
			loanPaymentRepo.save(p);
		}
		return opt;
	}

	public List<LoanPayment> getIrregularEmiPayments() {
		return loanPaymentRepo.findAll().stream()
				.filter(p -> isIrregularPayment(p) && !isDisbursementOnly(p))
				.sorted(Comparator.comparingLong(LoanPayment::getId).reversed())
				.collect(Collectors.toList());
	}

	public Optional<LoanPayment> approveIrregularEmiPayment(Long id, boolean isApproved) {
		Optional<LoanPayment> opt = loanPaymentRepo.findById(id);
		if (opt.isPresent()) {
			LoanPayment p = opt.get();
			p.setPaymentStatus(isApproved ? "APPROVED" : "REJECTED");
			loanPaymentRepo.save(p);
		}
		return opt;
	}

	public List<IncomingReceiptEntry> getManualPaymentEntries() {
		return incomingReceiptRepo.findAll();
	}

	public List<Map<String, Object>> getAllManualPaymentEntries() {
		List<Map<String, Object>> combined = new ArrayList<>();
		for (IncomingReceiptEntry e : incomingReceiptRepo.findAll()) {
			combined.add(toManualEntryMap(
					e.getId(), "INCOMING RECEIPT", e.getVoucherID(), e.getDateOfEntry(),
					e.getBranchName(), e.getCreditLedger(), e.getDebitLedger(),
					e.getTransactionAmount(), e.getTransferMode(), e.getBankName(),
					e.getChequeNo(), e.getTransactionRef(), e.getRemarks()));
		}
		for (OutgoingPaymentEntry e : outgoingPaymentRepo.findAll()) {
			combined.add(toManualEntryMap(
					e.getId(), "OUTGOING PAYMENT", e.getVoucherID(), e.getDateOfEntry(),
					e.getBranchName(), e.getCreditLedger(), e.getDebitLedger(),
					e.getTransactionAmount(), e.getTransferMode(), e.getBankName(),
					e.getChequeNo(), e.getTransactionRef(), e.getRemarks()));
		}
		combined.sort((a, b) -> {
			String da = a.get("dateOfEntry") != null ? a.get("dateOfEntry").toString() : "";
			String db = b.get("dateOfEntry") != null ? b.get("dateOfEntry").toString() : "";
			int cmp = db.compareTo(da);
			if (cmp != 0) return cmp;
			return Long.compare(((Number) b.get("id")).longValue(), ((Number) a.get("id")).longValue());
		});
		return combined;
	}

	private Map<String, Object> toManualEntryMap(Long id, String entryType, String voucherID, String dateOfEntry,
			String branchName, String creditLedger, String debitLedger, String transactionAmount,
			String transferMode, String bankName, String chequeNo, String transactionRef, String remarks) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", id);
		m.put("entryType", entryType);
		m.put("voucherID", voucherID);
		m.put("dateOfEntry", dateOfEntry);
		m.put("branchName", branchName);
		m.put("creditLedger", creditLedger);
		m.put("debitLedger", debitLedger);
		m.put("transactionAmount", transactionAmount);
		m.put("transferMode", transferMode);
		m.put("bankName", bankName);
		m.put("chequeNo", chequeNo);
		m.put("transactionRef", transactionRef);
		m.put("remarks", remarks);
		m.put("status", resolveRemarksStatus(remarks));
		return m;
	}

	private String resolveRemarksStatus(String remarks) {
		if (remarks == null) return "PENDING";
		String upper = remarks.toUpperCase();
		if (upper.endsWith("REJECTED") || upper.contains("| REJECTED")) return "REJECTED";
		if (upper.endsWith("APPROVED") || upper.contains("| APPROVED")) return "APPROVED";
		return "PENDING";
	}

	private String applyApprovalStatusToRemarks(String remarks, boolean isApproved) {
		String base = remarks != null ? remarks : "";
		base = base.replaceAll("(?i)\\s*\\|\\s*(APPROVED|REJECTED)\\s*$", "").trim();
		String tag = isApproved ? "APPROVED" : "REJECTED";
		return base.isEmpty() ? tag : (base + " | " + tag);
	}

	public Optional<IncomingReceiptEntry> approveManualPaymentEntry(Long id, boolean isApproved) {
		Optional<IncomingReceiptEntry> opt = incomingReceiptRepo.findById(id);
		if (opt.isPresent()) {
			IncomingReceiptEntry e = opt.get();
			e.setRemarks(applyApprovalStatusToRemarks(e.getRemarks(), isApproved));
			incomingReceiptRepo.save(e);
		}
		return opt;
	}

	public Optional<Map<String, Object>> approveManualPaymentEntryByType(Long id, boolean isApproved, String entryType) {
		boolean isOutgoing = entryType != null && entryType.toUpperCase().contains("OUTGOING");
		if (isOutgoing) {
			Optional<OutgoingPaymentEntry> opt = outgoingPaymentRepo.findById(id);
			if (!opt.isPresent()) return Optional.empty();
			OutgoingPaymentEntry e = opt.get();
			e.setRemarks(applyApprovalStatusToRemarks(e.getRemarks(), isApproved));
			OutgoingPaymentEntry saved = outgoingPaymentRepo.save(e);
			return Optional.of(toManualEntryMap(
					saved.getId(), "OUTGOING PAYMENT", saved.getVoucherID(), saved.getDateOfEntry(),
					saved.getBranchName(), saved.getCreditLedger(), saved.getDebitLedger(),
					saved.getTransactionAmount(), saved.getTransferMode(), saved.getBankName(),
					saved.getChequeNo(), saved.getTransactionRef(), saved.getRemarks()));
		}
		Optional<IncomingReceiptEntry> opt = incomingReceiptRepo.findById(id);
		if (!opt.isPresent()) return Optional.empty();
		IncomingReceiptEntry e = opt.get();
		e.setRemarks(applyApprovalStatusToRemarks(e.getRemarks(), isApproved));
		IncomingReceiptEntry saved = incomingReceiptRepo.save(e);
		return Optional.of(toManualEntryMap(
				saved.getId(), "INCOMING RECEIPT", saved.getVoucherID(), saved.getDateOfEntry(),
				saved.getBranchName(), saved.getCreditLedger(), saved.getDebitLedger(),
				saved.getTransactionAmount(), saved.getTransferMode(), saved.getBankName(),
				saved.getChequeNo(), saved.getTransactionRef(), saved.getRemarks()));
	}

	public List<Map<String, Object>> getAllMaturityRequests() {
		List<Map<String, Object>> list = new ArrayList<>();
		for (partialMaturityPayment p : partialMaturitypaymentRepo.findAll()) {
			list.add(toPartialMaturityMap(p));
		}
		for (FullMaturity f : fullMaturityRepo.findAll()) {
			list.add(toFullMaturityMap(f));
		}
		return list;
	}

	public Map<String, Object> getMaturityRequestDetails(String policyCode, String maturityType) {
		if (policyCode == null || policyCode.trim().isEmpty()) return null;
		String code = policyCode.trim();
		if (maturityType == null || maturityType.toUpperCase().contains("PARTIAL")) {
			partialMaturityPayment p = partialMaturitypaymentRepo.findByPolicyCode(code);
			if (p != null) return toPartialMaturityMap(p);
		}
		List<FullMaturity> fullList = fullMaturityRepo.findByPolicyCodeIgnoreCase(code);
		if (fullList != null && !fullList.isEmpty()) {
			return toFullMaturityMap(fullList.get(fullList.size() - 1));
		}
		if (maturityType != null && maturityType.toUpperCase().contains("FULL")) {
			partialMaturityPayment p = partialMaturitypaymentRepo.findByPolicyCode(code);
			if (p != null) return toPartialMaturityMap(p);
		}
		return null;
	}

	public Optional<Map<String, Object>> approveMaturityRequest(Long id, boolean approveStatus, String maturityType,
			String deduction, String netPayable, String approveBranch, String approveDate, String approveComments) {
		if (maturityType != null && maturityType.toUpperCase().contains("FULL")) {
			Optional<FullMaturity> opt = fullMaturityRepo.findById(id);
			if (!opt.isPresent()) return Optional.empty();
			FullMaturity f = opt.get();
			f.setApproveStatus(approveStatus);
			if (deduction != null && !deduction.trim().isEmpty()) f.setDeduction(deduction.trim());
			if (netPayable != null && !netPayable.trim().isEmpty()) f.setNetPayable(netPayable.trim());
			if (approveBranch != null && !approveBranch.trim().isEmpty()) f.setApproveBranch(approveBranch.trim().toUpperCase());
			if (approveDate != null && !approveDate.trim().isEmpty()) f.setPaymentDate(approveDate.trim());
			if (approveComments != null && !approveComments.trim().isEmpty()) f.setPayComment(approveComments.trim().toUpperCase());
			return Optional.of(toFullMaturityMap(fullMaturityRepo.save(f)));
		}
		Optional<partialMaturityPayment> opt = partialMaturitypaymentRepo.findById(id);
		if (!opt.isPresent()) return Optional.empty();
		partialMaturityPayment p = opt.get();
		p.setApproveStatus(approveStatus);
		if (deduction != null && !deduction.trim().isEmpty()) p.setDeduction(deduction.trim());
		if (netPayable != null && !netPayable.trim().isEmpty()) p.setNetPayable(netPayable.trim());
		if (approveBranch != null && !approveBranch.trim().isEmpty()) p.setApproveBranch(approveBranch.trim().toUpperCase());
		if (approveDate != null && !approveDate.trim().isEmpty()) {
			try { p.setClosingDate(LocalDate.parse(approveDate.trim())); } catch (Exception ignored) {}
		}
		if (approveComments != null && !approveComments.trim().isEmpty()) p.setComment(approveComments.trim().toUpperCase());
		return Optional.of(toPartialMaturityMap(partialMaturitypaymentRepo.save(p)));
	}

	private Map<String, Object> toPartialMaturityMap(partialMaturityPayment p) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", p.getId());
		m.put("maturityType", "PARTIAL MATURITY");
		m.put("policyCode", p.getPolicyCode());
		m.put("planCode", p.getPlanCode());
		m.put("customerName", p.getCustomerName());
		m.put("policyName", p.getPolicyName());
		m.put("duration", p.getDuration());
		m.put("policyAmount", p.getPolicyAmount());
		m.put("maturityAmount", p.getMaturityAmount());
		m.put("maturityDate", p.getMaturityDate());
		m.put("sysPayable", p.getSysPayable());
		m.put("deduction", p.getDeduction());
		m.put("netPayable", p.getNetPayable());
		m.put("approveBranch", p.getApproveBranch());
		m.put("approveStatus", p.isApproveStatus());
		m.put("teamMemberName", p.getTeamMemberName());
		m.put("depositAmount", p.getDepositAmount());
		m.put("dueAmount", p.getDueAmount());
		m.put("closingDate", p.getClosingDate() != null ? p.getClosingDate().toString() : null);
		m.put("comment", p.getComment());
		return m;
	}

	private Map<String, Object> toFullMaturityMap(FullMaturity f) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", f.getId());
		m.put("maturityType", "FULL MATURITY");
		m.put("policyCode", f.getPolicyCode());
		m.put("planCode", f.getPlanCode());
		m.put("customerName", f.getCustomerName());
		m.put("policyName", f.getPolicyName());
		m.put("duration", f.getDuration());
		m.put("policyAmount", f.getPolicyAmount());
		m.put("maturityAmount", f.getMaturityAmount());
		m.put("maturityDate", f.getMaturityDate());
		m.put("sysPayable", f.getSysPayable());
		m.put("deduction", f.getDeduction());
		m.put("netPayable", f.getNetPayable());
		m.put("approveBranch", f.getApproveBranch());
		m.put("branchName", f.getBranchName());
		m.put("modeofPayment", f.getModeofPayment());
		m.put("approveStatus", f.isApproveStatus());
		m.put("teamMemberName", f.getTeamMemberName());
		m.put("depositAmount", f.getDepositAmount());
		m.put("dueAmount", f.getDueAmount());
		m.put("paymentDate", f.getPaymentDate());
		m.put("payComment", f.getPayComment());
		m.put("amount", f.getAmount());
		return m;
	}
}