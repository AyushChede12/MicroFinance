
<div class="pagetitle">
	<h1>REQUEST APPROVAL</h1>
	<nav>
		<ol class="breadcrumb">
			<li class="breadcrumb-item"><a href="openDashboard"> <i
					class="bi bi-check-circle"></i>
			</a></li>
			<li class="breadcrumb-item action">APPROVE MATURITY APPLICATIONS</li>
		</ol>
	</nav>
</div>

<div>
	<form id="formid">
		<div>
			<div class="row">
				<div class="col-lg-4">
					<div class="d-flex flex-column formFields">
						<label for="">POLICY CODE</label> <select id="policyCode"
							name="policyCode" required="required"
							class="form-control selectField" style="height: 30px;">
							<option value="">SELECT</option>
						</select>
					</div>
				</div>

				<div class="col-2 text-left mt-3">
					<button id="saveBtn" class="btnStyle"
						style="background-color: #FFA500;">FIND</button>
				</div>
			</div>

			<div class="row">
				<div class="col-lg-12">
					<nav>
						<ol class="breadcrumb breadcrumb-title">
							<li class="breadcrumb-item action mt-3">POLICY INFORMATION</li>
						</ol>
					</nav>
				</div>




				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">POLICY ID</label> <input type="text" name="policyId"
							id="policyId" required="required" placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">CLIENT NAME</label> <input type="text"
							name="clientName" id="clientName" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">POLICY TYPE</label> <input type="text"
							name="policyType" id="policyType" required="required"
							placeholder="" disabled />
					</div>
				</div>


				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">POLICY CODE</label> <input type="text"
							name="selectedPolicyCode" id="selectedPolicyCode" required="required"
							placeholder="" disabled />
						<input type="hidden" id="maturityType" name="maturityType" />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">MODE OF OPERATION</label> <input type="text"
							name="modeOfOperation" id="modeOfOperation" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">SCHEME TERM</label> <input type="text"
							name="schemeTerm" id="schemeTerm" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">POLICY DATE</label> <input type="text"
							name="policyDate" id="policyDate" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">PAYOFF DATE</label> <input type="text"
							name="payoffDate" id="payoffDate" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">PLAN AMOUNT</label> <input type="text"
							name="planAmount" id="planAmount" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">MATURITY AMOUNT</label> <input type="text"
							name="maturityAmount" id="maturityAmount" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">INST PAID</label> <input type="text" name="InstPaid"
							id="InstPaid" required="required" placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">TOTAL DEPOSITS</label> <input type="text"
							name="totalDeposits" id="totalDeposits" required="required"
							placeholder="" disabled />
					</div>
				</div>

			</div>

			<div class="row">
				<div class="col-lg-12">
					<nav>
						<ol class="breadcrumb breadcrumb-title">
							<li class="breadcrumb-item action mt-3">PAYMENT INFORMATION </li>
						</ol>
					</nav>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">SYS. PAYABLE</label> <input type="text"
							name="SysPayable" id="SysPayable" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">DEDUCTION(-)</label> <input type="text"
							name="deduction" id="deduction" required="required"
							placeholder="" />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">ADJUSTMENT (+)</label> <input type="text"
							name="Adjustment" id="Adjustment" required="required"
							placeholder="" />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">NET PAYABLE</label> <input type="text"
							name="netPayable" id="netPayable" required="required"
							placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">APPLICATION BRANCH</label> <input type="text"
							name="applicationBranch" id="applicationBranch"
							required="required" placeholder="" disabled />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">APPROVE DATE</label> <input type="date"
							name="ApproveDate" id="ApproveDate" required="required"
							placeholder="" />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">APPROVE BRANCH NAME </label> <input type="text"
							name="Branch" id="Branch" required="required" placeholder="" />
					</div>
				</div>



				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">APPROVE COMMENTS</label> <input type="text"
							name="ApproveComments" id="ApproveComments" required="required"
							placeholder="" />
					</div>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields mb-4">
						<label for="">APPROVAL STATUS</label> <input type="text"
							name="ApproveStatus" id="ApproveStatus" placeholder="" disabled />
					</div>
				</div>

				<div class="row">
					<div class="col-12 text-right mt-3">
						<button type="button" id="approvedBtn" class="btnStyle"
							style="background-color: #FFA500;">APPROVE MATURITY</button>
						<button type="button" id="rejectBtn" class="btnStyle"
							style="background-color: #dc3545;">REJECT</button>
					</div>
				</div>

			</div>
	</form>



</div>

<!-- <script src="js/chartScript.js"></script> -->
<script src="./js/adminscript.js"></script>
<script src="./js/RequestApproval/ApproveMaturityApplication.js"></script>
