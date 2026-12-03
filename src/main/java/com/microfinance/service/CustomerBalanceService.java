package com.microfinance.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.microfinance.model.CreateSavingsAccount;
import com.microfinance.model.addCustomer;
import com.microfinance.repository.CreateSavingAccountRepo;
import com.microfinance.repository.CustomerRepo;

@Service
public class CustomerBalanceService {

	@Autowired
	private CustomerRepo customerRepo;

	@Autowired
	private CreateSavingAccountRepo createSavingAccountRepo;

	/**
	 * Find customer by account number, member code, linked savings account, or customer ID.
	 */
	public Optional<addCustomer> findCustomerByIdentifier(String identifier) {
		if (identifier == null || identifier.trim().isEmpty()) {
			return Optional.empty();
		}
		String clean = identifier.trim();

		// 1. By account number
		List<addCustomer> custs = customerRepo.findByAccountNumberIgnoreCase(clean);
		if (custs != null && !custs.isEmpty()) {
			return Optional.of(custs.get(0));
		}

		// 2. By member code
		custs = customerRepo.findByMemberCodeIgnoreCase(clean);
		if (custs != null && !custs.isEmpty()) {
			return Optional.of(custs.get(0));
		}

		// 3. By savings account account number -> selectByCustomer (memberCode)
		Optional<CreateSavingsAccount> savOpt = createSavingAccountRepo.findByAccountNumber(clean);
		if (!savOpt.isPresent()) {
			List<CreateSavingsAccount> savList = createSavingAccountRepo.findByAccountNumberIgnoreCase(clean);
			if (savList != null && !savList.isEmpty()) {
				savOpt = Optional.of(savList.get(0));
			}
		}
		if (savOpt.isPresent()) {
			String memCode = savOpt.get().getSelectByCustomer();
			if (memCode != null && !memCode.trim().isEmpty()) {
				custs = customerRepo.findByMemberCodeIgnoreCase(memCode.trim());
				if (custs != null && !custs.isEmpty()) {
					return Optional.of(custs.get(0));
				}
			}
		}

		// 4. By numeric ID
		if (clean.matches("\\d+")) {
			try {
				Long id = Long.parseLong(clean);
				Optional<addCustomer> custOpt = customerRepo.findById(id);
				if (custOpt.isPresent()) {
					return custOpt;
				}
			} catch (Exception ignored) {
			}
		}

		return Optional.empty();
	}

	/**
	 * Updates customer balance by adding credit and subtracting debit.
	 */
	@Transactional
	public synchronized Double updateBalance(String identifier, Double credit, Double debit, String narration) {
		if (identifier == null || identifier.trim().isEmpty()) {
			return null;
		}
		Optional<addCustomer> opt = findCustomerByIdentifier(identifier);
		if (!opt.isPresent()) {
			return null;
		}
		addCustomer customer = opt.get();
		double currentBal = customer.getCustomerbalance() != null ? customer.getCustomerbalance() : 0.0;
		double cr = credit != null ? credit : 0.0;
		double dr = debit != null ? debit : 0.0;
		double newBal = currentBal + cr - dr;

		// Synchronize linked savings account if any & recalculate multi-account sum if applicable
		Double syncedBal = syncSavingsAccountBalance(customer, identifier.trim(), newBal, cr, dr, false);
		customer.setCustomerbalance(syncedBal);
		customerRepo.save(customer);

		return syncedBal;
	}

	/**
	 * Explicitly sets the customer balance to the given amount.
	 */
	@Transactional
	public synchronized Double setBalance(String identifier, Double newBalance, String narration) {
		if (identifier == null || identifier.trim().isEmpty() || newBalance == null) {
			return null;
		}
		Optional<addCustomer> opt = findCustomerByIdentifier(identifier);
		if (!opt.isPresent()) {
			return null;
		}
		addCustomer customer = opt.get();

		// Synchronize linked savings account if any & compute total across accounts if customer has multiple
		Double totalBal = syncSavingsAccountBalance(customer, identifier.trim(), newBalance, 0.0, 0.0, true);
		customer.setCustomerbalance(totalBal);
		customerRepo.save(customer);

		return totalBal;
	}

	/**
	 * Synchronize customer balance directly from an already-updated CreateSavingsAccount.
	 */
	@Transactional
	public synchronized Double syncCustomerFromSavingsAccount(CreateSavingsAccount acc) {
		if (acc == null) {
			return null;
		}
		double bal = 0.0;
		try {
			if (acc.getBalance() != null && !acc.getBalance().trim().isEmpty()) {
				bal = Double.parseDouble(acc.getBalance().trim());
			}
		} catch (Exception ignored) {
		}
		String identifier = (acc.getAccountNumber() != null && !acc.getAccountNumber().trim().isEmpty())
				? acc.getAccountNumber().trim()
				: acc.getSelectByCustomer();
		return setBalance(identifier, bal, "SYNC FROM SAVINGS ACCOUNT");
	}

	/**
	 * Get the current customer balance.
	 */
	public Double getCustomerBalance(String identifier) {
		Optional<addCustomer> opt = findCustomerByIdentifier(identifier);
		return opt.map(c -> c.getCustomerbalance() != null ? c.getCustomerbalance() : 0.0).orElse(0.0);
	}

