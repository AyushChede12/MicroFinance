package com.microfinance.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.microfinance.model.BankModule;
import com.microfinance.model.BankTransaction;
import com.microfinance.model.BranchModule;
import com.microfinance.repository.BankModuleRepo;
import com.microfinance.repository.BankTransactionRepo;
import com.microfinance.repository.BranchModuleRepo;

@Service
public class BankTransactionService {

	private final BankTransactionRepo bankTransactionRepo;
	private final BankModuleRepo bankModuleRepo;
	private final BranchModuleRepo branchModuleRepo;

	public BankTransactionService(BankTransactionRepo bankTransactionRepository, BankModuleRepo bankModuleRepository,
			BranchModuleRepo branchModuleRepository) {

		this.bankTransactionRepo = bankTransactionRepository;
		this.bankModuleRepo = bankModuleRepository;
		this.branchModuleRepo = branchModuleRepository;
	}

	@Transactional
	public BankTransaction saveTransaction(Long bankId, Long branchId, BankTransaction transaction) {

		// 1. Validate bank
		BankModule bank = bankModuleRepo.findById(bankId)
				.orElseThrow(() -> new RuntimeException("BANK NOT FOUND: " + bankId));

		// 2. Validate branch
		BranchModule branch = branchModuleRepo.findById(branchId)
				.orElseThrow(() -> new RuntimeException("BRANCH NOT FOUND: " + branchId));

		// Auto connect branch and bank if not linked
		if (branch.getBank() == null) {
			branch.setBank(bank);
			branchModuleRepo.save(branch);
		} else if (!branch.getBank().getId().equals(bankId)) {
			// Connect branch to this bank according to bank accounts
			branch.setBank(bank);
			branchModuleRepo.save(branch);
		}

		// 3. Validate credit and debit
		BigDecimal credit = transaction.getCredit() == null ? BigDecimal.ZERO
				: BigDecimal.valueOf(transaction.getCredit());

		BigDecimal debit = transaction.getDebit() == null ? BigDecimal.ZERO
				: BigDecimal.valueOf(transaction.getDebit());

		if (credit.signum() < 0 || debit.signum() < 0) {
			throw new RuntimeException("CREDIT AND DEBIT CANNOT BE NEGATIVE");
		}

		if ((credit.signum() > 0 && debit.signum() > 0) || (credit.signum() == 0 && debit.signum() == 0)) {
			throw new RuntimeException("ENTER EITHER CREDIT OR DEBIT AMOUNT");
		}

		// 4. Get latest transaction balance
		List<BankTransaction> transactions = bankTransactionRepo.findByBank_IdOrderByIdDesc(bankId);

		BigDecimal previousBalance;

		if (transactions.isEmpty()) {
			String openingBalance = bank.getOpeningBalance();

			previousBalance = openingBalance == null || openingBalance.trim().isEmpty() ? BigDecimal.ZERO
					: new BigDecimal(openingBalance.trim());
		} else {
			Double lastBalance = transactions.get(0).getBalance();

			previousBalance = lastBalance == null ? BigDecimal.ZERO : BigDecimal.valueOf(lastBalance);
		}

		// 5. Calculate new balance
		BigDecimal newBalance = previousBalance.add(credit).subtract(debit);

		if (newBalance.signum() < 0) {
			throw new RuntimeException("INSUFFICIENT BANK BALANCE");
		}

		// 6. Set relationships and transaction details
		transaction.setBank(bank);
		transaction.setBranch(branch);
		transaction.setAccountNumber(bank.getAccountNo());
		transaction.setBalance(newBalance.doubleValue());

		// 7. Save transaction
		return bankTransactionRepo.save(transaction);
	}

	@Transactional(readOnly = true)
	public List<BankTransaction> getTransactionsByBank(Long bankId, String fromDate, String toDate) {
		List<BankTransaction> list = bankTransactionRepo.findByBank_IdOrderByIdDesc(bankId);
		if (list == null || list.isEmpty()) {
			return java.util.Collections.emptyList();
		}
		if ((fromDate == null || fromDate.trim().isEmpty()) && (toDate == null || toDate.trim().isEmpty())) {
			return list;
		}
		return list.stream().filter(tx -> {
			String d = tx.getDate();
			if (d == null || d.trim().isEmpty()) {
				return true;
			}
			boolean afterFrom = true;
			boolean beforeTo = true;
			if (fromDate != null && !fromDate.trim().isEmpty()) {
				afterFrom = d.compareTo(fromDate.trim()) >= 0;
			}
			if (toDate != null && !toDate.trim().isEmpty()) {
				beforeTo = d.compareTo(toDate.trim()) <= 0;
			}
			return afterFrom && beforeTo;
		}).collect(java.util.stream.Collectors.toList());
	}
}
