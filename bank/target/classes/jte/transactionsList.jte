
@param int accountId
@param java.util.List<edu.cwi.Transaction> transactions

<h1>Transactions</h1>

<ul>
    @if(transactions.isEmpty())
        <li>You have no transactions to display.</li>
    @else
        @for(var transaction : transactions)
            <li>
                ${transaction.getTransactionType()} -
                ${transaction.getDescription()} -
                ${transaction.getAmount()}
            </li>
        @endfor
    @endif
</ul>

<hr>

<h2>New Transaction</h2>

<form action="/account/${accountId}/transactions" method="post">

    <div class="mb-3">
        <label for="transactionType">Transaction Type</label>
        <select name="transactionType" id="transactionType" class="form-select" required>
            <option value="DEPOSIT">Deposit</option>
            <option value="WITHDRAWAL">Withdrawal</option>
        </select>
    </div>

    <div class="mb-3">
        <label for="amount">Amount</label>
        <input type="number"
               name="amount"
               id="amount"
               class="form-control"
               step="0.01"
               min="0.01"
               required>
    </div>

    <div class="mb-3">
        <label for="description">Description</label>
        <input type="text"
               name="description"
               id="description"
               class="form-control"
               required>
    </div>

    <button type="submit" class="btn btn-primary">
        Submit Transaction
    </button>

</form>