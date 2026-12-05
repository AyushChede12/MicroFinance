// APPROVE INTER-BRANCH CASH TRANSFER

let allInterBranchData = [];

$(document).ready(function() {
    loadBranchDropdown();
    loadInterBranchTransfers();

    $('#findBtn, #saveBtn').on('click', function(e) {
        e.preventDefault();
        filterInterBranchData();
    });

    $('#resetBtn').on('click', function(e) {
        e.preventDefault();
        $('#branchName').val('');
        $('#fromDate').val('');
        $('#toDate').val('');
        $('#selectAll').prop('checked', false);
        renderTable(allInterBranchData);
    });

    function submitInterBranchDecision(isApproved) {
        const selectedIds = [];
        $('.approval-checkbox:checked:not(:disabled)').each(function() {
            const id = $(this).data('id');
            if (id) selectedIds.push(id);
        });

        if (selectedIds.length === 0) {
            alert("PLEASE SELECT AT LEAST ONE TRANSACTION.");
            return;
        }

        const requests = selectedIds.map(function(id) {
            return $.ajax({
                url: "api/requestapproval/approveInterBranchTransfer",
                type: "POST",
                data: {
                    id: id,
                    isApproved: isApproved
                }
            });
        });

        $.when.apply($, requests)
            .done(function() {
                alert(isApproved ? "INTER-BRANCH CASH TRANSFERS APPROVED SUCCESSFULLY!" : "INTER-BRANCH CASH TRANSFERS REJECTED SUCCESSFULLY!");
                location.reload();
            })
            .fail(function(xhr) {
                console.error("ERROR UPDATING TRANSFERS:", xhr);
                alert("FAILED TO UPDATE SELECTED TRANSFERS.");
            });
    }

    $('#approvedBtn').on('click', function(e) {
        e.preventDefault();
        submitInterBranchDecision(true);
    });

    $('#rejectBtn').on('click', function(e) {
        e.preventDefault();
        submitInterBranchDecision(false);
    });

    // Select all checkbox support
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

function loadInterBranchTransfers() {
    $.ajax({
        url: "api/requestapproval/getUnapprovedInterBranchTransfers",
        type: "GET",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                allInterBranchData = response.data;
                renderTable(allInterBranchData);
            } else {
                renderTable([]);
            }
        },
        error: function(xhr) {
            console.error("ERROR LOADING INTER-BRANCH TRANSFERS:", xhr);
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
                <td colspan="10" style="text-align:center; font-family: 'Poppins', sans-serif;">
                    NO DATA FOUND
                </td>
            </tr>
        `);
        return;
    }

    data.forEach(function(item, index) {
        const statusUpper = (item.status || 'PENDING').toUpperCase();
        const isFinalized = statusUpper === "APPROVED" || statusUpper === "REJECTED";
        const row = `
            <tr style="font-family: 'Poppins', sans-serif;">
                <td>
                    <input type="checkbox" class="approval-checkbox" data-id="${item.id}" ${isFinalized ? 'checked disabled' : ''} />
                </td>
                <td>${index + 1}</td>
                <td>${(item.accountCode || '-').toUpperCase()}</td>
                <td>${(item.customerName || item.narration || '-').toUpperCase()}</td>
                <td>${(item.accountNumber || '-').toUpperCase()}</td>
                <td>${(item.debit != null ? item.debit : '0.00')}</td>
                <td>${(item.credit != null ? item.credit : '0.00')}</td>
                <td>${(item.branchName || '-').toUpperCase()}</td>
                <td>${(item.transactionDate || '-').toUpperCase()}</td>
                <td>${(item.status || 'PENDING').toUpperCase()}</td>
            </tr>
        `;
        tbody.append(row);
    });
}

function filterInterBranchData() {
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

    const filtered = allInterBranchData.filter(function(item) {
        const branch = (item.branchName || '').trim().toUpperCase();
        const itemDate = normalizeDate(item.transactionDate);

        const matchesBranch = selectedBranch ? branch === selectedBranch : true;
        if (!itemDate && (fromDateVal || toDateVal)) return false;
        const matchesFrom = (fromDateVal && itemDate) ? itemDate >= fromDateVal : true;
        const matchesTo = (toDateVal && itemDate) ? itemDate <= toDateVal : true;

        return matchesBranch && matchesFrom && matchesTo;
    });

    renderTable(filtered);
}

