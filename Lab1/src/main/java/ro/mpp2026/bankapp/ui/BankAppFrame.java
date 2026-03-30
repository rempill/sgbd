package ro.mpp2026.bankapp.ui;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ro.mpp2026.bankapp.db.DatabaseManager;
import ro.mpp2026.bankapp.repo.AccountRepository;
import ro.mpp2026.bankapp.repo.BankRepository;
import ro.mpp2026.bankapp.service.BankAppObserver;
import ro.mpp2026.bankapp.service.BankAppService;
import ro.mpp2026.bankapp.service.DataChangeType;
import ro.mpp2026.bankapp.model.Account;
import ro.mpp2026.bankapp.model.Bank;
import ro.mpp2026.bankapp.model.Holder;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BankAppFrame extends Application implements BankAppObserver {
    private BankAppService bankAppService;

    private final TableView<Bank> banksTable = new TableView<>();
    private final TableView<Account> accountsTable = new TableView<>();
    private final TableView<Holder> holdersTable = new TableView<>();

    private final TextField ibanField = new TextField();
    private final TextField ownerField = new TextField();
    private final TextField balanceField = new TextField();
    private final TextField currencyField = new TextField();
    private final TextField accountSearchField = new TextField();

    private List<Account> currentAccounts = new ArrayList<>();

    @Override
    public void init() {
        Map<String, String> named = getParameters().getNamed();
        String url = named.getOrDefault("db.url", "jdbc:postgresql://localhost:5432/bankapp");
        String user = named.getOrDefault("db.user", "");
        String password = named.getOrDefault("db.pass", "");

        DatabaseManager databaseManager = DatabaseManager.getInstance(url, user, password);
        BankRepository bankRepository = new BankRepository(databaseManager);
        AccountRepository accountRepository = new AccountRepository(databaseManager);
        bankAppService = new BankAppService(bankRepository, accountRepository);
    }

    @Override
    public void start(Stage stage) {
        if (bankAppService == null) {
            showError("Initialization error", "Service could not be initialized.");
            return;
        }

        bankAppService.addObserver(this);

        configureTables();

        banksTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> loadAccountsForBank(newVal));
        accountsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            populateEditor(newVal);
            loadHoldersForAccount(newVal);
        });

        Button addBtn = new Button("Add account");
        Button updateBtn = new Button("Update selected");
        Button deleteBtn = new Button("Delete selected");
        Button refreshBtn = new Button("Refresh");

        addBtn.setOnAction(e -> addAccount());
        updateBtn.setOnAction(e -> updateAccount());
        deleteBtn.setOnAction(e -> deleteAccount());
        refreshBtn.setOnAction(e -> refresh());

        accountSearchField.setPromptText("Search accounts (IBAN/owner/currency)");
        accountSearchField.textProperty().addListener((obs, oldValue, newValue) -> applyAccountFilter());
        Button clearSearchBtn = new Button("Clear search");
        clearSearchBtn.setOnAction(e -> accountSearchField.clear());

        HBox searchBar = new HBox(8, new Label("Search:"), accountSearchField, clearSearchBtn);

        VBox left = new VBox(8, new Label("Banks"), banksTable);
        left.setPadding(new Insets(8));
        VBox.setVgrow(banksTable, Priority.ALWAYS);

        VBox right = new VBox(
                8,
                new Label("Accounts"),
                searchBar,
                accountsTable,
                new Label("Holders for selected account"),
                holdersTable,
                buildEditor(),
                new HBox(8, addBtn, updateBtn, deleteBtn, refreshBtn)
        );
        right.setPadding(new Insets(8));
        VBox.setVgrow(accountsTable, Priority.ALWAYS);

        SplitPane splitPane = new SplitPane(left, right);
        splitPane.setDividerPositions(0.35);

        BorderPane root = new BorderPane(splitPane);
        Scene scene = new Scene(root, 1050, 680);

        stage.setTitle("Bank App");
        stage.setScene(scene);
        stage.show();

        loadBanks();
    }

    private void configureTables() {
        TableColumn<Bank, Integer> bankIdCol = new TableColumn<>("ID");
        bankIdCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().id()));
        TableColumn<Bank, String> bankNameCol = new TableColumn<>("Name");
        bankNameCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().name()));
        banksTable.getColumns().setAll(bankIdCol, bankNameCol);

        TableColumn<Account, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().id()));
        TableColumn<Account, Integer> bankIdCol2 = new TableColumn<>("Bank ID");
        bankIdCol2.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().bankId()));
        TableColumn<Account, String> ibanCol = new TableColumn<>("IBAN");
        ibanCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().iban()));
        TableColumn<Account, String> ownerCol = new TableColumn<>("Owner");
        ownerCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().ownerName()));
        TableColumn<Account, BigDecimal> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().balance()));
        TableColumn<Account, String> currencyCol = new TableColumn<>("Currency");
        currencyCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().currency()));

        accountsTable.getColumns().setAll(idCol, bankIdCol2, ibanCol, ownerCol, balanceCol, currencyCol);
        accountsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        banksTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Holder, Integer> holderIdCol = new TableColumn<>("ID");
        holderIdCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().id()));
        TableColumn<Holder, String> holderNameCol = new TableColumn<>("Full name");
        holderNameCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().fullName()));
        TableColumn<Holder, String> holderEmailCol = new TableColumn<>("Email");
        holderEmailCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().email()));
        TableColumn<Holder, String> holderRoleCol = new TableColumn<>("Role");
        holderRoleCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().roleName()));

        holdersTable.getColumns().setAll(holderIdCol, holderNameCol, holderEmailCol, holderRoleCol);
        holdersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private GridPane buildEditor() {
        GridPane editor = new GridPane();
        editor.setHgap(8);
        editor.setVgap(8);
        editor.setPadding(new Insets(8));

        editor.add(new Label("IBAN:"), 0, 0);
        editor.add(ibanField, 1, 0);
        editor.add(new Label("Owner:"), 0, 1);
        editor.add(ownerField, 1, 1);
        editor.add(new Label("Balance:"), 0, 2);
        editor.add(balanceField, 1, 2);
        editor.add(new Label("Currency:"), 0, 3);
        editor.add(currencyField, 1, 3);

        return editor;
    }

    private void loadBanks() {
        try {
            List<Bank> banks = bankAppService.getBanks();
            banksTable.setItems(FXCollections.observableArrayList(banks));
            if (!banks.isEmpty()) {
                banksTable.getSelectionModel().select(0);
            }
        } catch (SQLException ex) {
            showError("Could not load banks", DbErrorMessages.sqlMessage(ex));
        }
    }

    private void loadAccountsForBank(Bank bank) {
        if (bank == null) {
            accountsTable.setItems(FXCollections.observableArrayList());
            clearEditor();
            return;
        }

        try {
            currentAccounts = bankAppService.getAccountsForBank(bank.id());
            applyAccountFilter();
            holdersTable.setItems(FXCollections.observableArrayList());
            clearEditor();
        } catch (SQLException ex) {
            showError("Could not load accounts", DbErrorMessages.sqlMessage(ex));
        }
    }

    private void loadHoldersForAccount(Account account) {
        if (account == null) {
            holdersTable.setItems(FXCollections.observableArrayList());
            return;
        }

        try {
            List<Holder> holders = bankAppService.getHoldersForAccount(account.id());
            holdersTable.setItems(FXCollections.observableArrayList(holders));
        } catch (SQLException ex) {
            showError("Could not load holders", DbErrorMessages.sqlMessage(ex));
        }
    }

    private void populateEditor(Account account) {
        if (account == null) {
            return;
        }
        ibanField.setText(account.iban());
        ownerField.setText(account.ownerName());
        balanceField.setText(account.balance() == null ? "" : account.balance().toPlainString());
        currencyField.setText(account.currency());
    }

    private void addAccount() {
        Bank bank = banksTable.getSelectionModel().getSelectedItem();
        if (bank == null) {
            showWarning("Validation", "Select a bank first.");
            return;
        }

        try {
            Account account = readAccountFromEditor(-1, bank.id());
            bankAppService.addAccount(account);
            clearEditor();
        } catch (IllegalArgumentException ex) {
            showWarning("Validation", ex.getMessage());
        } catch (SQLException ex) {
            showError("Could not add account", DbErrorMessages.sqlMessage(ex));
        }
    }

    private void updateAccount() {
        Bank bank = banksTable.getSelectionModel().getSelectedItem();
        Account selected = accountsTable.getSelectionModel().getSelectedItem();
        if (bank == null || selected == null) {
            showWarning("Validation", "Select an account to update.");
            return;
        }

        try {
            Account updated = readAccountFromEditor(selected.id(), bank.id());
            bankAppService.updateAccount(updated);
        } catch (IllegalArgumentException ex) {
            showWarning("Validation", ex.getMessage());
        } catch (SQLException ex) {
            showError("Could not update account", DbErrorMessages.sqlMessage(ex));
        }
    }

    private void deleteAccount() {
        Bank bank = banksTable.getSelectionModel().getSelectedItem();
        Account selected = accountsTable.getSelectionModel().getSelectedItem();
        if (bank == null || selected == null) {
            showWarning("Validation", "Select an account to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm delete");
        confirm.setHeaderText("Delete account " + selected.iban() + "?");
        confirm.setContentText("This operation cannot be undone.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            bankAppService.deleteAccount(selected.id());
            clearEditor();
        } catch (SQLException ex) {
            showError("Could not delete account", DbErrorMessages.sqlMessage(ex));
        }
    }

    private void applyAccountFilter() {
        String q = accountSearchField.getText() == null ? "" : accountSearchField.getText().trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            accountsTable.setItems(FXCollections.observableArrayList(currentAccounts));
            return;
        }

        List<Account> filtered = currentAccounts.stream()
                .filter(a -> containsIgnoreCase(a.iban(), q)
                        || containsIgnoreCase(a.ownerName(), q)
                        || containsIgnoreCase(a.currency(), q))
                .toList();
        accountsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private void refresh() {
        Bank selectedBank = banksTable.getSelectionModel().getSelectedItem();
        loadBanks();
        if (selectedBank != null) {
            banksTable.getItems().stream()
                    .filter(b -> b.id() == selectedBank.id())
                    .findFirst()
                    .ifPresent(b -> banksTable.getSelectionModel().select(b));
        }
    }

    private Account readAccountFromEditor(int id, int bankId) {
        String iban = ibanField.getText().trim();
        String owner = ownerField.getText().trim();
        String balanceText = balanceField.getText().trim();
        String currency = currencyField.getText().trim();

        if (iban.isEmpty() || owner.isEmpty() || balanceText.isEmpty() || currency.isEmpty()) {
            throw new IllegalArgumentException("All fields are required.");
        }

        BigDecimal balance;
        try {
            balance = new BigDecimal(balanceText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Balance must be a valid number.");
        }

        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance must be >= 0.");
        }

        if (currency.length() != 3) {
            throw new IllegalArgumentException("Currency must be a 3-letter code.");
        }

        return new Account(id, bankId, iban, owner, balance, currency.toUpperCase());
    }

    private void clearEditor() {
        ibanField.clear();
        ownerField.clear();
        balanceField.clear();
        currencyField.clear();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void onDataChanged(DataChangeType changeType) {
        switch (changeType) {
            case ACCOUNT_ADDED:
            case ACCOUNT_UPDATED:
            case ACCOUNT_DELETED:
                refreshSelectedBankAccounts();
                break;
            default:
                break;
        }
    }

    private void refreshSelectedBankAccounts() {
        Bank selectedBank = banksTable.getSelectionModel().getSelectedItem();
        if (selectedBank != null) {
            loadAccountsForBank(selectedBank);
        }
    }

    @Override
    public void stop() {
        if (bankAppService != null) {
            bankAppService.removeObserver(this);
        }
    }
}
