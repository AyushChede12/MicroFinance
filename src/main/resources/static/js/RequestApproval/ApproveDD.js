// ALL UNAPPROVED DD DATA (Daily Premium Renewal)
let allDailyPremiumRenewalPMData = [];

$(document).ready(function() {
    loadBranchDropdown();
    loadDailyPremiumRenewalPMData();

    $('#saveBtn, #findBtn').on('click', function(e) {
        e.preventDefault();
        filterDailyPremiumRenewalPMData();
    });

    $('#resetBtn').on('click', function(e) {
        e.preventDefault();
        $('#branchName').val('');
        $('#fromDate').val('');
        $('#toDate').val('');
        $('#selectAll').prop('checked', false);
        renderTable(allDailyPremiumRenewalPMData);
    });

    $('#approvedBtn').on('click', function(e) {
        e.preventDefault();
        const selectedIds = [];
        $('.approval-checkbox:checked:not(:disabled)').each(function() {
            const id = $(this).data('id');
            if (id) selectedIds.push(id);
        });

        if (selectedIds.length === 0) {
            alert("PLEASE SELECT AT LEAST ONE ROW TO APPROVE.");
            return;
        }

        const requests = selectedIds.map(function(id) {
            return $.ajax({
                url: "api/requestapproval/approveDDFromDailyPremiumRenewalPM",
                type: "POST",
                data: {
                    id: id,
                    isApproved: true
                }
            });
        });

        $.when.apply($, requests)
            .done(function() {
                alert("DD POLICIES APPROVED SUCCESSFULLY!");
                location.reload();
            })
            .fail(function(xhr) {
                console.error("ERROR APPROVING DD POLICIES:", xhr);
                alert("FAILED TO APPROVE SELECTED DD POLICIES.");
            });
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

function loadDailyPremiumRenewalPMData() {
    $.ajax({
        url: "api/requestapproval/getUnapprovedDailyPremiumRenewalPM",
        type: "GET",
        contentType: "application/json",
        success: function(response) {
            if (response && response.status === "OK" && Array.isArray(response.data)) {
                allDailyPremiumRenewalPMData = response.data;
                renderTable(allDailyPremiumRenewalPMData);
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
                <td>
                    <input type="checkbox" class="approval-checkbox"
                        data-id="${item.id}" ${isApproved ? 'checked disabled' : ''} />
                </td>  
                <td>${index + 1}</td>
                <td>${(item.policyCode || '-').toUpperCase()}</td>
                <td>${(item.policyDate || '-').toUpperCase()}</td>
                <td>${(item.customerCode || '-').toUpperCase()}</td>
                <td>${(item.policyAmount || '-')}</td>
                <td>${(item.maturityDate || '-').toUpperCase()}</td>
                <td>${(item.clientName || '-').toUpperCase()}</td>
                <td>${(item.contactNo || '-').toUpperCase()}</td>
                <td>${(item.renewalDate || '-').toUpperCase()}</td>
                <td>${(item.branchname || item.branchName || '-').toUpperCase()}</td>
            </tr>
        `;
        tbody.append(row);
    });
}

function filterDailyPremiumRenewalPMData() {
    const selectedCode = ($('#branchName').val() || '').trim().toUpperCase();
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

    const filtered = allDailyPremiumRenewalPMData.filter(item => {
        const branchName = (item.branchname || item.branchName || '').trim().toUpperCase();
        const itemDate = normalizeDate(item.renewalDate || item.policyDate);

        const matchesCode = selectedCode ? branchName === selectedCode : true;
        if (!itemDate && (fromDateVal || toDateVal)) return false;
        const matchesFrom = (fromDateVal && itemDate) ? itemDate >= fromDateVal : true;
        const matchesTo = (toDateVal && itemDate) ? itemDate <= toDateVal : true;

        return matchesCode && matchesFrom && matchesTo;
    });

    renderTable(filtered);
}
