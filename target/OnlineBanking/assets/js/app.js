document.addEventListener("DOMContentLoaded", function () {
    // Mobile sidebar toggle
    var toggleBtn = document.getElementById("sidebarToggle");
    var sidebar = document.getElementById("appSidebar");
    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener("click", function () {
            sidebar.classList.toggle("open");
        });
    }

    // Transfer mode toggle (between own accounts vs external account number)
    var transferModeSelect = document.getElementById("transferMode");
    var ownDestGroup = document.getElementById("ownDestGroup");
    var externalDestGroup = document.getElementById("externalDestGroup");
    if (transferModeSelect && ownDestGroup && externalDestGroup) {
        var syncTransferMode = function () {
            var isExternal = transferModeSelect.value === "external";
            ownDestGroup.classList.toggle("hidden", isExternal);
            externalDestGroup.classList.toggle("hidden", !isExternal);
        };
        transferModeSelect.addEventListener("change", syncTransferMode);
        syncTransferMode();
    }

    // Confirm destructive actions without inline onclick handlers
    var confirmForms = document.querySelectorAll("form[data-confirm]");
    confirmForms.forEach(function (form) {
        form.addEventListener("submit", function (event) {
            var message = form.getAttribute("data-confirm");
            if (message && !window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // Client-side positive amount check for monetary forms
    var moneyForms = document.querySelectorAll("form[data-validate-amount]");
    moneyForms.forEach(function (form) {
        form.addEventListener("submit", function (event) {
            var amountInput = form.querySelector("input[name='amount']");
            if (amountInput) {
                var val = parseFloat(amountInput.value);
                if (isNaN(val) || val <= 0) {
                    event.preventDefault();
                    window.alert("Please enter a valid positive amount greater than 0.");
                    amountInput.focus();
                }
            }
        });
    });

    // Client-side password confirmation validation
    var passwordForms = document.querySelectorAll("form[data-validate-password]");
    passwordForms.forEach(function (form) {
        form.addEventListener("submit", function (event) {
            var passInput = form.querySelector("input[name='password'], input[name='newPassword']");
            var confirmInput = form.querySelector("input[name='confirmPassword']");
            if (passInput && confirmInput && passInput.value !== confirmInput.value) {
                event.preventDefault();
                window.alert("Passwords do not match. Please verify both password fields.");
                confirmInput.focus();
            }
        });
    });
});
