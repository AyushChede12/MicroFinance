<div class="pagetitle">
	<h1>REQUEST APPROVAL</h1>
	<nav>
		<ol class="breadcrumb">
			<li class="breadcrumb-item"><a href="openDashboard"> <i
					class="bi bi-check-circle"></i>
			</a></li>
			<li class="breadcrumb-item action">APPROVE IRREGULAR EMI PAYMENTS</li>
		</ol>
	</nav>
</div>

<div>
	<form id="formid">
		<div>
			<nav>
				<ol class="breadcrumb breadcrumb-title">
					<li class="breadcrumb-item action">FIND BOX</li>
				</ol>
			</nav>
			<div class="row">
				<div class="col-lg-4">
					<div class="d-flex flex-column formFields">
						<label for="branchName">BRANCH NAME</label> <select id="branchName"
							name="branchName" required="required"
							class="form-control selectField" style="height: 30px;">
							<option value="">SELECT BRANCH</option>
						</select>
					</div>
				</div>

				<div class="col-lg-4">
					<div class="d-flex flex-column formFields">
						<label for="fromDate">DATE FROM</label> <input type="date"
							name="fromDate" id="fromDate" required="required"
							placeholder="ENTER FROM DATE" style="text-transform: uppercase;" />
					</div>
				</div>

				<div class="col-lg-4">
					<div class="d-flex flex-column formFields">
						<label for="toDate">DATE TO</label> <input type="date"
							name="toDate" id="toDate" required="required"
							placeholder="ENTER TO DATE" style="text-transform: uppercase;" />
					</div>
				</div>
			</div>
		</div>

		<div class="row">
			<div class="col-12 text-center mt-3">
				<button type="button" id="findBtn" class="btnStyle"
					style="background-color: #FFA500;">FIND</button>
				<button type="button" id="resetBtn" class="btnStyle"
					style="background-color: #6c757d;">RESET</button>
			</div>
		</div>
	</form>

	<div class="row mt-5">
		<div class="col-12">
			<div class="card recent-sales">
				<div class="card-body table-responsive">
					<h5 class="card-title">SEARCH RESULT</h5>

					<div style="overflow-x: auto; white-space: nowrap;">
						<table class="table table-borderless datatable">
							<thead class="table-light">
								<tr style="font-family: 'Poppins', sans-serif;">
									<th scope="col"><input type="checkbox" id="selectAll" /></th>
									<th scope="col">SR NO.</th>
									<th scope="col">LOAN ID</th>
									<th scope="col">CUSTOMER CODE</th>
									<th scope="col">CUSTOMER NAME</th>
									<th scope="col">BRANCH NAME</th>
									<th scope="col">PAY DATE</th>
									<th scope="col">PAY AMOUNT</th>
									<th scope="col">LOAN AMOUNT</th>
									<th scope="col">INTEREST</th>
									<th scope="col">PAYMENT MODE</th>
									<th scope="col">CHEQUE NO</th>
									<th scope="col">SB ACCOUNT</th>
									<th scope="col">STATUS</th>
								</tr>
							</thead>
							<tbody>
							</tbody>
						</table>
					</div>
				</div>
			</div>
		</div>
	</div>

	<div class="row">
		<div class="col-12 text-center mt-3">
			<button type="button" id="approvedBtn" class="btnStyle"
				style="background-color: #FFA500;">APPROVE</button>
			<button type="button" id="rejectBtn" class="btnStyle"
				style="background-color: #dc3545;">REJECT</button>
		</div>
	</div>
</div>

<script src="./js/adminscript.js"></script>
<script src="./js/RequestApproval/ApproveIrregularEmiPayments.js"></script>
