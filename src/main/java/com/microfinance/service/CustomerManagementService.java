package com.microfinance.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.nio.file.Path;
import java.nio.file.Files;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.microfinance.dto.ApiResponse;
import com.microfinance.dto.CustomerDto;
import com.microfinance.model.CreateSavingsAccount;
import com.microfinance.model.addCustomer;
import com.microfinance.model.addCustomerKYC;
import com.microfinance.model.BranchModule;
import com.microfinance.repository.AddCustomerKycRepo;
import com.microfinance.repository.CustomerRepo;
import com.microfinance.repository.CreateSavingAccountRepo;
import com.microfinance.repository.BranchModuleRepo;
import org.springframework.util.StringUtils;
import java.util.Optional;
import java.util.ArrayList;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

@Service
public class CustomerManagementService {

	@Autowired
	CustomerRepo customerRepo;

	@Autowired
	AddCustomerKycRepo addCustomerKycRepo;

	@Autowired
	CreateSavingAccountRepo createSavingAccountRepo;

	@Autowired
	BranchModuleRepo branchModuleRepo;

	@Autowired
	@org.springframework.context.annotation.Lazy
	private CustomerSavingsService customerSavingsService;

	@Autowired
	private com.microfinance.repository.SavingAccountActivityRepo savingAccountActivityRepo;

	@Autowired(required = false)
	private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

	@Value("${upload.directory}")
	private String uploadDirectory;

	@javax.annotation.PostConstruct
	public void ensureAddCustomerSchema() {
		if (jdbcTemplate == null) {
			return;
		}
		try {
			List<java.util.Map<String, Object>> cols = jdbcTemplate.queryForList(
					"SHOW COLUMNS FROM add_customer WHERE Field IN ('id','account_number','nominee_name','customer_balance','customer_age','contact_no')");
			List<String> alterClauses = new ArrayList<>();
			for (java.util.Map<String, Object> col : cols) {
				String field = col.get("Field") != null ? col.get("Field").toString().toLowerCase() : "";
				String type = col.get("Type") != null ? col.get("Type").toString().toLowerCase() : "";
				String extra = col.get("Extra") != null ? col.get("Extra").toString().toLowerCase() : "";
				String key = col.get("Key") != null ? col.get("Key").toString().toUpperCase() : "";
				if ("id".equals(field) && (!extra.contains("auto_increment") || !"PRI".equals(key))) {
					alterClauses.add("MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY");
				} else if ("account_number".equals(field) && !type.contains("varchar")) {
					alterClauses.add("MODIFY COLUMN account_number VARCHAR(50) NULL");
				} else if ("nominee_name".equals(field) && !type.contains("varchar") && !type.contains("text")) {
					alterClauses.add("MODIFY COLUMN nominee_name VARCHAR(100) NULL");
				} else if ("customer_balance".equals(field) && !type.contains("double") && !type.contains("decimal")) {
					alterClauses.add("MODIFY COLUMN customer_balance DOUBLE NULL DEFAULT 0.0");
				} else if ("customer_age".equals(field) && !type.contains("varchar")) {
					alterClauses.add("MODIFY COLUMN customer_age VARCHAR(10) NULL");
				} else if ("contact_no".equals(field) && !type.contains("varchar")) {
					alterClauses.add("MODIFY COLUMN contact_no VARCHAR(20) NULL");
				}
			}
			if (!alterClauses.isEmpty()) {
				jdbcTemplate.execute("ALTER TABLE add_customer " + String.join(", ", alterClauses));
				System.out.println("Repaired add_customer schema columns: " + alterClauses);
			}
		} catch (Exception ex) {
			System.err.println("Note: could not verify add_customer schema: " + ex.getMessage());
		}
	}

	public synchronized String generateNextMemberCode() {
		long maxId = customerRepo.getMaxId();
		long nextNum = maxId + 1;
		String candidate = String.format("M%05d", nextNum);
		while (customerRepo.existsByMemberCode(candidate) || customerRepo.existsByMemberCode("M0000" + nextNum)) {
			nextNum++;
			candidate = String.format("M%05d", nextNum);
		}
		return candidate;
	}

	public synchronized String generateNextAccountNumber() {
		long maxCustId = customerRepo.getMaxId();
		long maxSavingId = createSavingAccountRepo.getMaxId();
		long nextNum = Math.max(maxCustId, maxSavingId) + 1;
		String candidate;
		do {
			candidate = String.format("2025%08d", nextNum);
			nextNum++;
		} while (customerRepo.existsByAccountNumber(candidate) || createSavingAccountRepo.findByAccountNumber(candidate).isPresent());
		return candidate;
	}

