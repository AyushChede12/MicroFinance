// ALL UNAPPROVED FINANCIAL CONSULTANTS
let allFinancialConsultantData = [];

$(document).ready(function() {
    searchInTheFinanceOnboarding();
    branchNameDropdown();

    $('#findfinanceConsultantBtn').on('click', function(e) {
        e.preventDefault();
        filterBranchNameData();
    });

    $('#resetBtn').on('click', function(e) {
        e.preventDefault();
        $('#branchName').val('');
        $('#fromDate').val('');
        $('#toDate').val('');
        $('#selectAll').prop('checked', false);
        renderTable(allFinancialConsultantData);
    });

    $(document).on('change', '#selectAll', function() {
        $('.member-checkbox:not(:disabled)').prop('checked', $(this).prop('checked'));
    });

    $('#approveFinanceConsultantBtn').on('click', function(e) {
        e.preventDefault();
        const selectedIds = [];
        $('.member-checkbox:checked:not(:disabled)').each(function() {
            const id = $(this).val();
            if (id) selectedIds.push(id);
        });

        if (selectedIds.length === 0) {
            alert("PLEASE SELECT AT LEAST ONE RECORD TO APPROVE.");
            return;
        }

        const requests = selectedIds.map(function(id) {
            return $.ajax({
                url: "api/financialconsultant/approvedFinancialConsultantData",
                type: "POST",
                data: { id: id, isApproved: true }
            });
        });

        $.when.apply($, requests)
            .done(function() {
                alert("FINANCIAL CONSULTANTS APPROVED SUCCESSFULLY!");
                location.reload();
            })
            .fail(function(xhr) {
                console.error("ERROR APPROVING CONSULTANTS:", xhr);
                alert("FAILED TO APPROVE SELECTED CONSULTANTS.");
            });
    });
});

function searchInTheFinanceOnboarding() {
    $.ajax({
        url: "api/financialconsultant/getUnapprovedFinancialConsultants",
        type: "POST",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                allFinancialConsultantData = response.data;
                renderTable(allFinancialConsultantData);
            } else {
                renderTable([]);
            }
        },
        error: function(xhr, status, error) {
            console.error("ERROR FETCHING DATA:", error);
            renderTable([]);
        }
    });
}

function renderTable(data) {
    const tbody = $(".datatable tbody");
    tbody.empty();

    if (!data || data.length === 0) {
        tbody.append(`
            <tr>
                <td colspan="11" style="text-align:center; font-family: 'Poppins', sans-serif;">
                    NO DATA FOUND
                </td>
            </tr>
        `);
        return;
    }

    data.forEach((item, index) => {
        const isApproved = item.isApproved === true || item.approved === true;
        const row = `
            <tr style="font-family: 'Poppins', sans-serif;">
                <td><input type="checkbox" class="member-checkbox" value="${item.id}" ${isApproved ? 'checked disabled' : ''}></td>
                <td>${index + 1}</td>
                <td>${(item.financialName || '-').toUpperCase()}</td>
                <td>${(item.financialCode || '-').toUpperCase()}</td>
                <td>${(item.dob || '-').toUpperCase()}</td>
                <td>${(item.academicBackground || '-').toUpperCase()}</td>
                <td>${(item.contactNo || '-').toUpperCase()}</td>
                <td>${(item.profession || '-').toUpperCase()}</td>
                <td>${(item.joiningDate || '-').toUpperCase()}</td>
                <td>${(item.modeofPayment || '-').toUpperCase()}</td>
                <td>${(item.branchName || '-').toUpperCase()}</td>
            </tr>
        `;
        tbody.append(row);
    });
}

// Branch Name Dropdown
function branchNameDropdown() {
    $.ajax({
        url: "api/preference/getAllBranchModule",
        type: "GET",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                $("#branchName").empty().append("<option value=''>SELECT BRANCH</option>");
                response.data.forEach(function(item) {
                    if (item.branchName) {
                        $("#branchName").append(`<option value='${item.branchName}'>${item.branchName.toUpperCase()}</option>`);
                    }
                });
            }
        },
        error: function(xhr) {
            console.error("ERROR LOADING BRANCHES:", xhr);
        }
    });
}

// Apply filter
function filterBranchNameData() {
    const selectedBranchName = ($('#branchName').val() || '').trim().toUpperCase();
    const fromDateVal = $('#fromDate').val();
    const toDateVal = $('#toDate').val();

    const normalizeDate = function(str) {
        if (!str) return null;
        const s = String(str).trim();
        if (/^\d{4}-\d{2}-\d{2}/.test(s)) return s.substring(0, 10);
        const m = s.match(/^(\d{2})[\/-](\d{2})[\/-](\d{4})/);
        if (m) return `${m[3]}-${m[2]}-${m[1]}`;
        return null;
    };

    const filtered = allFinancialConsultantData.filter(item => {
        const branchName = (item.branchName || '').trim().toUpperCase();
        const itemDate = normalizeDate(item.joiningDate || item.signupDate || item.dob);

        const matchesBranch = selectedBranchName ? branchName === selectedBranchName : true;
        if (!itemDate && (fromDateVal || toDateVal)) return false;
        const matchesFrom = (fromDateVal && itemDate) ? itemDate >= fromDateVal : true;
        const matchesTo = (toDateVal && itemDate) ? itemDate <= toDateVal : true;

        return matchesBranch && matchesFrom && matchesTo;
    });

    renderTable(filtered);
}

function updateMemberApprovalStatus(id, isApproved) {
    $.ajax({
        url: "api/financialconsultant/approvedFinancialConsultantData",
        type: "POST",
        data: {
            id: id,
            isApproved: isApproved
        },
        success: function(response) {
            alert("APPROVAL STATUS UPDATED SUCCESSFULLY FOR ID: " + id);
            location.reload();
        },
        error: function(xhr, status, error) {
            console.error("ERROR UPDATING APPROVAL FOR ID:", id, error);
            alert("COULD NOT UPDATE APPROVAL STATUS FOR ID: " + id);
        }
    });
}