	/**
	 * Synchronize linked CreateSavingsAccount balance to keep both in complete alignment.
	 * If a customer holds multiple accounts (e.g., Saving + Current), updates only the transacted
	 * account and returns the sum across all their accounts for addCustomer.customerbalance.
	 */
	private Double syncSavingsAccountBalance(addCustomer customer, String transactedIdentifier, double targetBal,
			double credit, double debit, boolean isSetMode) {
		try {
			String memCode = customer.getMemberCode();
			String custAccNum = customer.getAccountNumber();

			List<CreateSavingsAccount> linkedAccounts = new java.util.ArrayList<>();
			if (memCode != null && !memCode.trim().isEmpty()) {
				List<CreateSavingsAccount> byMem = createSavingAccountRepo.findBySelectByCustomer(memCode.trim());
				if (byMem == null || byMem.isEmpty()) {
					byMem = createSavingAccountRepo.findBySelectByCustomerIgnoreCase(memCode.trim());
				}
				if (byMem != null) {
					linkedAccounts.addAll(byMem);
				}
			}
			if (custAccNum != null && !custAccNum.trim().isEmpty()) {
				CreateSavingsAccount primary = createSavingAccountRepo.findByAccountNumber(custAccNum.trim()).orElse(null);
				if (primary == null) {
					List<CreateSavingsAccount> saList = createSavingAccountRepo.findByAccountNumberIgnoreCase(custAccNum.trim());
					if (saList != null && !saList.isEmpty()) {
						primary = saList.get(0);
					}
				}
				if (primary != null) {
					boolean alreadyPresent = false;
					for (CreateSavingsAccount a : linkedAccounts) {
						if (a.getId() != null && a.getId().equals(primary.getId())) {
							alreadyPresent = true;
							break;
						}
					}
					if (!alreadyPresent) {
						linkedAccounts.add(primary);
					}
				}
			}

			if (linkedAccounts.isEmpty()) {
				return targetBal;
			}

			CreateSavingsAccount targetAcc = null;
			for (CreateSavingsAccount a : linkedAccounts) {
				if (a.getAccountNumber() != null && a.getAccountNumber().trim().equalsIgnoreCase(transactedIdentifier)) {
					targetAcc = a;
					break;
				}
			}
			if (targetAcc == null) {
				targetAcc = linkedAccounts.get(0);
			}

			double newAccBal = targetBal;
			if (!isSetMode) {
				double existingAccBal = 0.0;
				try {
					if (targetAcc.getBalance() != null && !targetAcc.getBalance().trim().isEmpty()) {
						existingAccBal = Double.parseDouble(targetAcc.getBalance().trim());
					}
				} catch (Exception ignored) {
				}
				newAccBal = existingAccBal + credit - debit;
			}

			String formatted = String.format(Locale.US, "%.2f", newAccBal);
			if (!formatted.equals(targetAcc.getBalance())) {
				targetAcc.setBalance(formatted);
				createSavingAccountRepo.save(targetAcc);
			}

			if (linkedAccounts.size() == 1) {
				return newAccBal;
			}

			// Multiple accounts for same customer: return sum across all linked accounts
			double sum = 0.0;
			for (CreateSavingsAccount a : linkedAccounts) {
				try {
					if (a.getBalance() != null && !a.getBalance().trim().isEmpty()) {
						sum += Double.parseDouble(a.getBalance().trim());
					}
				} catch (Exception ignored) {
				}
			}
			return sum;
		} catch (Exception e) {
			System.err.println("Warning: could not sync savings account balance: " + e.getMessage());
			return targetBal;
		}
	}

	/**
	 * One-time startup sync ensuring all existing customers have non-null customerbalance.
	 */
	@PostConstruct
	public void initExistingCustomerBalances() {
		try {
			List<addCustomer> customers = customerRepo.findAll();
			for (addCustomer c : customers) {
				boolean changed = false;
				if (c.getOpeningBalance() == null) {
					c.setOpeningBalance(0.0);
					changed = true;
				}
				if (c.getCustomerbalance() == null) {
					double bal = 0.0;
					// 1. Try from linked savings account
					if (c.getAccountNumber() != null && !c.getAccountNumber().trim().isEmpty()) {
						Optional<CreateSavingsAccount> sa = createSavingAccountRepo.findByAccountNumber(c.getAccountNumber().trim());
						if (sa.isPresent() && sa.get().getBalance() != null) {
							try {
								bal = Double.parseDouble(sa.get().getBalance().trim());
							} catch (Exception ignored) {
							}
						}
					}
					if (bal == 0.0 && c.getMemberCode() != null && !c.getMemberCode().trim().isEmpty()) {
						List<CreateSavingsAccount> saList = createSavingAccountRepo.findBySelectByCustomer(c.getMemberCode().trim());
						if (saList != null && !saList.isEmpty() && saList.get(0).getBalance() != null) {
							try {
								bal = Double.parseDouble(saList.get(0).getBalance().trim());
							} catch (Exception ignored) {
							}
						}
					}
					// 2. Try from memberFees
					if (bal == 0.0 && c.getMemberFees() != null && !c.getMemberFees().trim().isEmpty()) {
						try {
							bal = Double.parseDouble(c.getMemberFees().trim());
						} catch (Exception ignored) {
						}
					}
					c.setCustomerbalance(bal);
					changed = true;
				}
				if (changed) {
					customerRepo.save(c);
				}
			}
		} catch (Exception e) {
			System.err.println("Note: Customer balance initial migration: " + e.getMessage());
		}
	}
}