	public ApiResponse<addCustomer> saveOrUpdateCustomer(CustomerDto clientMasterDto, MultipartFile customerPhoto,
			MultipartFile customerSignature, MultipartFile customerDriving, MultipartFile customerVoter,
			MultipartFile nomineAadhar, MultipartFile nomineSignature, MultipartFile newlyAddedImage) {
		addCustomer addcustomer = new addCustomer();
		boolean isNew = true;

// Update path
		if (clientMasterDto.getId() != null) {
			addcustomer = customerRepo.findById(clientMasterDto.getId()).orElse(new addCustomer());
			isNew = false;
		}

		if (isNew) {
			String memberCode = clientMasterDto.getMemberCode();
			if (memberCode == null || memberCode.trim().isEmpty() || customerRepo.existsByMemberCode(memberCode.trim().toUpperCase())) {
				memberCode = generateNextMemberCode();
			}
			addcustomer.setMemberCode(memberCode.trim().toUpperCase());

			String accountNumber = clientMasterDto.getAccountNumber();
			if (accountNumber == null || accountNumber.trim().isEmpty() || customerRepo.existsByAccountNumber(accountNumber.trim().toUpperCase())) {
				accountNumber = generateNextAccountNumber();
			}
			addcustomer.setAccountNumber(accountNumber.trim().toUpperCase());
		} else {
			// Updating existing customer: preserve memberCode and accountNumber
			if (addcustomer.getMemberCode() != null && !addcustomer.getMemberCode().trim().isEmpty()) {
				// Keep existing memberCode
			} else if (clientMasterDto.getMemberCode() != null && !clientMasterDto.getMemberCode().trim().isEmpty()) {
				addcustomer.setMemberCode(clientMasterDto.getMemberCode().trim().toUpperCase());
			} else {
				addcustomer.setMemberCode(generateNextMemberCode());
			}

			if (addcustomer.getAccountNumber() != null && !addcustomer.getAccountNumber().trim().isEmpty()) {
				// Keep existing accountNumber
			} else if (clientMasterDto.getAccountNumber() != null && !clientMasterDto.getAccountNumber().trim().isEmpty()) {
				addcustomer.setAccountNumber(clientMasterDto.getAccountNumber().trim().toUpperCase());
			} else {
				addcustomer.setAccountNumber(generateNextAccountNumber());
			}
		}

// Mapping fields
// You already did this correctly
		addcustomer.setAuthenticateFor(clientMasterDto.getAuthenticateFor());
		addcustomer.setSignupDate(clientMasterDto.getSignupDate());
		addcustomer.setMajor(clientMasterDto.getMajor());
		addcustomer.setCustomerName(clientMasterDto.getCustomerName());
		addcustomer.setGuardianName(clientMasterDto.getGuardianName());
		addcustomer.setRelationToApplicant(clientMasterDto.getRelationToApplicant());
		addcustomer.setCustomerGender(clientMasterDto.getCustomerGender());
		addcustomer.setDob(clientMasterDto.getDob());
		addcustomer.setCustomerAge(clientMasterDto.getCustomerAge());
		addcustomer.setRelationshipStatus(clientMasterDto.getRelationshipStatus());
		addcustomer.setCustomerAddress(clientMasterDto.getCustomerAddress());
		addcustomer.setDistrict(clientMasterDto.getDistrict());
		addcustomer.setState(clientMasterDto.getState());
		addcustomer.setBranchName(clientMasterDto.getBranchName());
		addcustomer.setPinCode(clientMasterDto.getPinCode());
		addcustomer.setAadharNo(clientMasterDto.getAadharNo());
		addcustomer.setPanNo(clientMasterDto.getPanNo());
		addcustomer.setVoterNo(clientMasterDto.getVoterNo());
		addcustomer.setContactNo(clientMasterDto.getContactNo());
		addcustomer.setMinor(clientMasterDto.getMinor());
		addcustomer.setEmailId(clientMasterDto.getEmailId());
		addcustomer.setProfession(clientMasterDto.getProfession());
		addcustomer.setAcademicBackground(clientMasterDto.getAcademicBackground());
		addcustomer.setReferralCode(clientMasterDto.getReferralCode());
		addcustomer.setReferralName(clientMasterDto.getReferralName());
		addcustomer.setDrivingLicenceNo(clientMasterDto.getDrivingLicenceNo());
		addcustomer.setShareAmount(clientMasterDto.getShareAmount());
		addcustomer.setNoOfShare(clientMasterDto.getNoOfShare());
		addcustomer.setLightBill(clientMasterDto.getLightBill());
		addcustomer.setTaxBill(clientMasterDto.getTaxBill());
		addcustomer.setAccountType(clientMasterDto.getAccountType());
		addcustomer.setAccountStatus("ACTIVE");
		addcustomer.setFirstName(clientMasterDto.getFirstName());
		addcustomer.setMiddleName(clientMasterDto.getMiddleName());
		addcustomer.setLastName(clientMasterDto.getLastName());
		addcustomer.setGuardianAccountNo(clientMasterDto.getGuardianAccountNo());
		addcustomer.setCategory(clientMasterDto.getCategory());
		addcustomer.setCaste(clientMasterDto.getCaste());
		addcustomer.setShareValue(clientMasterDto.getShareValue());

// Nominee Details
		addcustomer.setNomineeName(clientMasterDto.getNomineeName());
		addcustomer.setNomineeRelationToApplicant(clientMasterDto.getNomineeRelationToApplicant());
		addcustomer.setNomineeAddress(clientMasterDto.getNomineeAddress());
		addcustomer.setNomineeKycNo(clientMasterDto.getNomineeKycNo());
		addcustomer.setNomineeMobileNo(clientMasterDto.getNomineeMobileNo());
		addcustomer.setNomineeAge(clientMasterDto.getNomineeAge());
		addcustomer.setNomineePanNo(clientMasterDto.getNomineePanNo());
		addcustomer.setNomineeKycType(clientMasterDto.getNomineeKycType());
		addcustomer.setNomineeDOB(clientMasterDto.getNomineeDOB());

// Payment details
		addcustomer.setMemberFees(clientMasterDto.getMemberFees());
		addcustomer.setBuildingFund(clientMasterDto.getBuildingFund());
		addcustomer.setAdminCharge(clientMasterDto.getAdminCharge());
		addcustomer.setDocumentCharge(clientMasterDto.getDocumentCharge());
		addcustomer.setEntryFee(clientMasterDto.getEntryFee());
		addcustomer.setOtherCharge(clientMasterDto.getOtherCharge());
		addcustomer.setChequeNo(clientMasterDto.getChequeNo());
		addcustomer.setChequeDate(clientMasterDto.getChequeDate());
		addcustomer.setDepositAcNo(clientMasterDto.getDepositAcNo());
		addcustomer.setReferenceNo(clientMasterDto.getReferenceNo());
		addcustomer.setRemarks(clientMasterDto.getRemarks());
		addcustomer.setPaymentBy(clientMasterDto.getPaymentBy());

		// Customer Opening Balance & Charges -> Total CustomerBalance
		double openingBalance = 0.0;
		if (clientMasterDto.getOpeningBalance() != null) {
			openingBalance = clientMasterDto.getOpeningBalance();
		} else if (!isNew && addcustomer.getOpeningBalance() != null) {
			openingBalance = addcustomer.getOpeningBalance();
		} else if (isNew && clientMasterDto.getCustomerbalance() != null) {
			openingBalance = clientMasterDto.getCustomerbalance();
		}
		addcustomer.setOpeningBalance(openingBalance);

		double totalCharges = parseDoubleSafe(clientMasterDto.getMemberFees())
				+ parseDoubleSafe(clientMasterDto.getBuildingFund())
				+ parseDoubleSafe(clientMasterDto.getAdminCharge())
				+ parseDoubleSafe(clientMasterDto.getDocumentCharge())
				+ parseDoubleSafe(clientMasterDto.getEntryFee())
				+ parseDoubleSafe(clientMasterDto.getOtherCharge());

		double totalCustomerBalance = openingBalance + totalCharges;
		if (isNew) {
			addcustomer.setCustomerbalance(totalCustomerBalance);
		} else {
			if (addcustomer.getCustomerbalance() == null) {
				addcustomer.setCustomerbalance(totalCustomerBalance);
			} else if (clientMasterDto.getCustomerbalance() != null) {
				addcustomer.setCustomerbalance(clientMasterDto.getCustomerbalance());
			}
		}

		if (addcustomer.getCustomerName() == null || addcustomer.getCustomerName().trim().isEmpty()) {
			StringBuilder nameSb = new StringBuilder();
			if (addcustomer.getFirstName() != null && !addcustomer.getFirstName().trim().isEmpty()) {
				nameSb.append(addcustomer.getFirstName().trim());
			}
			if (addcustomer.getMiddleName() != null && !addcustomer.getMiddleName().trim().isEmpty()) {
				if (nameSb.length() > 0) nameSb.append(" ");
				nameSb.append(addcustomer.getMiddleName().trim());
			}
			if (addcustomer.getLastName() != null && !addcustomer.getLastName().trim().isEmpty()) {
				if (nameSb.length() > 0) nameSb.append(" ");
				nameSb.append(addcustomer.getLastName().trim());
			}
			if (nameSb.length() > 0) {
				addcustomer.setCustomerName(nameSb.toString().toUpperCase());
			}
		}

// Additional
		addcustomer.setMobileBanking(clientMasterDto.getMobileBanking());
		addcustomer.setMemberBanking(clientMasterDto.getMemberBanking());
		addcustomer.setSmsSend(clientMasterDto.getSmsSend());
		addcustomer.setMemberStatus(clientMasterDto.getMemberStatus());
		addcustomer.setNetBanking(clientMasterDto.getNetBanking());

// Handle File Uploads
		try {
			if (customerPhoto != null && !customerPhoto.isEmpty()) {
				String photoFileName = saveFile(customerPhoto);
				addcustomer.setCustomerPhoto(photoFileName);
			}

			if (customerSignature != null && !customerSignature.isEmpty()) {
				String signFileName = saveFile(customerSignature);
				addcustomer.setCustomerSignature(signFileName);
			}

			if (customerVoter != null && !customerVoter.isEmpty()) {
				String voterFileName = saveFile(customerVoter);
				addcustomer.setCustomerVoter(voterFileName);
			}

			if (customerDriving != null && !customerDriving.isEmpty()) {
				String drivingFileName = saveFile(customerDriving);
				addcustomer.setCustomerDriving(drivingFileName);
			}

			if (nomineAadhar != null && !nomineAadhar.isEmpty()) {
				String nomineAadharFileName = saveFile(nomineAadhar);
				addcustomer.setNomineAadhar(nomineAadharFileName);
			}

			if (nomineSignature != null && !nomineSignature.isEmpty()) {
				String nomineSignatureFileName = saveFile(nomineSignature);
				addcustomer.setNomineSignature(nomineSignatureFileName);
				;
			}

			if (newlyAddedImage != null && !newlyAddedImage.isEmpty()) {
				String newlyAddedImageFileName = saveFile(newlyAddedImage);
				addcustomer.setNewlyAddedImage(newlyAddedImageFileName);
			}
		} catch (IOException e) {
			return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "FILE UPLOAD FAILED: " + e.getMessage());
		}

// Save entity
		addCustomer saved = customerRepo.save(addcustomer);

