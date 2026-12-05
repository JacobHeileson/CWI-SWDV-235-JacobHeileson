
@param String title = "My Bank"
@param edu.cwi.Account account
@param java.util.List<edu.cwi.Transaction> transactions

@template.accountLayout(
    title = title,
    account = @template.userAccount(account = account),
    detail = @template.transactionsList(
        accountId = account.getId(),
        transactions = transactions
    )
)