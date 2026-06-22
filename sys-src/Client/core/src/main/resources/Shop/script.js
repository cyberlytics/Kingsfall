amountChanged();

function amountChanged() {
    document.getElementById("price").textContent = document.getElementById("amount").value + " €";
}