		if (isNew) {
			autoCreateSavingsAccount(saved, openingBalance, totalCharges, clientMasterDto.getAccountCode());
			return ApiResponse.success(HttpStatus.CREATED,
					"CUSTOMER SAVED SUCCESSFULLY. ACCOUNT NUMBER: " + saved.getAccountNumber(), saved);
		} else {
			return ApiResponse.success(HttpStatus.OK,
					"CUSTOMER UPDATED SUCCESSFULLY. ACCOUNT NUMBER: " + saved.getAccountNumber(), saved);
		}
	}

	private double parseDoubleSafe(String val) {
		if (val == null || val.trim().isEmpty()) {
			return 0.0;
		}
		try {
			return Double.parseDouble(val.trim());
		} catch (Exception e) {
			return 0.0;
		}
	}

	private void autoCreateSavingsAccount(addCustomer savedCustomer, double openingBalance, double totalCharges,
			String accountCode) {
		try {
			// Guard: skip if member code is missing
			if (savedCustomer.getMemberCode() == null || savedCustomer.getMemberCode().trim().isEmpty()) {
				System.err.println("Skipping auto savings account creation: memberCode is null for customer ID "
						+ savedCustomer.getId());
				return;
			}
			// Guard: skip if savings account already exists for this member
			if (createSavingAccountRepo.existsBySelectByCustomer(savedCustomer.getMemberCode())) {
				System.out.println("Savings account already exists for memberCode: " + savedCustomer.getMemberCode());
				return;
			}
			CreateSavingsAccount account = new CreateSavingsAccount();
			String accType = savedCustomer.getAccountType();
			if ("CURRENT".equalsIgnoreCase(accType) || "currentaccount".equalsIgnoreCase(accType)) {
				account.setTypeofaccount("currentaccount");
				account.setAccountType("CURRENT");
			} else {
				account.setTypeofaccount("savingaccount");
				account.setAccountType("SAVING");
			}
			account.setOpeningDate(savedCustomer.getSignupDate());
			account.setSelectByCustomer(savedCustomer.getMemberCode());
			account.setEnterCustomerName(savedCustomer.getCustomerName());
			account.setDateOfBirth(savedCustomer.getDob());
			account.setFamilyDetails(savedCustomer.getGuardianName());
			account.setContactNumber(savedCustomer.getContactNo());
			account.setSuggestedNomineeName(savedCustomer.getNomineeName());
			account.setSuggestedNomineeAge(savedCustomer.getNomineeAge());
			account.setSuggestedNomineeRelation(savedCustomer.getNomineeRelationToApplicant());
			account.setAddress(savedCustomer.getCustomerAddress());
			account.setDistrict(savedCustomer.getDistrict());
			account.setState(savedCustomer.getState());
			account.setPinCode(savedCustomer.getPinCode());
			account.setEmailId(savedCustomer.getEmailId());
			account.setAadharNo(savedCustomer.getAadharNo());
			account.setAuthenticateWith(savedCustomer.getAuthenticateFor());

			if (savedCustomer.getBranchName() != null) {
				try {
					Optional<BranchModule> branchOpt = branchModuleRepo
							.findByBranchNameIgnoreCase(savedCustomer.getBranchName());
					if (branchOpt.isPresent()) {
						account.setBranchName(branchOpt.get());
					} else {
						// Try a list-based fallback if Optional is empty
						List<BranchModule> allBranches = branchModuleRepo.findAll();
						allBranches.stream()
								.filter(b -> savedCustomer.getBranchName().equalsIgnoreCase(b.getBranchName()))
								.findFirst().ifPresent(account::setBranchName);
					}
				} catch (Exception branchEx) {
					System.err.println("Branch lookup failed (non-unique or not found): " + branchEx.getMessage());
				}
			}

			account.setOperationType("Single");
			double totalCustomerBal = savedCustomer.getCustomerbalance() != null ? savedCustomer.getCustomerbalance() : 0.0;
			String formattedTotalBal = String.format(java.util.Locale.US, "%.2f", totalCustomerBal);
			String formattedOpeningBal = String.format(java.util.Locale.US, "%.2f", openingBalance);
			account.setBalance(formattedTotalBal);
			account.setOpeningFees(formattedOpeningBal);
			account.setAccountStatus("1");
			account.setAccountFreeze("0");
			account.setModeOfPayment(savedCustomer.getPaymentBy() != null && !savedCustomer.getPaymentBy().trim().isEmpty()
					? savedCustomer.getPaymentBy().trim() : "Cash");
			account.setApproved(false);

			account.setPhoto(savedCustomer.getCustomerPhoto());
			account.setSignature(savedCustomer.getCustomerSignature());

			String accountNumber = savedCustomer.getAccountNumber();
			if (accountNumber == null || accountNumber.trim().isEmpty()) {
				accountNumber = generateNextAccountNumber();
				savedCustomer.setAccountNumber(accountNumber);
				customerRepo.save(savedCustomer);
			}
			account.setAccountNumber(accountNumber);

			createSavingAccountRepo.save(account);

			if (customerSavingsService != null && (openingBalance > 0 || totalCharges > 0)) {
				try {
					String bName = savedCustomer.getBranchName() != null ? savedCustomer.getBranchName().trim().toUpperCase() : "";
					String payMode = savedCustomer.getPaymentBy() != null && !savedCustomer.getPaymentBy().trim().isEmpty()
							? savedCustomer.getPaymentBy().trim().toUpperCase() : "CASH";
					String opDate = savedCustomer.getSignupDate() != null && !savedCustomer.getSignupDate().trim().isEmpty()
							? savedCustomer.getSignupDate().trim() : java.time.LocalDate.now().toString();
					double runningBal = 0.0;

					if (openingBalance > 0) {
						runningBal += openingBalance;
						String obRef = "TXN_OB_" + savedCustomer.getMemberCode();
						customerSavingsService.recordAccountTransaction(
								accountNumber,
								savedCustomer.getCustomerName(),
								bName,
								account.getAccountType(),
								opDate,
								"OPENING_BALANCE",
								openingBalance,
								0.0,
								"CUSTOMER REGISTRATION OPENING BALANCE",
								payMode,
								obRef,
								runningBal,
								"ADMIN"
						);
						try {
							com.microfinance.model.SavingAccountActivity obAct = new com.microfinance.model.SavingAccountActivity();
							obAct.setSelectSavingTransactionId(obRef);
							obAct.setTransactionDate(opDate);
							obAct.setSelectBranchName(bName);
							obAct.setAccountNumber(accountNumber);
							obAct.setCustomerCode(savedCustomer.getMemberCode());
							obAct.setCustomerName(savedCustomer.getCustomerName());
							obAct.setContactNumber(savedCustomer.getContactNo());
							obAct.setTransactionFor("Member Registration");
							obAct.setComments("CUSTOMER REGISTRATION OPENING BALANCE");
							obAct.setTransactionType("Deposit");
							obAct.setTransactionAmount(String.format(java.util.Locale.US, "%.2f", openingBalance));
							obAct.setAverageBalance(String.format(java.util.Locale.US, "%.2f", runningBal));
							obAct.setPayBy(payMode);
							obAct.setApproved(true);
							savingAccountActivityRepo.save(obAct);
						} catch (Exception ignored) {}
					}

					if (totalCharges > 0) {
						runningBal += totalCharges;
						String feeTxnType = "CASH".equalsIgnoreCase(payMode) ? "CUSTOMER_FEES_CASH" : "TRANSFER";
						String feeAccCode = (accountCode != null && !accountCode.trim().isEmpty())
								? accountCode.trim().toUpperCase() : "107";
						String feeRef = "TXN_FEE_" + savedCustomer.getMemberCode();
						customerSavingsService.recordAccountTransaction(
								accountNumber,
								savedCustomer.getCustomerName(),
								bName,
								feeAccCode,
								opDate,
								feeTxnType,
								totalCharges,
								0.0,
								"CUSTOMER REGISTRATION FEES & CHARGES - " + savedCustomer.getMemberCode(),
								payMode,
								feeRef,
								runningBal,
								"ADMIN"
						);
						try {
							com.microfinance.model.SavingAccountActivity feeAct = new com.microfinance.model.SavingAccountActivity();
							feeAct.setSelectSavingTransactionId(feeRef);
							feeAct.setTransactionDate(opDate);
							feeAct.setSelectBranchName(bName);
							feeAct.setAccountNumber(accountNumber);
							feeAct.setCustomerCode(savedCustomer.getMemberCode());
							feeAct.setCustomerName(savedCustomer.getCustomerName());
							feeAct.setContactNumber(savedCustomer.getContactNo());
							feeAct.setTransactionFor("Member Registration");
							feeAct.setComments("CUSTOMER REGISTRATION FEES & CHARGES");
							feeAct.setTransactionType("Deposit");
							feeAct.setTransactionAmount(String.format(java.util.Locale.US, "%.2f", totalCharges));
							feeAct.setAverageBalance(String.format(java.util.Locale.US, "%.2f", runningBal));
							feeAct.setPayBy(payMode);
							feeAct.setApproved(true);
							savingAccountActivityRepo.save(feeAct);
						} catch (Exception ignored) {}
					}

					if (runningBal > 0 && (customerSavingsService.isBankPaymentMode(payMode)
							|| (savedCustomer.getDepositAcNo() != null && !savedCustomer.getDepositAcNo().trim().isEmpty()))) {
						customerSavingsService.recordBankTransaction(
								savedCustomer.getDepositAcNo(),
								account.getBranchName(),
								opDate,
								"CUSTOMER REGISTRATION - A/C " + accountNumber + " (" + savedCustomer.getCustomerName() + ") VIA " + payMode,
								runningBal,
								0.0,
								"DEPOSIT",
								"TXN_REG_" + savedCustomer.getMemberCode()
						);
					}
				} catch (Exception txnEx) {
					System.err.println("Note: could not record initial customer account transactions: " + txnEx.getMessage());
				}
			}
		} catch (Exception e) {
			System.err.println("Failed to auto-create savings account for customer: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private String getEffectiveUploadDirectory() {
		if (uploadDirectory != null && !uploadDirectory.trim().isEmpty()) {
			try {
				File dir = new File(uploadDirectory);
				if (dir.exists() || dir.mkdirs()) {
					if (dir.canWrite()) {
						return dir.getAbsolutePath();
					}
				}
			} catch (Exception ignored) {}
		}
		// Fallback for Linux Tomcat
		File tomcatDir = new File("/opt/tomcat/webapps/MicroFinance/Uploads");
		try {
			if (tomcatDir.exists() || tomcatDir.mkdirs()) {
				return tomcatDir.getAbsolutePath();
			}
		} catch (Exception ignored) {}

		// Fallback to system temp directory
		File tmpDir = new File(System.getProperty("java.io.tmpdir"), "microfinance_uploads");
		if (!tmpDir.exists()) {
			tmpDir.mkdirs();
		}
		return tmpDir.getAbsolutePath();
	}

	private String saveFile(MultipartFile file) throws IOException {
		if (file != null && !file.isEmpty()) {
			String baseDir = getEffectiveUploadDirectory();
			String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
			File destination = new File(baseDir + File.separator + fileName);
			file.transferTo(destination);
			return fileName;
		}
		return null;
	}

	private void ensureUploadDirectoryExists() {
		File uploadDir = new File(getEffectiveUploadDirectory());
		if (!uploadDir.exists()) {
			boolean created = uploadDir.mkdirs();
			if (created) {
				System.out.println("Upload directory created at: " + uploadDir.getAbsolutePath());
			} else {
				System.err.println("Failed to create upload directory: " + uploadDir.getAbsolutePath());
			}
		}
	}

	public List<addCustomer> getAllCustomer() {
		// TODO Auto-generated method stub
		return customerRepo.findAll();
	}

	public List<addCustomer> fetchBySelectedMember(String memberCode) {
		// TODO Auto-generated method stub
		return customerRepo.findBymemberCode(memberCode);
	}

	/*
	 * public ApiResponse<addCustomerKYC> saveOrUpdateCustomerKYC(addCustomerKYC
	 * kyc, MultipartFile customerPhoto, MultipartFile customerSignature,
	 * MultipartFile aadharFrontPhoto, MultipartFile aadharBackPhoto, MultipartFile
	 * panPhoto) {
	 * 
	 * boolean isNew = true;
	 * 
	 * // Step 1: Check if the base customer exists addCustomer baseCustomer =
	 * customerRepo.findById(kyc.getId()).orElse(null);
	 * 
	 * if (baseCustomer == null) { return ApiResponse.error(HttpStatus.NOT_FOUND,
	 * "CUSTOMER ID NOT FOUND IN MASTER TABLE."); }
	 * 
	 * // Step 2: Check if KYC already exists addCustomerKYC entity =
	 * addCustomerKycRepo.findById(kyc.getId()).orElse(new addCustomerKYC());
	 * 
	 * if (entity.getId() > 0) { isNew = false; }
	 * 
	 * // Step 3: Copy fields from form to entity
	 * entity.setSelectByCode(kyc.getSelectByCode());
	 * entity.setCustomerName(kyc.getCustomerName());
	 * entity.setCustomerCode(kyc.getCustomerCode());
	 * entity.setContactNo(kyc.getContactNo());
	 * entity.setSingupDate(kyc.getSingupDate());
	 * entity.setAadharNo(kyc.getAadharNo()); entity.setPan(kyc.getPan());
	 * entity.setVoterNo(kyc.getVoterNo());
	 * entity.setRationCardNo(kyc.getRationCardNo());
	 * entity.setDrivingLicenseNo(kyc.getDrivingLicenseNo());
	 * entity.setBankName(kyc.getBankName());
	 * entity.setBankBranch(kyc.getBankBranch());
	 * entity.setAcountNo(kyc.getAcountNo()); entity.setIfscCode(kyc.getIfscCode());
	 * 
	 * try { if (customerPhoto != null && !customerPhoto.isEmpty()) {
	 * entity.setCustomerPhoto(saveFile2(customerPhoto)); } if (customerSignature !=
	 * null && !customerSignature.isEmpty()) {
	 * entity.setCustomerSignature(saveFile2(customerSignature)); } if
	 * (aadharFrontPhoto != null && !aadharFrontPhoto.isEmpty()) {
	 * entity.setAadharFrontPhoto(saveFile2(aadharFrontPhoto)); } if
	 * (aadharBackPhoto != null && !aadharBackPhoto.isEmpty()) {
	 * entity.setAadharBackPhoto(saveFile2(aadharBackPhoto)); } if (panPhoto != null
	 * && !panPhoto.isEmpty()) { entity.setPanPhoto(saveFile2(panPhoto)); } } catch
	 * (IOException e) { return ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR,
	 * "FILE UPLOAD FAILED: " + e.getMessage()); }
	 * 
	 * addCustomerKYC saved = addCustomerKycRepo.save(entity);
	 * 
	 * return ApiResponse.success(isNew ? HttpStatus.CREATED : HttpStatus.OK, (isNew
	 * ? "KYC SAVED" : "KYC UPDATED") + " SUCCESSFULLY FOR CUSTOMER CODE: " +
	 * saved.getCustomerCode(), saved); }
	 * 
	 * private String saveFile2(MultipartFile file) throws IOException { if (file !=
	 * null && !file.isEmpty()) { ensureUploadDirectoryExists1(); String fileName =
	 * System.currentTimeMillis() + "_" + file.getOriginalFilename(); File
	 * destinationFile = new File(uploadDirectory + File.separator + fileName);
	 * file.transferTo(destinationFile); System.out.println("Saved at: " +
	 * destinationFile.getAbsolutePath()); return fileName; } return null; }
	 * 
	 * private void ensureUploadDirectoryExists1() { File dir = new
	 * File(uploadDirectory); if (!dir.exists()) { boolean created = dir.mkdirs();
	 * if (created) { System.out.println("Upload directory created: " +
	 * uploadDirectory); } else {
	 * System.err.println("Failed to create upload directory: " + uploadDirectory);
	 * } } }
	 */

	public List<addCustomer> getApprovedCustomers() {
		return customerRepo.findByIsApprovedTrue();
	}

	public static class ExtraImageDto {
		private Long id;
		private String name;
		private String fileName;
		private String originalFileName;
		private String uploadDate;

		public ExtraImageDto() {
		}

		public ExtraImageDto(Long id, String name, String fileName, String originalFileName, String uploadDate) {
			this.id = id;
			this.name = name;
			this.fileName = fileName;
			this.originalFileName = originalFileName;
			this.uploadDate = uploadDate;
		}

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getFileName() {
			return fileName;
		}

		public void setFileName(String fileName) {
			this.fileName = fileName;
		}

		public String getOriginalFileName() {
			return originalFileName;
		}

		public void setOriginalFileName(String originalFileName) {
			this.originalFileName = originalFileName;
		}

		public String getUploadDate() {
			return uploadDate;
		}

		public void setUploadDate(String uploadDate) {
			this.uploadDate = uploadDate;
		}
	}

	private List<ExtraImageDto> parseExtraImages(String json) {
		if (json == null || json.trim().isEmpty()) {
			return new ArrayList<>();
		}
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.readValue(json, new TypeReference<List<ExtraImageDto>>() {
			});
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		}
	}

	private String serializeExtraImages(List<ExtraImageDto> list) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.writeValueAsString(list);
		} catch (Exception e) {
			e.printStackTrace();
			return "[]";
		}
	}

	public ExtraImageDto saveOrUpdateCustomerImage(Long customerId, String fieldName, MultipartFile file)
			throws Exception {

		addCustomer customer = customerRepo.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("INVALID CUSTOMER ID: " + customerId));

		Path customerDir = Paths.get(getEffectiveUploadDirectory(), "customer", customerId.toString());
		Files.createDirectories(customerDir);

		String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
		String storedFileName = System.currentTimeMillis() + "_" + originalFilename;

		Path target = customerDir.resolve(storedFileName);
		Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

		List<ExtraImageDto> images = parseExtraImages(customer.getCustomerExtraImage());

		ExtraImageDto targetImg = null;
		for (ExtraImageDto img : images) {
			if (img.getName().equalsIgnoreCase(fieldName)) {
				targetImg = img;
				break;
			}
		}

		String currentDateTime = java.time.LocalDateTime.now()
				.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

		if (targetImg != null) {
			if (targetImg.getFileName() != null) {
				Files.deleteIfExists(customerDir.resolve(targetImg.getFileName()));
			}
			targetImg.setFileName(storedFileName);
			targetImg.setOriginalFileName(originalFilename);
			targetImg.setUploadDate(currentDateTime);
		} else {
			long newId = System.currentTimeMillis();
			targetImg = new ExtraImageDto(newId, fieldName, storedFileName, originalFilename, currentDateTime);
			images.add(targetImg);
		}

		customer.setCustomerExtraImage(serializeExtraImages(images));
		customerRepo.save(customer);

		return targetImg;
	}

	public List<ExtraImageDto> getCustomerImages(Long customerId) {
		addCustomer customer = customerRepo.findById(customerId).orElse(null);
		if (customer == null) {
			return new ArrayList<>();
		}
		return parseExtraImages(customer.getCustomerExtraImage());
	}

	public boolean deleteCustomerImage(String compositeId) {
		if (compositeId == null || !compositeId.contains("-")) {
			return false;
		}
		String[] parts = compositeId.split("-");
		if (parts.length < 2) {
			return false;
		}
		Long customerId;
		Long imageId;
		try {
			customerId = Long.parseLong(parts[0]);
			imageId = Long.parseLong(parts[1]);
		} catch (NumberFormatException e) {
			return false;
		}

		Optional<addCustomer> opt = customerRepo.findById(customerId);
		if (!opt.isPresent()) {
			return false;
		}

		addCustomer customer = opt.get();
		List<ExtraImageDto> images = parseExtraImages(customer.getCustomerExtraImage());

		ExtraImageDto targetImg = null;
		int targetIndex = -1;
		for (int i = 0; i < images.size(); i++) {
			if (images.get(i).getId().equals(imageId)) {
				targetImg = images.get(i);
				targetIndex = i;
				break;
			}
		}

		if (targetIndex == -1) {
			return false;
		}

		Path customerDir = Paths.get(getEffectiveUploadDirectory(), "customer", customerId.toString());
		try {
			if (targetImg.getFileName() != null) {
				Files.deleteIfExists(customerDir.resolve(targetImg.getFileName()));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		images.remove(targetIndex);
		customer.setCustomerExtraImage(serializeExtraImages(images));
		customerRepo.save(customer);

		return true;
	}
}