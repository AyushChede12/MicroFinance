// APPROVE IRREGULAR EMI PAYMENTS

let allIrregularEmiData = [];

$(document).ready(function() {
    loadBranchDropdown();
    loadIrregularEmiPayments();

    $('#findBtn, #saveBtn').on('click', function(e) {
        e.preventDefault();
        filterIrregularEmiData();
    });

    $('#resetBtn').on('click', function(e) {
        e.preventDefault();
        $('#branchName').val('');
        $('#fromDate').val('');
        $('#toDate').val('');
        $('#selectAll').prop('checked', false);
        renderTable(allIrregularEmiData);
    });

    function submitIrregularEmiDecision(isApproved) {
        const selectedIds = [];
        $('.approval-checkbox:checked:not(:disabled)').each(function() {
            const id = $(this).data('id');
            if (id) selectedIds.push(id);
        });

        if (selectedIds.length === 0) {
            alert("PLEASE SELECT AT LEAST ONE EMI PAYMENT.");
            return;
        }

        const requests = selectedIds.map(function(id) {
            return $.ajax({
                url: "api/requestapproval/approveIrregularEmiPayment",
                type: "POST",
                data: {
                    id: id,
                    isApproved: isApproved
                }
            });
        });

        $.when.apply($, requests)
            .done(function() {
                alert(isApproved ? "IRREGULAR EMI PAYMENTS APPROVED SUCCESSFULLY!" : "IRREGULAR EMI PAYMENTS REJECTED SUCCESSFULLY!");
                location.reload();
            })
            .fail(function(xhr) {
                console.error("ERROR UPDATING EMI PAYMENTS:", xhr);
                alert("FAILED TO UPDATE SELECTED EMI PAYMENTS.");
            });
    }

    $('#approvedBtn').on('click', function(e) {
        e.preventDefault();
        submitIrregularEmiDecision(true);
    });

    $('#rejectBtn').on('click', function(e) {
        e.preventDefault();
        submitIrregularEmiDecision(false);
    });

    $(document).on('change', '#selectAll', function() {
        $('.approval-checkbox:not(:disabled)').prop('checked', $(this).prop('checked'));
    });
});

function loadBranchDropdown() {
    $.ajax({
        url: "api/preference/getAllBranchModule",
        type: "GET",
        dataType: "json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                const dropdown = $('#branchName');
                dropdown.empty().append('<option value="">SELECT BRANCH</option>');
                response.data.forEach(function(item) {
                    if (item.branchName) {
                        dropdown.append(`<option value="${item.branchName}">${item.branchName.toUpperCase()}</option>`);
                    }
                });
            }
        },
        error: function(xhr) {
            console.error("FAILED TO LOAD BRANCHES:", xhr);
        }
    });
}

function loadIrregularEmiPayments() {
    $.ajax({
        url: "api/requestapproval/getUnapprovedIrregularEmiPayments",
        type: "GET",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                allIrregularEmiData = response.data;
                renderTable(allIrregularEmiData);
            } else {
                renderTable([]);
            }
        },
        error: function(xhr) {
            console.error("ERROR LOADING IRREGULAR EMI PAYMENTS:", xhr);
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
                <td colspan="14" style="text-align:center; font-family: 'Poppins', sans-serif;">
                    NO DATA FOUND
                </td>
            </tr>
        `);
        return;
    }

    data.forEach(function(item, index) {
        const statusUpper = (item.paymentStatus || 'PENDING').toUpperCase();
        const isFinalized = statusUpper === "APPROVED" || statusUpper === "REJECTED";
        const row = `
            <tr style="font-family: 'Poppins', sans-serif;">
                <td>
                    <input type="checkbox" class="approval-checkbox" data-id="${item.id}" ${isFinalized ? 'checked disabled' : ''} />
                </td>
                <td>${index + 1}</td>
                <td>${(item.loanId || '-').toUpperCase()}</td>
                <td>${(item.memberId || '-').toUpperCase()}</td>
                <td>${(item.memberName || '-').toUpperCase()}</td>
                <td>${(item.branchName || '-').toUpperCase()}</td>
                <td>${(item.paymentDate || item.loanDate || '-').toUpperCase()}</td>
                <td>${(item.emiPayment || item.loanAmount || '0.00')}</td>
                <td>${(item.loanAmount || '0.00')}</td>
                <td>${(item.totalInterest || item.rateOfInterest || '0.00')}</td>
                <td>${(item.paymentMode || '-').toUpperCase()}</td>
                <td>${(item.chequeNo || '-').toUpperCase()}</td>
                <td>${(item.accountNo || '-').toUpperCase()}</td>
                <td>${(item.paymentStatus || 'PENDING').toUpperCase()}</td>
            </tr>
        `;
        tbody.append(row);
    });
}

function filterIrregularEmiData() {
    const selectedBranch = ($('#branchName').val() || '').trim().toUpperCase();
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

    const filtered = allIrregularEmiData.filter(function(item) {
        const branch = (item.branchName || '').trim().toUpperCase();
        const itemDate = normalizeDate(item.paymentDate || item.loanDate);

        const matchesBranch = selectedBranch ? branch === selectedBranch : true;
        if (!itemDate && (fromDateVal || toDateVal)) return false;
        const matchesFrom = (fromDateVal && itemDate) ? itemDate >= fromDateVal : true;
        const matchesTo = (toDateVal && itemDate) ? itemDate <= toDateVal : true;

        return matchesBranch && matchesFrom && matchesTo;
    });

    renderTable(filtered);
}

